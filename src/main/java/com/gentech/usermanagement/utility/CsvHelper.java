package com.gentech.usermanagement.utility;

import com.gentech.usermanagement.entity.Employee;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class CsvHelper {
    public static final String[] HEADERS = {
            "employeeNumber",
            "firstName",
            "lastName",
            "jobName",
            "emailId",
            "age",
            "contactNumber",
            "salary",
            "departmentName",
            "cityName",
            "address"
    };

    // CSV Date format (must match CSV file)
    private static final SimpleDateFormat DATE_FORMAT =
            new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    // ---------------- CSV Upload (Read CSV) ----------------
    public static List<Employee> csvToEmployees(InputStream is) {

        try (BufferedReader fileReader =
                     new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {

            CSVParser csvParser = new CSVParser(fileReader,
                    CSVFormat.DEFAULT.builder()
                            .setHeader()
                            .setSkipHeaderRecord(true)
                            .setTrim(true)
                            .build());

            List<Employee> employees = new ArrayList<>();

            for (CSVRecord csvRecord : csvParser) {

                Employee emp = new Employee();
                emp.setEmployeeNumber(parseInteger(csvRecord.get("employeeNumber")));
                emp.setFirstName(csvRecord.get("firstName"));
                emp.setLastName(csvRecord.get("lastName"));
                emp.setJobName(csvRecord.get("jobName"));
                emp.setEmailId(csvRecord.get("emailId"));

                // ✅ Integer
                emp.setAge(parseInteger(csvRecord.get("age")));

                // ✅ Long
                emp.setContactNumber(parseLong(csvRecord.get("contactNumber")));

                // ✅ Integer
                emp.setSalary(parseInteger(csvRecord.get("salary")));

                emp.setDepartmentName(csvRecord.get("departmentName"));
                emp.setCityName(csvRecord.get("cityName"));
                emp.setAddress(csvRecord.get("address"));

                // ✅ Date
//                emp.setCreatedAt(parseDate(csvRecord.get("createdAt")));
//                emp.setUpdatedAt(parseDate(csvRecord.get("updatedAt")));

                employees.add(emp);
            }

            return employees;

        } catch (IOException e) {
            throw new RuntimeException("Failed to parse CSV file: " + e.getMessage(), e);
        }
    }

    // ---------------- CSV Download (Generate CSV) ----------------
    public static ByteArrayInputStream employeesToCsv(List<Employee> employees) {

        final CSVFormat format = CSVFormat.DEFAULT.builder()
                .setHeader(HEADERS)
                .build();

        try (ByteArrayOutputStream out = new ByteArrayOutputStream();
             CSVPrinter csvPrinter = new CSVPrinter(new PrintWriter(out), format)) {

            for (Employee emp : employees) {
                csvPrinter.printRecord(
                        emp.getEmployeeNumber(),
                        emp.getFirstName(),
                        emp.getLastName(),
                        emp.getJobName(),
                        emp.getEmailId(),
                        emp.getAge(),
                        emp.getContactNumber(),
                        emp.getSalary(),
                        emp.getDepartmentName(),
                        emp.getCityName(),
                        emp.getAddress()
//                        formatDate(emp.getCreatedAt()),
//                        formatDate(emp.getUpdatedAt())
                );
            }

            csvPrinter.flush();
            return new ByteArrayInputStream(out.toByteArray());

        } catch (IOException e) {
            throw new RuntimeException("Error while writing CSV: " + e.getMessage(), e);
        }
    }

    // ---------------- Helper Methods ----------------

    private static Integer parseInteger(String value) {
        return (value == null || value.isBlank())
                ? null
                : Integer.valueOf(value.trim());
    }

    private static Long parseLong(String value) {
        return (value == null || value.isBlank())
                ? null
                : Long.valueOf(value.trim());
    }

    private static Date parseDate(String value) {
        try {
            return (value == null || value.isBlank())
                    ? null
                    : DATE_FORMAT.parse(value.trim());
        } catch (java.text.ParseException e) {
            throw new RuntimeException(e);
        }
    }

    private static String formatDate(Date date) {
        return date == null ? null : DATE_FORMAT.format(date);
    }
}
