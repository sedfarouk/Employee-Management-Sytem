package com.company.employeemanagement.service;

import com.company.employeemanagement.dto.EmployeeDTO;
import com.company.employeemanagement.dto.EmployeeRequestDTO;
import com.company.employeemanagement.dto.PromotionRequestDTO;
import com.company.employeemanagement.entity.Employee;
import com.company.employeemanagement.exception.DuplicateResourceException;
import com.company.employeemanagement.exception.ResourceNotFoundException;
import com.company.employeemanagement.repository.EmployeeRepository;
import com.company.employeemanagement.service.impl.EmployeeServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    private Employee employee;
    private EmployeeRequestDTO requestDTO;

    @BeforeEach
    void setUp() {
        employee = Employee.builder()
                .id(1L)
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@company.com")
                .phoneNumber("+1-555-0100")
                .department("IT")
                .position("Software Engineer")
                .salary(new BigDecimal("75000.00"))
                .hireDate(LocalDate.of(2022, 1, 15))
                .active(true)
                .build();

        requestDTO = EmployeeRequestDTO.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@company.com")
                .phoneNumber("+1-555-0100")
                .department("IT")
                .position("Software Engineer")
                .salary(new BigDecimal("75000.00"))
                .hireDate(LocalDate.of(2022, 1, 15))
                .build();
    }

    @Test
    void createEmployee_shouldSaveAndReturnDTO_whenEmailIsUnique() {
        when(employeeRepository.existsByEmail(requestDTO.getEmail())).thenReturn(false);
        when(employeeRepository.save(any(Employee.class))).thenReturn(employee);

        EmployeeDTO result = employeeService.createEmployee(requestDTO);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getEmail()).isEqualTo("john.doe@company.com");
        verify(employeeRepository).save(any(Employee.class));
    }

    @Test
    void createEmployee_shouldThrow_whenEmailAlreadyExists() {
        when(employeeRepository.existsByEmail(requestDTO.getEmail())).thenReturn(true);

        assertThatThrownBy(() -> employeeService.createEmployee(requestDTO))
                .isInstanceOf(DuplicateResourceException.class);

        verify(employeeRepository, never()).save(any());
    }

    @Test
    void getEmployeeById_shouldReturnDTO_whenFound() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));

        EmployeeDTO result = employeeService.getEmployeeById(1L);

        assertThat(result.getFirstName()).isEqualTo("John");
    }

    @Test
    void getEmployeeById_shouldThrow_whenNotFound() {
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.getEmployeeById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void updateEmployee_shouldUpdateFields_whenEmployeeExists() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(invocation -> invocation.getArgument(0));

        EmployeeRequestDTO updateRequest = EmployeeRequestDTO.builder()
                .firstName("Jonathan")
                .lastName("Doe")
                .email("john.doe@company.com")
                .department("Engineering")
                .position("Senior Software Engineer")
                .salary(new BigDecimal("95000.00"))
                .hireDate(LocalDate.of(2022, 1, 15))
                .build();

        EmployeeDTO result = employeeService.updateEmployee(1L, updateRequest);

        assertThat(result.getFirstName()).isEqualTo("Jonathan");
        assertThat(result.getDepartment()).isEqualTo("Engineering");
        assertThat(result.getSalary()).isEqualByComparingTo("95000.00");
    }

    @Test
    void updateEmployee_shouldThrow_whenChangingToEmailUsedByAnotherEmployee() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(employeeRepository.existsByEmail("taken@company.com")).thenReturn(true);

        EmployeeRequestDTO updateRequest = EmployeeRequestDTO.builder()
                .firstName("John")
                .lastName("Doe")
                .email("taken@company.com")
                .department("IT")
                .position("Software Engineer")
                .salary(new BigDecimal("75000.00"))
                .hireDate(LocalDate.of(2022, 1, 15))
                .build();

        assertThatThrownBy(() -> employeeService.updateEmployee(1L, updateRequest))
                .isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    void deleteEmployee_shouldDelete_whenEmployeeExists() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));

        employeeService.deleteEmployee(1L);

        verify(employeeRepository).delete(employee);
    }

    @Test
    void deleteEmployee_shouldThrow_whenEmployeeNotFound() {
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.deleteEmployee(99L))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(employeeRepository, never()).delete(any());
    }

    @Test
    void promoteEmployee_shouldUpdatePositionAndSalary() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PromotionRequestDTO promotionRequest = PromotionRequestDTO.builder()
                .newPosition("Engineering Manager")
                .newSalary(new BigDecimal("120000.00"))
                .build();

        EmployeeDTO result = employeeService.promoteEmployee(1L, promotionRequest);

        assertThat(result.getPosition()).isEqualTo("Engineering Manager");
        assertThat(result.getSalary()).isEqualByComparingTo("120000.00");
    }

    @Test
    void createEmployee_shouldThrow_whenManagerNotFound() {
        when(employeeRepository.existsByEmail(requestDTO.getEmail())).thenReturn(false);
        requestDTO.setManagerId(42L);
        when(employeeRepository.findById(42L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.createEmployee(requestDTO))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
