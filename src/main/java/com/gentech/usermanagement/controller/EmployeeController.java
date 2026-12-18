package com.gentech.usermanagement.controller;

import com.gentech.usermanagement.entity.Employee;
import com.gentech.usermanagement.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("/api/v1")
@CrossOrigin(origins = "http://localhost:3000")
public class EmployeeController {

    @Autowired
    private EmployeeService service;

    @PostMapping("/employees")
    public ResponseEntity<Employee> createEmployee(@Valid @RequestBody Employee employee)
    {
        return  new ResponseEntity<>(service.createEmployee(employee), HttpStatus.CREATED);
    }

    @GetMapping("/employees")
    public ResponseEntity<List<Employee>> getAllEmployees()
    {
        return new ResponseEntity<>(service.getAllEmployees(),HttpStatus.OK);
    }

    @GetMapping("/employees/{id}")
    public ResponseEntity<Employee> getEmployee(@PathVariable("id") Long id)
    {
        return new ResponseEntity<>(service.getEmployeeById(id), HttpStatus.OK);
    }

    @PutMapping("/employees/{id}")
    public ResponseEntity<Employee> updateEmployeeById(@PathVariable("id") Long id,
                                                       @RequestBody Employee employee)
    {
        return new ResponseEntity<>(service.updateEmployee(id,employee), HttpStatus.OK);
    }

    @PatchMapping("/employees/{id}")
    public ResponseEntity<Employee> updateEmployeeByFields(@PathVariable("id") Long id,
                                                           @RequestBody Map<String, Object> fields)
    {
        return new ResponseEntity<>(service.updateEmployeeByFields(id, fields), HttpStatus.OK);
    }

    @DeleteMapping("/employees/{id}")
    public ResponseEntity<String> deleteEmployeeById(@PathVariable("id") Long id)
    {
        service.deleteEmployeeById(id);
        return new ResponseEntity<>("The Employee with employee Id "+id+" has deleted successfully",HttpStatus.OK);
    }

    @GetMapping("/employees/filterbyfirstname")
    public ResponseEntity<List<Employee>> getEmployeesByFirstName(@RequestParam(name = "firstName") String firstName)
    {
        return new ResponseEntity<>(service.getEmployeesByFirstName(firstName), HttpStatus.OK);
    }

    @GetMapping("/employees/emailkeyword")
    public ResponseEntity<List<Employee>> getEmployeesByEmailKeyword(@RequestParam(name = "emailkeyword") String emailkeyword,
                                                                     @RequestParam(name = "columnName") String columnName,
                                                                     @RequestParam(name = "sortingOrder") String sortingOrder)
    {
        return new ResponseEntity<>(service.getEmployeesByEmailIdKeyword(emailkeyword,columnName, sortingOrder), HttpStatus.OK);
    }

    @GetMapping("/employees/filterbyjobnameanddeptname")
    public ResponseEntity<List<Employee>> getEmployeesByJobandDeptartment(@RequestParam(name = "jobName") String jobName,
                                                                          @RequestParam(name = "departmentName") String departmentName,
                                                                          @RequestParam(name = "columnName") String columnName,
                                                                          @RequestParam(name = "sortingOrder") String sortingOrder)
    {
        return new ResponseEntity<>(service.getEmployeesByJobNameAndDepartmentName(jobName,departmentName,columnName,sortingOrder),HttpStatus.OK);
    }

    @GetMapping("/employees/filterbycityname")
    public ResponseEntity<List<Employee>> getEmployeesByCityName(@RequestParam(name = "cityName") String cityName)
    {
        return new ResponseEntity<>(service.getEmployeesByCityName(cityName), HttpStatus.OK);
    }

    @GetMapping("/employees/filterbyfirstnameorjobnameordepartmentname")
    public ResponseEntity<List<Employee>> getEmployeesByFirstNameOrJobOrDepartmentName(@RequestParam(name = "firstName") String firstName,
                                                                                       @RequestParam(name = "jobName") String jobName,
                                                                                       @RequestParam(name = "departmentName") String departmentName)
    {
        return new ResponseEntity<>(service.getEmployeesByFirstNameOrJobNameOrDepartmentName(firstName,jobName,departmentName), HttpStatus.OK);
    }

    // ---------------- CSV UPLOAD ----------------
    @PostMapping(value = "/employees/upload-csv", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> uploadCsv(@RequestParam("file") MultipartFile file) {
        service.uploadCsv(file);
        return ResponseEntity.ok("CSV uploaded successfully!");
    }

    // ---------------- CSV DOWNLOAD ----------------
    @GetMapping("/employees/download-csv")
    public ResponseEntity<byte[]> downloadCsv() {

        ByteArrayInputStream csvData = service.downloadCsv();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=employees.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csvData.readAllBytes());
    }

}
