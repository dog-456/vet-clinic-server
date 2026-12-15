package com.vetclinic.server.service;

import com.vetclinic.server.dto.PetRequest;
import com.vetclinic.server.dto.PetResponse;
import com.vetclinic.server.exception.BusinessRuleException;
import com.vetclinic.server.exception.ResourceNotFoundException;
import com.vetclinic.server.model.Pet;
import com.vetclinic.server.model.User;
import com.vetclinic.server.model.enums.PetStatus;
import com.vetclinic.server.repository.PetRepository;
import com.vetclinic.server.repository.UserRepository;
import com.vetclinic.server.repository.UserRoleRepository;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PetService {

    private static final String CLIENT_ROLE_NAME = "CLIENT";

    private final PetRepository petRepository;
    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;

    public List<PetResponse> getAllPets() {
        return petRepository.findAll()
            .stream()
            .map(this::toResponse)
            .toList();
    }

    public List<PetResponse> searchPets(String name, Integer ownerId) {
        String cleanName = name == null ? null : name.trim();
        boolean hasName = cleanName != null && !cleanName.isEmpty();

        if (ownerId != null) {
            findValidOwnerOrThrow(ownerId);
            String lowerName = hasName ? cleanName.toLowerCase() : null;
            return petRepository.findByOwnerId(ownerId)
                .stream()
                .filter(pet -> !hasName || (pet.getName() != null && pet.getName().toLowerCase().contains(lowerName)))
                .map(this::toResponse)
                .toList();
        }

        if (hasName) {
            return petRepository.findByNameContainingIgnoreCase(cleanName)
                .stream()
                .map(this::toResponse)
                .toList();
        }

        return getAllPets();
    }

    public List<PetResponse> getPetsByOwnerId(Integer ownerId) {
        findValidOwnerOrThrow(ownerId);
        return petRepository.findByOwnerId(ownerId)
            .stream()
            .map(this::toResponse)
            .toList();
    }

    public PetResponse getPetById(Integer id) {
        Pet pet = findPetOrThrow(id);
        return toResponse(pet);
    }

    @Transactional
    public PetResponse createPet(PetRequest request) {
        User owner = findValidOwnerOrThrow(request.ownerId());
        validateBirthDate(request.birthDate());

        String normalizedChip = normalizeNullable(request.chipNumber());
        if (normalizedChip != null && petRepository.existsByChipNumber(normalizedChip)) {
            throw new BusinessRuleException("Питомец с таким номером чипа уже зарегистрирован");
        }

        Pet pet = new Pet();
        pet.setOwner(owner);
        pet.setName(request.name().trim());
        pet.setAnimalType(request.animalType());
        pet.setBreed(normalizeNullable(request.breed()));
        pet.setColor(normalizeNullable(request.color()));
        pet.setBirthDate(request.birthDate());
        pet.setChipNumber(normalizedChip);
        pet.setGender(request.gender());
        pet.setStatus(PetStatus.ACTIVE);

        Pet saved = petRepository.save(pet);
        log.info("Зарегистрирован питомец id={}, кличка='{}', владелецId={}",
            saved.getId(), saved.getName(), owner.getId());
        return toResponse(saved);
    }

    @Transactional
    public PetResponse updatePet(Integer id, PetRequest request) {
        Pet pet = findPetOrThrow(id);
        User owner = findValidOwnerOrThrow(request.ownerId());
        validateBirthDate(request.birthDate());

        String normalizedChip = normalizeNullable(request.chipNumber());
        if (normalizedChip != null && petRepository.existsByChipNumberAndIdNot(normalizedChip, id)) {
            throw new BusinessRuleException("Этот номер чипа уже закреплён за другим питомцем");
        }

        pet.setOwner(owner);
        pet.setName(request.name().trim());
        pet.setAnimalType(request.animalType());
        pet.setBreed(normalizeNullable(request.breed()));
        pet.setColor(normalizeNullable(request.color()));
        pet.setBirthDate(request.birthDate());
        pet.setChipNumber(normalizedChip);
        pet.setGender(request.gender());

        Pet saved = petRepository.save(pet);
        log.info("Обновлена карточка питомца id={}", saved.getId());
        return toResponse(saved);
    }

    @Transactional
    public PetResponse changeStatus(Integer id, PetStatus status) {
        if (status == null) {
            throw new BusinessRuleException("Статус питомца не может быть пустым");
        }
        Pet pet = findPetOrThrow(id);
        pet.setStatus(status);
        Pet saved = petRepository.save(pet);
        log.info("Изменён статус питомца id={} на {}", saved.getId(), saved.getStatus());
        return toResponse(saved);
    }

    private Pet findPetOrThrow(Integer petId) {
        return petRepository.findById(petId)
            .orElseThrow(() -> new ResourceNotFoundException("Питомец с id=" + petId + " не найден"));
    }

    private User findValidOwnerOrThrow(Integer ownerId) {
        User owner = userRepository.findById(ownerId)
            .orElseThrow(() -> new ResourceNotFoundException("Владелец с id=" + ownerId + " не найден"));

        if (!userRoleRepository.existsByUserIdAndRole_Name(ownerId, CLIENT_ROLE_NAME)) {
            throw new BusinessRuleException("Указанный пользователь не является клиентом (нет роли CLIENT)");
        }
        return owner;
    }

    private void validateBirthDate(LocalDate birthDate) {
        if (birthDate != null && birthDate.isAfter(LocalDate.now())) {
            throw new BusinessRuleException("Дата рождения питомца не может быть в будущем");
        }
    }

    private String normalizeNullable(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private PetResponse toResponse(Pet pet) {
        User owner = pet.getOwner();
        String fullName = buildFullName(owner);
        return new PetResponse(
            pet.getId(),
            owner.getId(),
            fullName,
            owner.getPhone(),
            pet.getName(),
            pet.getAnimalType(),
            pet.getBreed(),
            pet.getColor(),
            pet.getBirthDate(),
            pet.getChipNumber(),
            pet.getGender(),
            pet.getStatus(),
            false
        );
    }

    private String buildFullName(User user) {
        StringBuilder sb = new StringBuilder(user.getLastName()).append(" ").append(user.getFirstName());
        if (user.getMiddleName() != null && !user.getMiddleName().isBlank()) {
            sb.append(" ").append(user.getMiddleName());
        }
        return sb.toString();
    }
}