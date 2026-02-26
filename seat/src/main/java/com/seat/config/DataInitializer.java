package com.seat.config;

import com.seat.entity.Batch;
import com.seat.entity.Employee;
import com.seat.entity.Seat;
import com.seat.entity.SystemConfig;
import com.seat.repository.BatchRepository;
import com.seat.repository.EmployeeRepository;
import com.seat.repository.SeatRepository;
import com.seat.repository.SystemConfigRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

@Configuration
public class DataInitializer {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);
    private static final String ADMIN_EMAIL = "admin@company.com";
    private static final String DEFAULT_ADMIN_PASSWORD = "admin123";

    @Bean
    @Profile("!test")
    public ApplicationRunner initAdminUser(EmployeeRepository employeeRepository,
                                          BatchRepository batchRepository,
                                          SeatRepository seatRepository,
                                          SystemConfigRepository systemConfigRepository,
                                          PasswordEncoder passwordEncoder) {
        return args -> {
            Batch batchA = ensureBatch(batchRepository, Batch.BatchName.A, "Monday, Wednesday, Friday");
            ensureBatch(batchRepository, Batch.BatchName.B, "Tuesday, Thursday");

            ensureSeats(seatRepository, 50);
            ensureSystemConfig(systemConfigRepository);

            if (employeeRepository.findByEmail(ADMIN_EMAIL).isPresent()) {
                return;
            }
            Employee admin = Employee.builder()
                    .email(ADMIN_EMAIL)
                    .passwordHash(passwordEncoder.encode(DEFAULT_ADMIN_PASSWORD))
                    .fullName("Admin User")
                    .employeeId("EMP-ADMIN")
                    .batch(batchA)
                    .isAdmin(true)
                    .build();
            employeeRepository.save(admin);
            log.info("Default admin user created: {} / {}", ADMIN_EMAIL, DEFAULT_ADMIN_PASSWORD);
        };
    }

    private static Batch ensureBatch(BatchRepository batchRepository, Batch.BatchName batchName, String description) {
        Optional<Batch> existing = batchRepository.findByBatchName(batchName);
        if (existing.isPresent()) {
            return existing.get();
        }
        Batch created = Batch.builder()
                .batchName(batchName)
                .description(description)
                .build();
        Batch saved = batchRepository.save(created);
        log.info("Seeded batch {} ({})", batchName, description);
        return saved;
    }

    private static void ensureSeats(SeatRepository seatRepository, int totalSeats) {
        long current = seatRepository.count();
        if (current >= totalSeats) {
            return;
        }
        for (int i = (int) current + 1; i <= totalSeats; i++) {
            String seatNumber = String.format("S%02d", i);
            if (seatRepository.findBySeatNumber(seatNumber).isPresent()) {
                continue;
            }
            seatRepository.save(Seat.builder()
                    .seatNumber(seatNumber)
                    .floor(i <= 20 ? "1" : "2")
                    .zone(i <= 10 ? "Z1" : i <= 20 ? "Z2" : i <= 30 ? "Z1" : i <= 40 ? "Z2" : "Z3")
                    .isActive(true)
                    .build());
        }
        log.info("Seeded seats up to {}", totalSeats);
    }

    private static void ensureSystemConfig(SystemConfigRepository repo) {
        upsertConfig(repo, "MAX_DAYS_IN_ADVANCE", "14", "Maximum days in advance for booking");
        upsertConfig(repo, "TOTAL_SEATS", "50", "Total number of seats");
        upsertConfig(repo, "FLOATER_CUTOFF_HOUR", "15", "Hour (24h) after which unbooked seats become floaters");
    }

    private static void upsertConfig(SystemConfigRepository repo, String key, String value, String description) {
        if (repo.findById(key).isPresent()) {
            return;
        }
        repo.save(SystemConfig.builder()
                .configKey(key)
                .configValue(value)
                .description(description)
                .build());
    }
}
