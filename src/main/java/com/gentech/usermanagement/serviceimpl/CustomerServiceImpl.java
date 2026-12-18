package com.gentech.usermanagement.serviceimpl;

import com.gentech.usermanagement.entity.Customer;
import com.gentech.usermanagement.entity.MyUser;
import com.gentech.usermanagement.exception.DuplicateResourceException;
import com.gentech.usermanagement.exception.ResourceNotFoundException;
import com.gentech.usermanagement.repository.CustomerRepository;
import com.gentech.usermanagement.repository.MyUserRepository;
import com.gentech.usermanagement.security.SecurityUtil;
import com.gentech.usermanagement.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ReflectionUtils;
import org.springframework.security.access.AccessDeniedException;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

@Service
public class CustomerServiceImpl implements CustomerService {

    @Autowired
    private CustomerRepository customerRepo;

    @Autowired
    private MyUserRepository userRepository;

    @Override
    public Customer createCustomer(Customer customer) {
        String username = SecurityUtil.getLoggedInUsername();
        MyUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User has not found"));

        // User-wise customer number sequence
        int nextCustomerNumber =
                customerRepo.findMaxCustomerNumberByUser(user) + 1;

        // Assign system-controlled fields
        customer.setCustomerNumber(nextCustomerNumber);
        customer.setCreatedBy(user);

        // Validate email uniqueness
        if (customerRepo.existsByEmailId(customer.getEmailId())) {
            throw new DuplicateResourceException(
                    "Customer with email already exists: " + customer.getEmailId()
            );
        }

        return customerRepo.save(customer);
    }

    @Override
    public List<Customer> getAllCustomers() {
        String username = SecurityUtil.getLoggedInUsername();
        MyUser user = userRepository.findByUsername(username).orElseThrow();

        if (user.getRole().equals("ADMIN")) {
            return customerRepo.findAll();
        }

        return customerRepo.findByCreatedBy(user);
    }

    @Override
    public Customer getCustomerById(Long id) {
        String username = SecurityUtil.getLoggedInUsername();
        MyUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User has not found"));

        Customer existingCustomer=customerRepo.findById(id).orElseThrow(() ->
                new ResourceNotFoundException("The Customer id "+id+" is not available in the Database!!"));

        // ADMIN can access any customer
        if (user.getRole().equals("ADMIN")) {
            return existingCustomer;
        }

        // USER can access only their own customer
        if (existingCustomer.getCreatedBy().getId().equals(user.getId())) {
            return existingCustomer;
        }

       // Unauthorized access
        if (!user.getRole().equals("ADMIN") &&
                !existingCustomer.getCreatedBy().getId().equals(user.getId())) {
            throw new AccessDeniedException("You do not have permission to access resources created by another user");
        }
        throw new AccessDeniedException("You do not have permission to access resources created by another user");
    }

    @Override
    public Customer updateCustomer(Long id, Customer customer) {

        String username = SecurityUtil.getLoggedInUsername();
        MyUser user = userRepository.findByUsername(username).orElseThrow();

        Customer existingCustomer=customerRepo.findById(id).orElseThrow(() ->
                new ResourceNotFoundException("The Customer id "+id+" is not available in the Database!!"));

        if (!user.getRole().equals("ADMIN") &&
                !existingCustomer.getCreatedBy().getId().equals(user.getId())) {
            throw new AccessDeniedException("You do not have permission to update/Edit resources created by another user");
        }

        existingCustomer.setCustomerName(customer.getCustomerName());
        existingCustomer.setEmailId(customer.getEmailId());
        existingCustomer.setLocation(customer.getLocation());
        existingCustomer.setCustomerDescription(customer.getCustomerDescription());
        return customerRepo.save(existingCustomer);
    }

    @Override
    public void deleteCustomerById(Long id) {

        String username = SecurityUtil.getLoggedInUsername();
        MyUser user = userRepository.findByUsername(username).orElseThrow();

        Customer existingCustomer=customerRepo.findById(id).orElseThrow(() ->
                new ResourceNotFoundException("The Customer id "+id+" is not available in the Database!!"));

        if (!user.getRole().equals("ADMIN") &&
                !existingCustomer.getCreatedBy().getId().equals(user.getId())) {
            throw new AccessDeniedException("You do not have permission to delete resources created by another user");
        }

        customerRepo.delete(existingCustomer);
    }

    @Override
    public List<Customer> getCustomersByCustomerName(String customerName, String columnName, String sortingOrder) {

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

        // ADMIN → all customers
        if (user.getRole().equals("ADMIN")) {
            return customerRepo.findByCustomerName(customerName, sort);
        }

        // USER → only own customers
        return customerRepo.findByCustomerNameAndCreatedBy(customerName, user, sort);
    }

    @Override
    public List<Customer> getCustomersByEmailIdKeyword(String emailId, String columnName, String sortingOrder) {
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

        // ADMIN → all customers
        if (user.getRole().equals("ADMIN")) {
            return customerRepo.findByEmailIdContaining(emailId, sort);
        }

        // USER → only own customers
        return customerRepo.findByEmailIdContainingAndCreatedBy(emailId, user, sort);
    }

    @Override
    public List<Customer> getCustomersByLocation(String location, String columnName, String sortingOrder) {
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

        // ADMIN → all customers
        if (user.getRole().equals("ADMIN")) {
            return customerRepo.findByLocation(location, sort);
        }

        // USER → only own customers
        return customerRepo.findByLocationAndCreatedBy(location, user, sort);
    }

    @Override
    public Customer updateCustomerByFields(Long id, Map<String, Object> fields) {

        String username = SecurityUtil.getLoggedInUsername();
        MyUser user = userRepository.findByUsername(username).orElseThrow();

        Customer existingCustomer=customerRepo.findById(id).orElseThrow(() ->
                new ResourceNotFoundException("The Customer id "+id+" is not available in the Database!!"));

        if (!user.getRole().equals("ADMIN") &&
                !existingCustomer.getCreatedBy().getId().equals(user.getId())) {
            throw new AccessDeniedException("You do not have permission to update/Edit resources created by another user");
        }

        fields.forEach((key,value) ->{
            Field field=ReflectionUtils.findField(Customer.class,key);
            field.setAccessible(true);
            ReflectionUtils.setField(field, existingCustomer,value);
                });
        return customerRepo.save(existingCustomer);
    }
}
