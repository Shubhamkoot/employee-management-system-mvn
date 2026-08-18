package com.example.employeemanagement.controller;

import com.example.employeemanagement.dto.EmployeeDTO;
import com.example.employeemanagement.exception.ResourceNotFoundException;
import com.example.employeemanagement.service.EmployeeService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Collections;

import static org.hamcrest.CoreMatchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EmployeeController.class)
public class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EmployeeService employeeService;

    @Autowired
    private ObjectMapper objectMapper;

    private EmployeeDTO employeeDTO;

    @BeforeEach
    void setUp() {
        employeeDTO = EmployeeDTO.builder()
                .id(1L)
                .firstName("Rahul")
                .lastName("Sharma")
                .email("rahul@example.com")
                .phone("9876543210")
                .department("IT")
                .designation("Software Engineer")
                .salary(50000.0)
                .joiningDate(LocalDate.of(2026, 8, 18))
                .build();
    }

    @Test
    void testAddEmployee_Success() throws Exception {
        when(employeeService.addEmployee(any(EmployeeDTO.class))).thenReturn(employeeDTO);

        mockMvc.perform(post("/api/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(employeeDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.firstName", is("Rahul")))
                .andExpect(jsonPath("$.email", is("rahul@example.com")));
    }

    @Test
    void testAddEmployee_InvalidData_ReturnsBadRequest() throws Exception {
        EmployeeDTO invalidDTO = EmployeeDTO.builder()
                .firstName("") // Invalid
                .lastName("")  // Invalid
                .email("invalid-email") // Invalid
                .phone("123") // Invalid (too short)
                .department("") // Invalid
                .salary(-100.0) // Invalid (negative)
                .build();

        mockMvc.perform(post("/api/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", is("Validation Failed")))
                .andExpect(jsonPath("$.validationErrors.firstName").exists())
                .andExpect(jsonPath("$.validationErrors.lastName").exists())
                .andExpect(jsonPath("$.validationErrors.email").exists())
                .andExpect(jsonPath("$.validationErrors.phone").exists())
                .andExpect(jsonPath("$.validationErrors.department").exists())
                .andExpect(jsonPath("$.validationErrors.salary").exists());

        verify(employeeService, never()).addEmployee(any());
    }

    @Test
    void testGetEmployeeById_Success() throws Exception {
        when(employeeService.getEmployeeById(1L)).thenReturn(employeeDTO);

        mockMvc.perform(get("/api/employees/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName", is("Rahul")))
                .andExpect(jsonPath("$.lastName", is("Sharma")));
    }

    @Test
    void testGetEmployeeById_NotFound_ReturnsNotFound() throws Exception {
        when(employeeService.getEmployeeById(1L)).thenThrow(new ResourceNotFoundException("Employee not found with ID: 1"));

        mockMvc.perform(get("/api/employees/{id}", 1L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.message", is("Employee not found with ID: 1")));
    }

    @Test
    void testUpdateEmployee_Success() throws Exception {
        when(employeeService.updateEmployee(eq(1L), any(EmployeeDTO.class))).thenReturn(employeeDTO);

        mockMvc.perform(put("/api/employees/{id}", 1L)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(employeeDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.firstName", is("Rahul")));
    }

    @Test
    void testDeleteEmployee_Success() throws Exception {
        doNothing().when(employeeService).deleteEmployee(1L);

        mockMvc.perform(delete("/api/employees/{id}", 1L))
                .andExpect(status().isNoContent());

        verify(employeeService, times(1)).deleteEmployee(1L);
    }

    @Test
    void testSearchByDepartment() throws Exception {
        when(employeeService.getEmployeesByDepartment("IT")).thenReturn(Collections.singletonList(employeeDTO));

        mockMvc.perform(get("/api/employees/department/{department}", "IT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].department", is("IT")));
    }

    @Test
    void testSearchByName() throws Exception {
        when(employeeService.searchEmployeesByName("Rahul")).thenReturn(Collections.singletonList(employeeDTO));

        mockMvc.perform(get("/api/employees/search").param("name", "Rahul"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].firstName", is("Rahul")));
    }
}
