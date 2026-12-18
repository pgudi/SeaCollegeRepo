package com.gentech.usermanagement.service;

import com.gentech.usermanagement.entity.Employee;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.Map;

public interface EmployeeService {

    Employee createEmployee(Employee employee);

    List<Employee> getAllEmployees();

    Employee getEmployeeById(Long id);

    Employee updateEmployee(Long id, Employee employee);

    Employee updateEmployeeByFields(Long id, Map<String, Object> fields);

    void deleteEmployeeById(Long id);

    List<Employee> getEmployeesByFirstName(String firstName);

    List<Employee> getEmployeesByCityName(String cityName);

    List<Employee> getEmployeesByEmailIdKeyword(String emailId, String columnName, String sortingOrder);

    List<Employee> getEmployeesByJobNameAndDepartmentName(String jobName, String departmentName, String columnName, String sortingOrder);

    List<Employee> getEmployeesByFirstNameOrJobNameOrDepartmentName(String firstName, String jobName, String departmentName);

    void uploadCsv(MultipartFile file);

    ByteArrayInputStream downloadCsv();
}
