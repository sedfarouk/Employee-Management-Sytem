package com.company.employeemanagement.service;

import com.company.employeemanagement.dto.EmployeeDTO;
import com.company.employeemanagement.dto.EmployeeRequestDTO;
import com.company.employeemanagement.dto.PromotionRequestDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface EmployeeService {

    EmployeeDTO createEmployee(EmployeeRequestDTO request);

    Page<EmployeeDTO> getAllEmployees(Pageable pageable);

    EmployeeDTO getEmployeeById(Long id);

    EmployeeDTO updateEmployee(Long id, EmployeeRequestDTO request);

    void deleteEmployee(Long id);

    Page<EmployeeDTO> searchEmployees(String name, String department, String position, Pageable pageable);

    Page<EmployeeDTO> getEmployeesByDepartment(String department, Pageable pageable);

    EmployeeDTO promoteEmployee(Long id, PromotionRequestDTO request);
}
