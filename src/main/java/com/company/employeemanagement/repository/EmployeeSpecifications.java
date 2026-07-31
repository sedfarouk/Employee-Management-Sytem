package com.company.employeemanagement.repository;

import com.company.employeemanagement.entity.Employee;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

public final class EmployeeSpecifications {

    private EmployeeSpecifications() {
    }

    public static Specification<Employee> nameContains(String name) {
        return (root, query, cb) -> {
            if (!StringUtils.hasText(name)) {
                return cb.conjunction();
            }
            String pattern = "%" + name.toLowerCase() + "%";
            return cb.or(
                    cb.like(cb.lower(root.get("firstName")), pattern),
                    cb.like(cb.lower(root.get("lastName")), pattern)
            );
        };
    }

    public static Specification<Employee> hasDepartment(String department) {
        return (root, query, cb) -> {
            if (!StringUtils.hasText(department)) {
                return cb.conjunction();
            }
            return cb.equal(cb.lower(root.get("department")), department.toLowerCase());
        };
    }

    public static Specification<Employee> hasPosition(String position) {
        return (root, query, cb) -> {
            if (!StringUtils.hasText(position)) {
                return cb.conjunction();
            }
            return cb.like(cb.lower(root.get("position")), "%" + position.toLowerCase() + "%");
        };
    }
}
