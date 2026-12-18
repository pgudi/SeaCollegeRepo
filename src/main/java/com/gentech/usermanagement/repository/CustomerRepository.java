package com.gentech.usermanagement.repository;

import com.gentech.usermanagement.entity.Customer;
import com.gentech.usermanagement.entity.MyUser;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    boolean existsByEmailId(String emailId);

    List<Customer> findByCreatedBy(MyUser user);

    List<Customer> findByCustomerName(String customerName, Sort sort);

    List<Customer> findByCustomerNameAndCreatedBy(
            String customerName,
            MyUser createdBy,
            Sort sort
    );

    List<Customer> findByEmailIdContaining(String emailKeyword,Sort sort);

    List<Customer> findByEmailIdContainingAndCreatedBy(
            String emailKeyword,
            MyUser createdBy,
            Sort sort);

    List<Customer> findByLocation(String location, Sort sort);

    List<Customer> findByLocationAndCreatedBy(
            String location,
            MyUser createdBy,
            Sort sort
    );

    @Query("SELECT COALESCE(MAX(c.customerNumber), 0) FROM Customer c WHERE c.createdBy = :user")
    int findMaxCustomerNumberByUser(@Param("user") MyUser user);
}
