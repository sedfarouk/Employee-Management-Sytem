package com.company.employeemanagement.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PromotionRequestDTO {

    @NotBlank(message = "New position is required")
    private String newPosition;

    @NotNull(message = "New salary is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "New salary must be greater than 0")
    private BigDecimal newSalary;
}
