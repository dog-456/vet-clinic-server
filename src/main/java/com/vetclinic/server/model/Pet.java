package com.vetclinic.server.model;

import com.vetclinic.server.model.enums.AnimalType;
import com.vetclinic.server.model.enums.PetGender;
import com.vetclinic.server.model.enums.PetStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "Pet")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Pet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ownerId", nullable = false)
    private User owner;

    @Column(name = "name", nullable = false, length = 50)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "animalType", nullable = false, length = 30)
    private AnimalType animalType;

    @Column(name = "breed", length = 100)
    private String breed;

    @Column(name = "color", length = 50)
    private String color;

    @Column(name = "birthDate")
    private LocalDate birthDate;

    @Column(name = "chipNumber", unique = true, length = 50)
    private String chipNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "gender", length = 30)
    private PetGender gender;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private PetStatus status = PetStatus.ACTIVE;
}