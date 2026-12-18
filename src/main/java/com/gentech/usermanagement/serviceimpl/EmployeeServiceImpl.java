package com.gentech.usermanagement.serviceimpl;

import com.gentech.usermanagement.entity.Employee;
import com.gentech.usermanagement.entity.MyUser;
import com.gentech.usermanagement.entity.Project;
import com.gentech.usermanagement.exception.DuplicateResourceException;
import com.gentech.usermanagement.exception.ResourceNotFoundException;
import com.gentech.usermanagement.repository.EmployeeRepository;
import com.gentech.usermanagement.repository.MyUserRepository;
import com.gentech.usermanagement.security.SecurityUtil;
import com.gentech.usermanagement.service.EmployeeService;
import com.gentech.usermanagement.utility.CsvHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.util.ReflectionUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    @Autowired
    private EmployeeRepository employeeRepo;

    @Autowired
    private MyUserRepository userRepository;

    @Override
    public Employee createEmployee(Employee employee) {

        String username = SecurityUtil.getLoggedInUsername();
        MyUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User has not found"));

        // Get next user-wise sequence
        int nextEmployeeNumber =
                employeeRepo.findMaxEmployeeNumberByUser(user) + 1;

        // Assign values
        employee.setEmployeeNumber(nextEmployeeNumber);
        employee.setCreatedBy(user);

        if (employeeRepo.existsByEmailId(employee.getEmailId())) {
            throw new DuplicateResourceException(
                    "Employee with email already exists: " + employee.getEmailId()
            );
        }

        if (employeeRepo.existsByContactNumber(employee.getContactNumber())) {
            throw new DuplicateResourceException(
                    "Employee with Contact Number already exists: " + employee.getContactNumber()
            );
        }
        return employeeRepo.save(employee);
    }

    @Override
    public List<Employee> getAllEmployees() {
        String username = SecurityUtil.getLoggedInUsername();
        MyUser user = userRepository.findByUsername(username).orElseThrow();

        if (user.getRole().equals("ADMIN")) {
            return employeeRepo.findAll();
        }

        return employeeRepo.findByCreatedBy(user);
    }

    @Override
    public Employee getEmployeeById(Long id) {

        String username = SecurityUtil.getLoggedInUsername();
        MyUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User has not found"));

        Employee existingEmployee = employeeRepo.findById(id).orElseThrow(() ->
                new ResourceNotFoundException("The Employee id "+id+" is not available in the Database!!"));

        // ADMIN can access any Employee
        if (user.getRole().equals("ADMIN")) {
            return existingEmployee;
        }

        // USER can access only their own Employee
        if (existingEmployee.getCreatedBy().getId().equals(user.getId())) {
            return existingEmployee;
        }

        // Unauthorized access
        if (!user.getRole().equals("ADMIN") &&
                !existingEmployee.getCreatedBy().getId().equals(user.getId())) {
            throw new AccessDeniedException("You do not have permission to access resources created by another user");
        }

        throw new AccessDeniedException("You do not have permission to access resources created by another user");
    }

    @Override
    public Employee updateEmployee(Long id, Employee employee) {

        String username = SecurityUtil.getLoggedInUsername();
        MyUser user = userRepository.findByUsername(username).orElseThrow();

        Employee existingEmployee=employeeRepo.findById(id).orElseThrow(() ->
                new ResourceNotFoundException("The Employee id "+id+" is not available in the Database!!"));

        if (!user.getRole().equals("ADMIN") &&
                !existingEmployee.getCreatedBy().getId().equals(user.getId())) {
            throw new AccessDeniedException("You do not have permission to update/Edit resources created by another user");
        }

        existingEmployee.setFirstName(employee.getFirstName());
        existingEmployee.setLastName(employee.getLastName());
        existingEmployee.setJobName(employee.getJobName());
        existingEmployee.setEmailId(employee.getEmailId());
        existingEmployee.setAge(employee.getAge());
        existingEmployee.setContactNumber(employee.getContactNumber());
        existingEmployee.setSalary(employee.getSalary());
        existingEmployee.setDepartmentName(employee.getDepartmentName());
        existingEmployee.setCityName(employee.getCityName());
        existingEmployee.setAddress(employee.getAddress());
        return employeeRepo.save(existingEmployee);
    }

    @Override
    public Employee updateEmployeeByFields(Long id, Map<String, Object> fields) {

        String username = SecurityUtil.getLoggedInUsername();
        MyUser user = userRepository.findByUsername(username).orElseThrow();

        Employee existingEmployee=employeeRepo.findById(id).orElseThrow(() ->
                new ResourceNotFoundException("The Employee id "+id+" is not available in the Database!!"));

        if (!user.getRole().equals("ADMIN") &&
                !existingEmployee.getCreatedBy().getId().equals(user.getId())) {
            throw new AccessDeniedException("You do not have permission to update/Edit resources created by another user");
        }

        fields.forEach((key,value) ->{
            Field field= ReflectionUtils.findField(Employee.class,key);
            field.setAccessible(true);
            ReflectionUtils.setField(field, existingEmployee,value);
        });
        return employeeRepo.save(existingEmployee);
    }

    @Override
    public void deleteEmployeeById(Long id) {

        String username = SecurityUtil.getLoggedInUsername();
        MyUser user = userRepository.findByUsername(username).orElseThrow();

        Employee existingEmployee=employeeRepo.findById(id).orElseThrow(() ->
                new ResourceNotFoundException("The Employee id "+id+" is not available in the Database!!"));

        if (!user.getRole().equals("ADMIN") &&
                !existingEmployee.getCreatedBy().getId().equals(user.getId())) {
            throw new AccessDeniedException("You do not have permission to delete resources created by another user");
        }
        employeeRepo.delete(existingEmployee);
    }

    @Override
    public List<Employee> getEmployeesByFirstName(String firstName) {

        String username = SecurityUtil.getLoggedInUsername();
        MyUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User has not found"));

        // ADMIN → all employees
        if (user.getRole().equals("ADMIN")) {
            return employeeRepo.findByFirstName(firstName);
        }

        // USER → only own employee
        return employeeRepo.findByFirstNameAndCreatedBy(firstName, user);

    }

    @Override
    public List<Employee> getEmployeesByCityName(String cityName) {
        String username = SecurityUtil.getLoggedInUsername();
        MyUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User has not found"));

        // ADMIN → all employees
        if (user.getRole().equals("ADMIN")) {
            return employeeRepo.findByCityName(cityName);
        }

        // USER → only own employee
        return employeeRepo.findByCityNameAndCreatedBy(cityName, user);
    }

    @Override
    public List<Employee> getEmployeesByEmailIdKeyword(String emailId, String columnName, String sortingOrder) {
        String username = SecurityUtil.getLoggedInUsername();
        MyUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User has not found"));

        Sort sort=null;
        if(sortingOrder.startsWith("asc") || sortingOrder.startsWith("ascending"))
        {
            sort=Sort.by(Sort.Direction.ASC, columnName);
        }
        if(sortingOrder.startsWith("desc") || sortingOrder.startsWith("descending"))
        {
            sort=Sort.by(Sort.Direction.DESC, columnName);
        }

        // ADMIN → all employees
        if (user.getRole().equals("ADMIN")) {
            return employeeRepo.findByEmailIdContaining(emailId, sort);
        }

        // USER → only own employees
        return employeeRepo.findByEmailIdContainingAndCreatedBy(emailId, user, sort);
    }

    @Override
    public List<Employee> getEmployeesByJobNameAndDepartmentName(String jobName, String departmentName, String columnName, String sortingOrder) {
        String username = SecurityUtil.getLoggedInUsername();
        MyUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User has not found"));

        Sort sort=null;
        if(sortingOrder.startsWith("asc") || sortingOrder.startsWith("ascending"))
        {
            sort=Sort.by(Sort.Direction.ASC, columnName);
        }
        if(sortingOrder.startsWith("desc") || sortingOrder.startsWith("descending"))
        {
            sort=Sort.by(Sort.Direction.DESC, columnName);
        }

        // ADMIN → all employees
        if (user.getRole().equals("ADMIN")) {
            return employeeRepo.findByJobNameAndDepartmentName(jobName,departmentName,sort);
        }

        // USER → only own employees
        return employeeRepo.findByJobNameAndDepartmentNameAndCreatedBy(jobName,departmentName, user, sort);
    }

    @Override
    public List<Employee> getEmployeesByFirstNameOrJobNameOrDepartmentName(String firstName, String jobName, String departmentName) {

        String username = SecurityUtil.getLoggedInUsername();
        MyUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User has not found"));

        // ADMIN → all employees
        if (user.getRole().equals("ADMIN")) {
            return employeeRepo.getEmployeesByFirstNameOrJobNameOrDepartmentName(firstName,jobName,departmentName);
        }

        // USER → only own employees
        return employeeRepo.getEmployeesByFirstNameOrJobNameOrDepartmentNameAndCreatedBy(firstName,jobName,departmentName, user);
    }

    @Override
    public void uploadCsv(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("CSV file must not be empty");
        }
        try {
            // Get logged-in user
            String username = SecurityUtil.getLoggedInUsername();
            MyUser user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User has not found"));

            // Convert CSV → Employees
            List<Employee> employees = CsvHelper.csvToEmployees(file.getInputStream());

            // Assign ownership
            for (Employee employee : employees) {

                // ADMIN → can upload on behalf of themselves (or system)
                // USER → owns only their uploaded employees
                employee.setCreatedBy(user);
            }

            // Save all
            employeeRepo.saveAll(employees);
        } catch (Exception e) {
            throw new RuntimeException("Failed to upload CSV: " + e.getMessage());
        }
    }

    @Override
    public ByteArrayInputStream downloadCsv() {

        String username = SecurityUtil.getLoggedInUsername();
        MyUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Employee> employees;

        if ("ADMIN".equals(user.getRole())) {
            employees = employeeRepo.findAllByOrderByEmployeeNumberAsc();
        } else {
            employees = employeeRepo
                    .findByCreatedByOrderByEmployeeNumberAsc(user);
        }
        return CsvHelper.employeesToCsv(employees);
    }

}
