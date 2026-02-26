package com.seat.service;

import com.seat.entity.Employee;
import com.seat.exception.ResourceNotFoundException;
import com.seat.repository.EmployeeRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class CurrentUserService {

    private final EmployeeRepository employeeRepository;

    public CurrentUserService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    public String getCurrentUserEmail() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            return null;
        }
        return auth.getName();
    }

    public Long getCurrentUserId() {
        Employee employee = getCurrentEmployee();
        return employee != null ? employee.getId() : null;
    }

    public Employee getCurrentEmployee() {
        String email = getCurrentUserEmail();
        if (email == null) {
            return null;
        }
        return employeeRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "email", email));
    }
}
