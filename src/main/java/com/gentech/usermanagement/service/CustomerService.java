package com.gentech.usermanagement.service;

import com.gentech.usermanagement.entity.Customer;

import java.util.List;
import java.util.Map;

public interface CustomerService {

    Customer createCustomer(Customer customer);

    List<Customer> getAllCustomers();

    Customer getCustomerById(Long id);

    Customer updateCustomer(Long id, Customer customer);

    void deleteCustomerById(Long id);

    List<Customer> getCustomersByCustomerName(String customerName, String columnName, String sortingOrder);

    List<Customer> getCustomersByEmailIdKeyword(String emailId, String columnName,String sortingOrder);

    List<Customer> getCustomersByLocation(String location, String columnName, String sortingOrder);

    Customer updateCustomerByFields(Long id, Map<String, Object> fields);

}
