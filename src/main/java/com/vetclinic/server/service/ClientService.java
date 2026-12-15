package com.vetclinic.server.service;

import com.vetclinic.server.dto.ClientRequest;
import com.vetclinic.server.dto.ClientResponse;
import com.vetclinic.server.exception.BusinessRuleException;
import com.vetclinic.server.exception.ResourceNotFoundException;
import com.vetclinic.server.model.Pet;
import com.vetclinic.server.model.Role;
import com.vetclinic.server.model.User;
import com.vetclinic.server.model.UserRole;
import com.vetclinic.server.repository.PetRepository;
import com.vetclinic.server.repository.RoleRepository;
import com.vetclinic.server.repository.UserRepository;
import com.vetclinic.server.repository.UserRoleRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ClientService {

    private static final String CLIENT_ROLE_NAME = "CLIENT";

    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final RoleRepository roleRepository;
    private final PetRepository petRepository;

    public List<ClientResponse> searchClients(String lastName, String phone) {
        String cleanLastName = lastName == null ? null : lastName.trim();
        String cleanPhone = phone == null ? null : phone.trim();

        return userRepository.searchByRoleAndFilters(CLIENT_ROLE_NAME, cleanLastName, cleanPhone)
            .stream()
            .map(this::toResponse)
            .toList();
    }

    public ClientResponse getClientById(Integer id) {
        User user = findClientUserOrThrow(id);
        return toResponse(user);
    }

    @Transactional
    public ClientResponse createClient(ClientRequest request) {
        String normalizedPhone = request.phone().trim();
        if (userRepository.existsByPhone(normalizedPhone)) {
            throw new BusinessRuleException("Пользователь с таким номером телефона уже существует");
        }

        User user = new User();
        user.setFirstName(request.firstName().trim());
        user.setLastName(request.lastName().trim());
        user.setMiddleName(normalizeNullable(request.middleName()));
        user.setPhone(normalizedPhone);
        user.setAddress(normalizeNullable(request.address()));
        user.setSpecialization(null);

        User savedUser = userRepository.save(user);

        Role clientRole = roleRepository.findByName(CLIENT_ROLE_NAME)
            .orElseGet(() -> {
                Role role = new Role();
                role.setName(CLIENT_ROLE_NAME);
                return roleRepository.save(role);
            });

        UserRole userRole = new UserRole();
        userRole.setUser(savedUser);
        userRole.setRole(clientRole);
        userRole.setEmail(null);
        userRole.setPasswordHash(null);
        userRole.setIsActive(true);
        userRoleRepository.save(userRole);

        log.info("Зарегистрирован клиент id={}, телефон={}", savedUser.getId(), savedUser.getPhone());
        return toResponse(savedUser);
    }

    @Transactional
    public ClientResponse updateClient(Integer id, ClientRequest request) {
        User user = findClientUserOrThrow(id);

        String normalizedPhone = request.phone().trim();
        if (userRepository.existsByPhoneAndIdNot(normalizedPhone, id)) {
            throw new BusinessRuleException("Этот номер телефона уже используется другим пользователем");
        }

        user.setFirstName(request.firstName().trim());
        user.setLastName(request.lastName().trim());
        user.setMiddleName(normalizeNullable(request.middleName()));
        user.setPhone(normalizedPhone);
        user.setAddress(normalizeNullable(request.address()));

        User savedUser = userRepository.save(user);
        log.info("Обновлены данные клиента id={}", savedUser.getId());
        return toResponse(savedUser);
    }

    private User findClientUserOrThrow(Integer userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Клиент с id=" + userId + " не найден"));

        if (!userRoleRepository.existsByUserIdAndRole_Name(userId, CLIENT_ROLE_NAME)) {
            throw new BusinessRuleException("Пользователь с id=" + userId + " не имеет роли клиента");
        }
        return user;
    }

    private ClientResponse toResponse(User user) {
        boolean active = userRoleRepository.findByUserIdAndRole_Name(user.getId(), CLIENT_ROLE_NAME)
            .map(ur -> Boolean.TRUE.equals(ur.getIsActive()))
            .orElse(true);

        List<ClientResponse.PetSummaryResponse> pets = petRepository.findByOwnerId(user.getId())
            .stream()
            .map(this::toPetSummary)
            .toList();

        return new ClientResponse(
            user.getId(),
            user.getFirstName(),
            user.getLastName(),
            user.getMiddleName(),
            user.getPhone(),
            user.getAddress(),
            active,
            pets
        );
    }

    private ClientResponse.PetSummaryResponse toPetSummary(Pet pet) {
        return new ClientResponse.PetSummaryResponse(
            pet.getId(),
            pet.getName(),
            pet.getAnimalType().name(),
            pet.getBreed(),
            pet.getStatus().name()
        );
    }

    private String normalizeNullable(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}