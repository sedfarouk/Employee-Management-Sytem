package com.company.employeemanagement.controller;

import com.company.employeemanagement.dto.EmployeeRequestDTO;
import com.company.employeemanagement.dto.PromotionRequestDTO;
import com.company.employeemanagement.entity.Employee;
import com.company.employeemanagement.entity.Role;
import com.company.employeemanagement.entity.User;
import com.company.employeemanagement.repository.EmployeeRepository;
import com.company.employeemanagement.repository.UserRepository;
import com.company.employeemanagement.security.JwtTokenProvider;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class EmployeeControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    private String adminToken;
    private String employeeToken;
    private Employee existingEmployee;

    @BeforeEach
    void setUp() {
        employeeRepository.deleteAll();

        if (!userRepository.existsByUsername("test-admin-user")) {
            userRepository.save(User.builder()
                    .username("test-admin-user")
                    .password(passwordEncoder.encode("password123"))
                    .email("test-admin-user@company.com")
                    .role(Role.ADMIN)
                    .enabled(true)
                    .build());
        }
        if (!userRepository.existsByUsername("test-employee-user")) {
            userRepository.save(User.builder()
                    .username("test-employee-user")
                    .password(passwordEncoder.encode("password123"))
                    .email("test-employee-user@company.com")
                    .role(Role.EMPLOYEE)
                    .enabled(true)
                    .build());
        }
        if (!userRepository.existsByUsername("test-hr-user")) {
            userRepository.save(User.builder()
                    .username("test-hr-user")
                    .password(passwordEncoder.encode("password123"))
                    .email("test-hr-user@company.com")
                    .role(Role.HR)
                    .enabled(true)
                    .build());
        }

        adminToken = jwtTokenProvider.generateAccessToken("test-admin-user", "ADMIN");
        employeeToken = jwtTokenProvider.generateAccessToken("test-employee-user", "EMPLOYEE");

        existingEmployee = employeeRepository.save(Employee.builder()
                .firstName("Alice")
                .lastName("Smith")
                .email("alice.smith@company.com")
                .phoneNumber("+1-555-0101")
                .department("IT")
                .position("Software Engineer")
                .salary(new BigDecimal("80000.00"))
                .hireDate(LocalDate.of(2021, 6, 1))
                .active(true)
                .build());
    }

    @Test
    void createEmployee_asAdmin_shouldReturn201() throws Exception {
        EmployeeRequestDTO request = EmployeeRequestDTO.builder()
                .firstName("Bob")
                .lastName("Jones")
                .email("bob.jones@company.com")
                .phoneNumber("+1-555-0102")
                .department("HR")
                .position("HR Specialist")
                .salary(new BigDecimal("60000.00"))
                .hireDate(LocalDate.of(2023, 3, 10))
                .build();

        mockMvc.perform(post("/api/employees")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("bob.jones@company.com"));
    }

    @Test
    void createEmployee_asEmployeeRole_shouldReturn403() throws Exception {
        EmployeeRequestDTO request = EmployeeRequestDTO.builder()
                .firstName("Bob")
                .lastName("Jones")
                .email("bob.jones2@company.com")
                .department("HR")
                .position("HR Specialist")
                .salary(new BigDecimal("60000.00"))
                .hireDate(LocalDate.of(2023, 3, 10))
                .build();

        mockMvc.perform(post("/api/employees")
                        .header("Authorization", "Bearer " + employeeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    void createEmployee_withoutToken_shouldReturnClientError() throws Exception {
        EmployeeRequestDTO request = EmployeeRequestDTO.builder()
                .firstName("Bob")
                .lastName("Jones")
                .email("bob.jones3@company.com")
                .department("HR")
                .position("HR Specialist")
                .salary(new BigDecimal("60000.00"))
                .hireDate(LocalDate.of(2023, 3, 10))
                .build();

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().is4xxClientError());
    }

    @Test
    void createEmployee_withInvalidBody_shouldReturn400() throws Exception {
        String invalidJson = "{\"firstName\":\"\",\"email\":\"not-an-email\"}";

        mockMvc.perform(post("/api/employees")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors").exists());
    }

    @Test
    void getAllEmployees_shouldReturnPaginatedResults() throws Exception {
        mockMvc.perform(get("/api/employees")
                        .param("page", "0")
                        .param("size", "5")
                        .header("Authorization", "Bearer " + employeeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test
    void getEmployeeById_shouldReturn200_whenFound() throws Exception {
        mockMvc.perform(get("/api/employees/" + existingEmployee.getId())
                        .header("Authorization", "Bearer " + employeeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("alice.smith@company.com"));
    }

    @Test
    void getEmployeeById_shouldReturn404_whenNotFound() throws Exception {
        mockMvc.perform(get("/api/employees/999999")
                        .header("Authorization", "Bearer " + employeeToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteEmployee_asHrRole_shouldReturn403() throws Exception {
        String hrToken = jwtTokenProvider.generateAccessToken("test-hr-user", "HR");

        mockMvc.perform(delete("/api/employees/" + existingEmployee.getId())
                        .header("Authorization", "Bearer " + hrToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void deleteEmployee_asAdmin_shouldReturn204() throws Exception {
        mockMvc.perform(delete("/api/employees/" + existingEmployee.getId())
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());
    }

    @Test
    void promoteEmployee_asAdmin_shouldUpdatePositionAndSalary() throws Exception {
        PromotionRequestDTO promotion = PromotionRequestDTO.builder()
                .newPosition("Lead Engineer")
                .newSalary(new BigDecimal("110000.00"))
                .build();

        mockMvc.perform(put("/api/employees/" + existingEmployee.getId() + "/promote")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(promotion)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.position").value("Lead Engineer"));
    }

    @Test
    void getEmployeesByDepartment_shouldReturnMatchingEmployees() throws Exception {
        mockMvc.perform(get("/api/employees/department/IT")
                        .header("Authorization", "Bearer " + employeeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].department").value("IT"));
    }

    @Test
    void searchEmployees_byName_shouldReturnMatches() throws Exception {
        mockMvc.perform(get("/api/employees/search")
                        .param("name", "Alice")
                        .header("Authorization", "Bearer " + employeeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].firstName").value("Alice"));
    }
}
