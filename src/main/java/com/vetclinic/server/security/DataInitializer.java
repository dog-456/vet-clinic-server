package com.vetclinic.server.security;

import com.vetclinic.server.model.Role;
import com.vetclinic.server.model.User;
import com.vetclinic.server.model.UserRole;
import com.vetclinic.server.repository.RoleRepository;
import com.vetclinic.server.repository.UserRepository;
import com.vetclinic.server.repository.UserRoleRepository;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner initSecurityData() {
        return args -> seedInitialAccounts();
    }

    @Transactional
    public void seedInitialAccounts() {
        Role adminRole = ensureRole("ADMIN");
        Role doctorRole = ensureRole("DOCTOR");
        Role clientRole = ensureRole("CLIENT");

        ensureAccount("+375(29)100-00-01", "Администратор", "Системы", null,
            "admin@vetclinic.local", "admin123", adminRole, true);

        ensureAccount("+375(29)100-00-02", "Алексей", "Врачов", "Сергеевич",
            "doctor@vetclinic.local", "doctor123", doctorRole, true);

        ensureAccount("+375(29)100-00-03", "Мария", "Клиентская", null,
            "client@vetclinic.local", "client123", clientRole, true);

        ensureAccount("+375(29)100-00-04", "Олег", "Уволенный", null,
            "fired@vetclinic.local", "fired123", doctorRole, false);
    }

    private Role ensureRole(String roleName) {
        return roleRepository.findByName(roleName)
            .orElseGet(() -> {
                Role role = new Role();
                role.setName(roleName);
                Role saved = roleRepository.save(role);
                log.info("Создана роль: {}", saved.getName());
                return saved;
            });
    }

    private void ensureAccount(
        String phone,
        String firstName,
        String lastName,
        String middleName,
        String email,
        String rawPassword,
        Role role,
        boolean active
    ) {
        if (userRoleRepository.findByEmail(email).isPresent()) {
            return;
        }

        User user = userRepository.findByPhone(phone)
            .orElseGet(() -> {
                User newUser = new User();
                newUser.setPhone(phone);
                newUser.setFirstName(firstName);
                newUser.setLastName(lastName);
                newUser.setMiddleName(middleName);
                return userRepository.save(newUser);
            });

        UserRole userRole = new UserRole();
        userRole.setUser(user);
        userRole.setRole(role);
        userRole.setEmail(email);
        userRole.setPasswordHash(passwordEncoder.encode(rawPassword));
        userRole.setIsActive(active);
        userRole.setRegisteredAt(LocalDateTime.now());

        userRoleRepository.save(userRole);
        log.info("Создан тестовый аккаунт: {} (роль: {}, активен: {})", email, role.getName(), active);
    }
}