package com.company.employeemanagement.service;

import com.company.employeemanagement.dto.AuthResponseDTO;
import com.company.employeemanagement.dto.LoginRequestDTO;
import com.company.employeemanagement.dto.RefreshTokenRequestDTO;
import com.company.employeemanagement.dto.RegisterRequestDTO;

public interface AuthService {

    AuthResponseDTO register(RegisterRequestDTO request);

    AuthResponseDTO login(LoginRequestDTO request);

    AuthResponseDTO refreshToken(RefreshTokenRequestDTO request);
}
