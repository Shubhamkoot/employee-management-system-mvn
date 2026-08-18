package com.example.employeemanagement.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public class EmployeeDTO {

    private Long id;

    @NotBlank(message = "First name is required and cannot be empty")
    @Size(min = 2, max = 50, message = "First name must be between 2 and 50 characters")
    private String firstName;

    @NotBlank(message = "Last name is required and cannot be empty")
    @Size(min = 2, max = 50, message = "Last name must be between 2 and 50 characters")
    private String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be a valid email address format")
    private String email;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^[0-9]{10,15}$", message = "Phone number must contain between 10 and 15 digits")
    private String phone;

    @NotBlank(message = "Department is required and cannot be empty")
    private String department;

    private String designation;

    @NotNull(message = "Salary is required")
    @Positive(message = "Salary must be greater than zero")
    private Double salary;

    private LocalDate joiningDate;

    // Default Constructor
    public EmployeeDTO() {
    }

    // All-args Constructor
    public EmployeeDTO(Long id, String firstName, String lastName, String email, String phone, 
                       String department, String designation, Double salary, LocalDate joiningDate) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
        this.department = department;
        this.designation = designation;
        this.salary = salary;
        this.joiningDate = joiningDate;
    }

    // Getters and Setters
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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }

    public Double getSalary() {
        return salary;
    }

    public void setSalary(Double salary) {
        this.salary = salary;
    }

    public LocalDate getJoiningDate() {
        return joiningDate;
    }

    public void setJoiningDate(LocalDate joiningDate) {
        this.joiningDate = joiningDate;
    }

    // Custom Builder Pattern
    public static EmployeeDTOBuilder builder() {
        return new EmployeeDTOBuilder();
    }

    public static class EmployeeDTOBuilder {
        private Long id;
        private String firstName;
        private String lastName;
        private String email;
        private String phone;
        private String department;
        private String designation;
        private Double salary;
        private LocalDate joiningDate;

        public EmployeeDTOBuilder id(Long id) {
            this.id = id;
            return this;
        }

        public EmployeeDTOBuilder firstName(String firstName) {
            this.firstName = firstName;
            return this;
        }

        public EmployeeDTOBuilder lastName(String lastName) {
            this.lastName = lastName;
            return this;
        }

        public EmployeeDTOBuilder email(String email) {
            this.email = email;
            return this;
        }

        public EmployeeDTOBuilder phone(String phone) {
            this.phone = phone;
            return this;
        }

        public EmployeeDTOBuilder department(String department) {
            this.department = department;
            return this;
        }

        public EmployeeDTOBuilder designation(String designation) {
            this.designation = designation;
            return this;
        }

        public EmployeeDTOBuilder salary(Double salary) {
            this.salary = salary;
            return this;
        }

        public EmployeeDTOBuilder joiningDate(LocalDate joiningDate) {
            this.joiningDate = joiningDate;
            return this;
        }

        public EmployeeDTO build() {
            return new EmployeeDTO(id, firstName, lastName, email, phone, department, designation, salary, joiningDate);
        }
    }
}
