package com.gentech.usermanagement.controller;

import com.gentech.usermanagement.entity.Customer;
import com.gentech.usermanagement.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@CrossOrigin(origins = "http://localhost:3000")
public class CustomerController {
    @Autowired
    private CustomerService customerService;

    @PostMapping("/customers")
    public ResponseEntity<Customer> createCustomer(@Valid @RequestBody Customer customer)
    {
        return new ResponseEntity<Customer>(customerService.createCustomer(customer), HttpStatus.CREATED);
    }

    @GetMapping("/customers")
    public ResponseEntity<List<Customer>> getAllCustomers()
    {
        return new ResponseEntity<List<Customer>>(customerService.getAllCustomers(), HttpStatus.OK);
    }

    @GetMapping("/customers/{id}")
    public ResponseEntity<Customer> getCustomer(@PathVariable("id") Long id)
    {
        return new ResponseEntity<>(customerService.getCustomerById(id), HttpStatus.OK);
    }

    @PutMapping("/customers/{id}")
    public ResponseEntity<Customer> updateCustomerById(@PathVariable("id") Long id,
                                                   @RequestBody Customer customer)
    {
        return new ResponseEntity<>(customerService.updateCustomer(id,customer), HttpStatus.OK);
    }

    @PatchMapping("/customers/{id}")
    public ResponseEntity<Customer> updateCustomerByFields(@PathVariable("id") Long id,
                                                          @RequestBody Map<String, Object> fields)
    {
        return new ResponseEntity<>(customerService.updateCustomerByFields(id, fields), HttpStatus.OK);
    }

    @DeleteMapping("/customers/{id}")
    public ResponseEntity<String> deleteCustomer(@PathVariable("id") Long id)
    {
        customerService.deleteCustomerById(id);
        return new ResponseEntity<>("The Customer with customer Id "+id+" has deleted successfully", HttpStatus.OK);
    }

    @GetMapping("/customers/filterbycustomernameandsorting")
    public ResponseEntity<List<Customer>> getCustomersByCustomerNameAndSorting(@RequestParam(name = "customerName") String customerName,
                                                                               @RequestParam(name = "columnName") String columnName,
                                                                               @RequestParam(name = "sortingOrder") String sortingOrder)
    {
        return new ResponseEntity<>(customerService.getCustomersByCustomerName(customerName,columnName,sortingOrder), HttpStatus.OK);
    }

    @GetMapping("/customers/filterbyemailkeywordandsorting")
    public ResponseEntity<List<Customer>> getCustomersByEmailIdKeyword(@RequestParam(name = "emailId") String emailId,
                                                                       @RequestParam(name = "columnName") String columnName,
                                                                       @RequestParam(name = "sortingOrder") String sortingOrder)
    {
        return  new ResponseEntity<>(customerService.getCustomersByEmailIdKeyword(emailId, columnName,sortingOrder), HttpStatus.OK);
    }

    @GetMapping("/customers/filterbylocationandsorting")
    public ResponseEntity<List<Customer>> getCustomersByLocationAndSorting(@RequestParam(name = "location") String location,
                                                                           @RequestParam(name = "columnName") String columnName,
                                                                           @RequestParam(name = "sortingOrder") String sortingOrder)
    {
        return new ResponseEntity<>(customerService.getCustomersByLocation(location,columnName,sortingOrder), HttpStatus.OK);
    }


}
