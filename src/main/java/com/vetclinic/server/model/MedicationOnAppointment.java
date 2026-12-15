package com.vetclinic.server.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "MedicationOnAppointment")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MedicationOnAppointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "appointmentId", nullable = false)
    private Appointment appointment;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "medicationId", nullable = false)
    private Medication medication;

    @Column(name = "dosage", nullable = false, length = 255)
    private String dosage;

    @Column(name = "quantity", nullable = false)
    private Integer quantity = 1;

    @Column(name = "priceAtAppointment", nullable = false, precision = 10, scale = 2)
    private BigDecimal priceAtAppointment;
}