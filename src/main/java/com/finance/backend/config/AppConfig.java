package com.finance.backend.config;

import com.finance.backend.entity.Transaction;
import com.finance.backend.entity.User;
import com.finance.backend.enums.Role;
import com.finance.backend.enums.TransactionType;
import com.finance.backend.repository.TransactionRepository;
import com.finance.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;

@Configuration
@EnableJpaAuditing
@RequiredArgsConstructor
@Slf4j
public class AppConfig {

    @Bean
    public CommandLineRunner seedData(UserRepository userRepo,
                                      TransactionRepository txRepo,
                                      PasswordEncoder encoder) {
        return args -> {
            if (userRepo.count() > 0) return;

            // Seed users
            User admin = userRepo.save(User.builder()
                    .username("admin").email("admin@finance.com")
                    .password(encoder.encode("admin123")).role(Role.ADMIN).active(true).build());

            userRepo.save(User.builder()
                    .username("analyst").email("analyst@finance.com")
                    .password(encoder.encode("analyst123")).role(Role.ANALYST).active(true).build());

            userRepo.save(User.builder()
                    .username("viewer").email("viewer@finance.com")
                    .password(encoder.encode("viewer123")).role(Role.VIEWER).active(true).build());

            // Seed sample transactions
            String[][] data = {
                {"5000","INCOME","Salary","2024-01-05","Monthly salary"},
                {"1200","EXPENSE","Rent","2024-01-10","Monthly rent"},
                {"300","EXPENSE","Food","2024-01-15","Groceries"},
                {"6000","INCOME","Salary","2024-02-05","Monthly salary"},
                {"150","EXPENSE","Travel","2024-02-12","Bus pass"},
                {"200","EXPENSE","Food","2024-02-20","Dining out"},
                {"5500","INCOME","Salary","2024-03-05","Monthly salary"},
                {"800","INCOME","Freelance","2024-03-18","Web project"},
                {"500","EXPENSE","Utilities","2024-03-22","Electricity & water"},
                {"400","EXPENSE","Food","2024-03-28","Monthly groceries"},
            };

            for (String[] row : data) {
                txRepo.save(Transaction.builder()
                        .amount(new BigDecimal(row[0]))
                        .type(TransactionType.valueOf(row[1]))
                        .category(row[2])
                        .date(LocalDate.parse(row[3]))
                        .notes(row[4])
                        .deleted(false)
                        .createdBy(admin)
                        .build());
            }

            log.info("✅ Seed data loaded. Login with admin/admin123, analyst/analyst123, viewer/viewer123");
        };
    }
}
