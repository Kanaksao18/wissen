package com.seat.service;

import com.seat.dto.request.LoginRequest;
import com.seat.dto.response.LoginResponse;
import com.seat.dto.response.UserInfo;
import com.seat.entity.Employee;
import com.seat.repository.EmployeeRepository;
import com.seat.security.JwtService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private static final String TOKEN_TYPE = "Bearer";

    private final EmployeeRepository employeeRepository;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthService(EmployeeRepository employeeRepository,
                       JwtService jwtService,
                       AuthenticationManager authenticationManager) {
        this.employeeRepository = employeeRepository;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        // authenticate credentials; result not needed as exception is thrown on failure
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
        Employee employee = employeeRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalStateException("User not found after authentication"));
        String token = jwtService.generateToken(
                employee.getId(),
                employee.getEmail(),
                employee.getEmployeeId(),
                Boolean.TRUE.equals(employee.getIsAdmin()),
                employee.getBatch().getBatchName().name()
        );
        log.info("User logged in: {}", employee.getEmail());
        return LoginResponse.builder()
                .accessToken(token)
                .tokenType(TOKEN_TYPE)
                .expiresInMs(jwtService.getExpirationMs())
                .user(UserInfo.builder()
                        .id(employee.getId())
                        .email(employee.getEmail())
                        .fullName(employee.getFullName())
                        .employeeId(employee.getEmployeeId())
                        .batchName(employee.getBatch().getBatchName().name())
                        .isAdmin(Boolean.TRUE.equals(employee.getIsAdmin()))
                        .build())
                .build();
    }
}
