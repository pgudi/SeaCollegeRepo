package com.gentech.usermanagement.repository;

import com.gentech.usermanagement.entity.Customer;
import com.gentech.usermanagement.entity.Employee;
import com.gentech.usermanagement.entity.MyUser;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    List<Employee> findByCreatedBy(MyUser user);

    boolean existsByEmailId(String emailId);

    boolean existsByContactNumber(Long contactNumber);

    List<Employee> findByFirstName(String firstName);

    List<Employee> findByFirstNameAndCreatedBy(
            String firstName,
            MyUser createdBy
    );

    List<Employee> findByJobNameAndDepartmentName(String jobName,String departmentName, Sort sort);

    List<Employee> findByJobNameAndDepartmentNameAndCreatedBy(
            String jobName,
            String departmentName,
            MyUser createdBy,
            Sort sort
    );

    List<Employee> findByCityName(String cityName);

    List<Employee> findByCityNameAndCreatedBy(
            String cityName,
            MyUser createdBy
    );

    List<Employee> findByEmailIdContaining(String keyword, Sort sort);
    List<Employee> findByEmailIdContainingAndCreatedBy(
            String keyword,
            MyUser createdBy,
            Sort sort
    );

    @Query("FROM Employee WHERE firstName=:fname OR jobName=:job OR departmentName=:dname")
    List<Employee> getEmployeesByFirstNameOrJobNameOrDepartmentName(@Param("fname") String firstName, @Param("job") String jobName, @Param("dname") String departmentName);

    @Query("FROM Employee e WHERE (e.firstName=:fname OR e.jobName=:job OR e.departmentName=:dname) AND e.createdBy = :createdBy")
    List<Employee> getEmployeesByFirstNameOrJobNameOrDepartmentNameAndCreatedBy(
            @Param("fname") String firstName,
            @Param("job") String jobName,
            @Param("dname") String departmentName,
            @Param("createdBy") MyUser createdBy
    );

    @Query("SELECT COALESCE(MAX(e.employeeNumber), 0) FROM Employee e WHERE e.createdBy = :user")
    int findMaxEmployeeNumberByUser(@Param("user") MyUser user);

    List<Employee> findByCreatedByOrderByEmployeeNumberAsc(MyUser user);

    List<Employee> findAllByOrderByEmployeeNumberAsc();
}
