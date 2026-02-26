package com.seat.security;

import com.seat.entity.Employee;
import com.seat.repository.EmployeeRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final EmployeeRepository employeeRepository;

    public UserDetailsServiceImpl(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Employee employee = employeeRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
        var authorities = Stream.of(
                        new SimpleGrantedAuthority("ROLE_USER"),
                        Boolean.TRUE.equals(employee.getIsAdmin()) ? new SimpleGrantedAuthority("ROLE_ADMIN") : null
                )
                .filter(a -> a != null)
                .collect(Collectors.toList());
        return new User(
                employee.getEmail(),
                employee.getPasswordHash(),
                true,
                true,
                true,
                true,
                authorities
        );
    }
}
