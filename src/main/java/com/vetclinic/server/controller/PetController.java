package com.vetclinic.server.controller;

import com.vetclinic.server.dto.PetRequest;
import com.vetclinic.server.dto.PetResponse;
import com.vetclinic.server.dto.PetStatusRequest;
import com.vetclinic.server.service.PetService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/pets")
@RequiredArgsConstructor
public class PetController {

    private final PetService petService;

    @GetMapping
    public ResponseEntity<List<PetResponse>> searchPets(
        @RequestParam(required = false) String name,
        @RequestParam(required = false) Integer ownerId
    ) {
        return ResponseEntity.ok(petService.searchPets(name, ownerId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PetResponse> getPet(@PathVariable Integer id) {
        return ResponseEntity.ok(petService.getPetById(id));
    }

    @PostMapping
    public ResponseEntity<PetResponse> createPet(@Valid @RequestBody PetRequest request) {
        PetResponse created = petService.createPet(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PetResponse> updatePet(
        @PathVariable Integer id,
        @Valid @RequestBody PetRequest request
    ) {
        return ResponseEntity.ok(petService.updatePet(id, request));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<PetResponse> changePetStatus(
        @PathVariable Integer id,
        @Valid @RequestBody PetStatusRequest request
    ) {
        return ResponseEntity.ok(petService.changeStatus(id, request.status()));
    }
}