package com.vetclinic.server.model;

import com.vetclinic.server.model.enums.MedicalFileType;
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
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "MedicalFile")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MedicalFile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "conclusionId", nullable = false)
    private AppointmentConclusion conclusion;

    @Enumerated(EnumType.STRING)
    @Column(name = "fileType", nullable = false, length = 30)
    private MedicalFileType fileType;

    @Column(name = "filePathInSystem", nullable = false, length = 500)
    private String filePathInSystem;

    @Column(name = "fileName", nullable = false, length = 255)
    private String fileName;

    @Column(name = "uploadedAt", nullable = false, insertable = false, updatable = false)
    private LocalDateTime uploadedAt;
}