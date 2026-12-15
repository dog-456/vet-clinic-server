package com.vetclinic.server.security;

import com.vetclinic.server.model.UserRole;
import com.vetclinic.server.repository.UserRoleRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRoleRepository userRoleRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        UserRole userRole = userRoleRepository.findByEmail(email)
            .orElseThrow(() -> {
                log.warn("Попытка входа с несуществующим email: {}", email);
                return new UsernameNotFoundException("Пользователь с email " + email + " не найден");
            });

        if (userRole.getPasswordHash() == null || userRole.getPasswordHash().isBlank()) {
            log.warn("Попытка входа в учётную запись без пароля: {}", email);
            throw new UsernameNotFoundException("Для учётной записи " + email + " не задан пароль");
        }

        String rawRoleName = userRole.getRole().getName().trim().toUpperCase();
        String authorityName = rawRoleName.startsWith("ROLE_") ? rawRoleName : "ROLE_" + rawRoleName;

        boolean enabled = Boolean.TRUE.equals(userRole.getIsActive());

        return User.builder()
            .username(userRole.getEmail())
            .password(userRole.getPasswordHash())
            .disabled(!enabled)
            .authorities(List.of(new SimpleGrantedAuthority(authorityName)))
            .build();
    }
}