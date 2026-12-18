package com.gentech.usermanagement.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.util.Date;

@Entity
@Table(name = "tbl_employees",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"employee_email_id"}),
                @UniqueConstraint(columnNames = {"employee_contact_number"}),
                @UniqueConstraint(columnNames = {"created_by", "employee_number"})
        }
)
public class Employee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "employee_id")
    private Long id;

    @Column(name = "employee_number", nullable = false)
    private Integer employeeNumber;

    @Column(name = "employee_first_name")
    private String firstName;
    @Column(name = "employee_last_name")
    private String lastName;
    @Column(name = "employee_job_name")
    private String jobName;

    @NotBlank(message = "Email must not be empty or blank")
    @Email(message = "Invalid email format")
    @Column(name = "employee_email_id",nullable = false, unique = true)
    private String emailId;
    @Column(name = "employee_age")
    private Integer age;
    @Column(name = "employee_contact_number",nullable = false, unique = true)
    private Long contactNumber;
    @Column(name = "employee_salary")
    private Integer salary;
    @Column(name = "employee_department_name")
    private String departmentName;
    @Column(name = "employee_city_name")
    private String cityName;
    @Column(name = "employee_address")
    private String address;
    @CreationTimestamp
    @Column(name = "created_date")
    private Date createdAt;
    @UpdateTimestamp
    @Column(name = "updated_date")
    private Date updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by", nullable = false)
    private MyUser createdBy;

    public Employee(){

    }

    public Employee(Long id, Integer employeeNumber, String firstName, String lastName, String jobName, String emailId, Integer age, Long contactNumber, Integer salary, String departmentName, String cityName, String address, Date createdAt, Date updatedAt, MyUser createdBy) {

        this.id = id;
        this.employeeNumber = employeeNumber;
        this.firstName = firstName;
        this.lastName = lastName;
        this.jobName = jobName;
        this.emailId = emailId;
        this.age = age;
        this.contactNumber = contactNumber;
        this.salary = salary;
        this.departmentName = departmentName;
        this.cityName = cityName;
        this.address = address;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.createdBy = createdBy;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getJobName() {
        return jobName;
    }

    public void setJobName(String jobName) {
        this.jobName = jobName;
    }

    public String getEmailId() {
        return emailId;
    }

    public void setEmailId(String emailId) {
        this.emailId = emailId;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public Long getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(Long contactNumber) {
        this.contactNumber = contactNumber;
    }

    public Integer getSalary() {
        return salary;
    }

    public void setSalary(Integer salary) {
        this.salary = salary;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public String getCityName() {
        return cityName;
    }

    public void setCityName(String cityName) {
        this.cityName = cityName;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    public MyUser getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(MyUser createdBy) {
        this.createdBy = createdBy;
    }

    public Integer getEmployeeNumber() {
        return employeeNumber;
    }

    public void setEmployeeNumber(Integer employeeNumber) {
        this.employeeNumber = employeeNumber;
    }
}
