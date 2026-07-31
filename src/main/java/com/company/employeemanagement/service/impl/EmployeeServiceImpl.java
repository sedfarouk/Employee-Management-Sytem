package com.company.employeemanagement.service.impl;

import com.company.employeemanagement.dto.EmployeeDTO;
import com.company.employeemanagement.dto.EmployeeRequestDTO;
import com.company.employeemanagement.dto.PromotionRequestDTO;
import com.company.employeemanagement.entity.Employee;
import com.company.employeemanagement.exception.DuplicateResourceException;
import com.company.employeemanagement.exception.ResourceNotFoundException;
import com.company.employeemanagement.repository.EmployeeRepository;
import com.company.employeemanagement.repository.EmployeeSpecifications;
import com.company.employeemanagement.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;

    @Override
    public EmployeeDTO createEmployee(EmployeeRequestDTO request) {
        if (employeeRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("An employee with email '" + request.getEmail() + "' already exists");
        }

        Employee employee = Employee.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .phoneNumber(request.getPhoneNumber())
                .department(request.getDepartment())
                .position(request.getPosition())
                .salary(request.getSalary())
                .hireDate(request.getHireDate())
                .manager(resolveManager(request.getManagerId(), null))
                .active(request.getActive() == null || request.getActive())
                .build();

        return toDTO(employeeRepository.save(employee));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EmployeeDTO> getAllEmployees(Pageable pageable) {
        return employeeRepository.findAll(pageable).map(this::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeDTO getEmployeeById(Long id) {
        return toDTO(findEmployeeOrThrow(id));
    }

    @Override
    public EmployeeDTO updateEmployee(Long id, EmployeeRequestDTO request) {
        Employee employee = findEmployeeOrThrow(id);

        if (!employee.getEmail().equalsIgnoreCase(request.getEmail())
                && employeeRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("An employee with email '" + request.getEmail() + "' already exists");
        }

        employee.setFirstName(request.getFirstName());
        employee.setLastName(request.getLastName());
        employee.setEmail(request.getEmail());
        employee.setPhoneNumber(request.getPhoneNumber());
        employee.setDepartment(request.getDepartment());
        employee.setPosition(request.getPosition());
        employee.setSalary(request.getSalary());
        employee.setHireDate(request.getHireDate());
        employee.setManager(resolveManager(request.getManagerId(), id));
        if (request.getActive() != null) {
            employee.setActive(request.getActive());
        }

        return toDTO(employeeRepository.save(employee));
    }

    @Override
    public void deleteEmployee(Long id) {
        Employee employee = findEmployeeOrThrow(id);
        employeeRepository.delete(employee);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EmployeeDTO> searchEmployees(String name, String department, String position, Pageable pageable) {
        Specification<Employee> spec = Specification
                .where(EmployeeSpecifications.nameContains(name))
                .and(EmployeeSpecifications.hasDepartment(department))
                .and(EmployeeSpecifications.hasPosition(position));

        return employeeRepository.findAll(spec, pageable).map(this::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EmployeeDTO> getEmployeesByDepartment(String department, Pageable pageable) {
        return employeeRepository.findByDepartmentIgnoreCase(department, pageable).map(this::toDTO);
    }

    @Override
    public EmployeeDTO promoteEmployee(Long id, PromotionRequestDTO request) {
        Employee employee = findEmployeeOrThrow(id);
        employee.setPosition(request.getNewPosition());
        employee.setSalary(request.getNewSalary());
        return toDTO(employeeRepository.save(employee));
    }

    private Employee findEmployeeOrThrow(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
    }

    private Employee resolveManager(Long managerId, Long currentEmployeeId) {
        if (managerId == null) {
            return null;
        }
        if (managerId.equals(currentEmployeeId)) {
            throw new IllegalArgumentException("An employee cannot be their own manager");
        }
        return employeeRepository.findById(managerId)
                .orElseThrow(() -> new ResourceNotFoundException("Manager not found with id: " + managerId));
    }

    private EmployeeDTO toDTO(Employee employee) {
        Employee manager = employee.getManager();
        return EmployeeDTO.builder()
                .id(employee.getId())
                .firstName(employee.getFirstName())
                .lastName(employee.getLastName())
                .email(employee.getEmail())
                .phoneNumber(employee.getPhoneNumber())
                .department(employee.getDepartment())
                .position(employee.getPosition())
                .salary(employee.getSalary())
                .hireDate(employee.getHireDate())
                .managerId(manager != null ? manager.getId() : null)
                .managerName(manager != null ? manager.getFirstName() + " " + manager.getLastName() : null)
                .active(employee.isActive())
                .build();
    }
}
