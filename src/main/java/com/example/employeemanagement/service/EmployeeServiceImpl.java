package com.example.employeemanagement.service;

import com.example.employeemanagement.dto.EmployeeDTO;
import com.example.employeemanagement.entity.Employee;
import com.example.employeemanagement.exception.EmailAlreadyExistsException;
import com.example.employeemanagement.exception.ResourceNotFoundException;
import com.example.employeemanagement.repository.EmployeeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    private static final Logger log = LoggerFactory.getLogger(EmployeeServiceImpl.class);

    private final EmployeeRepository employeeRepository;

    // Standard constructor injection
    public EmployeeServiceImpl(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @Override
    public EmployeeDTO addEmployee(EmployeeDTO employeeDTO) {
        log.info("Request to create a new employee with email: {}", employeeDTO.getEmail());
        if (employeeRepository.existsByEmail(employeeDTO.getEmail())) {
            log.error("Employee creation failed: Email {} already exists", employeeDTO.getEmail());
            throw new EmailAlreadyExistsException("Email address already registered: " + employeeDTO.getEmail());
        }

        Employee employee = mapToEntity(employeeDTO);
        Employee savedEmployee = employeeRepository.save(employee);
        log.info("Employee created successfully with ID: {}", savedEmployee.getId());
        return mapToDTO(savedEmployee);
    }

    @Override
    public List<EmployeeDTO> getAllEmployees() {
        log.info("Fetching all employees from database");
        return employeeRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public EmployeeDTO getEmployeeById(Long id) {
        log.info("Fetching employee with ID: {}", id);
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Employee lookup failed: ID {} not found", id);
                    return new ResourceNotFoundException("Employee not found with ID: " + id);
                });
        return mapToDTO(employee);
    }

    @Override
    public EmployeeDTO updateEmployee(Long id, EmployeeDTO employeeDTO) {
        log.info("Request to update employee with ID: {}", id);
        Employee existingEmployee = employeeRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Employee update failed: ID {} not found", id);
                    return new ResourceNotFoundException("Employee not found with ID: " + id);
                });

        // Email uniqueness validation (excluding the current employee ID)
        if (employeeRepository.existsByEmailAndIdNot(employeeDTO.getEmail(), id)) {
            log.error("Employee update failed: Email {} already exists for another record", employeeDTO.getEmail());
            throw new EmailAlreadyExistsException("Email address already registered: " + employeeDTO.getEmail());
        }

        existingEmployee.setFirstName(employeeDTO.getFirstName());
        existingEmployee.setLastName(employeeDTO.getLastName());
        existingEmployee.setEmail(employeeDTO.getEmail());
        existingEmployee.setPhone(employeeDTO.getPhone());
        existingEmployee.setDepartment(employeeDTO.getDepartment());
        existingEmployee.setDesignation(employeeDTO.getDesignation());
        existingEmployee.setSalary(employeeDTO.getSalary());
        existingEmployee.setJoiningDate(employeeDTO.getJoiningDate());

        Employee updatedEmployee = employeeRepository.save(existingEmployee);
        log.info("Employee with ID: {} updated successfully", id);
        return mapToDTO(updatedEmployee);
    }

    @Override
    public void deleteEmployee(Long id) {
        log.info("Request to delete employee with ID: {}", id);
        Employee existingEmployee = employeeRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Employee deletion failed: ID {} not found", id);
                    return new ResourceNotFoundException("Employee not found with ID: " + id);
                });
        employeeRepository.delete(existingEmployee);
        log.info("Employee with ID: {} deleted successfully", id);
    }

    @Override
    public List<EmployeeDTO> getEmployeesByDepartment(String department) {
        log.info("Searching employees for department: {}", department);
        return employeeRepository.findByDepartmentContainingIgnoreCase(department).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<EmployeeDTO> searchEmployeesByName(String name) {
        log.info("Searching employees matching name: {}", name);
        return employeeRepository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(name, name).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    // Manual Helper mappings to keep build lean and simple (DTO to Entity)
    private Employee mapToEntity(EmployeeDTO dto) {
        return Employee.builder()
                .id(dto.getId())
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .department(dto.getDepartment())
                .designation(dto.getDesignation())
                .salary(dto.getSalary())
                .joiningDate(dto.getJoiningDate())
                .build();
    }

    // Manual Helper mappings to keep build lean and simple (Entity to DTO)
    private EmployeeDTO mapToDTO(Employee entity) {
        return EmployeeDTO.builder()
                .id(entity.getId())
                .firstName(entity.getFirstName())
                .lastName(entity.getLastName())
                .email(entity.getEmail())
                .phone(entity.getPhone())
                .department(entity.getDepartment())
                .designation(entity.getDesignation())
                .salary(entity.getSalary())
                .joiningDate(entity.getJoiningDate())
                .build();
    }
}
