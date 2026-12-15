USE vet_clinic;

SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS Payment;
DROP TABLE IF EXISTS MedicationOnAppointment;
DROP TABLE IF EXISTS ServiceOnAppointment;
DROP TABLE IF EXISTS MedicalFile;
DROP TABLE IF EXISTS AppointmentConclusion;
DROP TABLE IF EXISTS Appointment;
DROP TABLE IF EXISTS Pet;
DROP TABLE IF EXISTS Medication;
DROP TABLE IF EXISTS Service;
DROP TABLE IF EXISTS Schedule;
DROP TABLE IF EXISTS UserRole;
DROP TABLE IF EXISTS User;
DROP TABLE IF EXISTS Specialization;
DROP TABLE IF EXISTS Role;

SET FOREIGN_KEY_CHECKS = 1;


CREATE TABLE Role (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE
) ENGINE=InnoDB;


CREATE TABLE Specialization (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE
) ENGINE=InnoDB;


CREATE TABLE User (
    id INT AUTO_INCREMENT PRIMARY KEY,
    specializationId INT NULL,
    phone VARCHAR(25) NOT NULL UNIQUE,
    firstName VARCHAR(50) NOT NULL,
    lastName VARCHAR(50) NOT NULL,
    middleName VARCHAR(50) NULL,
    address VARCHAR(255) NULL,

    CONSTRAINT fkUserSpecialization
        FOREIGN KEY (specializationId)
        REFERENCES Specialization(id)
        ON DELETE RESTRICT
) ENGINE=InnoDB;


CREATE TABLE UserRole (
    id INT AUTO_INCREMENT PRIMARY KEY,
    userId INT NOT NULL,
    roleId INT NOT NULL,
    email VARCHAR(100) NULL UNIQUE,
    passwordHash VARCHAR(255) NULL,
    isActive BOOLEAN NOT NULL DEFAULT TRUE,
    registeredAt DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uqUserRole
        UNIQUE (userId, roleId),

    CONSTRAINT fkUserRoleUser
        FOREIGN KEY (userId)
        REFERENCES User(id)
        ON DELETE RESTRICT,

    CONSTRAINT fkUserRoleRole
        FOREIGN KEY (roleId)
        REFERENCES Role(id)
        ON DELETE RESTRICT
) ENGINE=InnoDB;


CREATE TABLE Schedule (
    id INT AUTO_INCREMENT PRIMARY KEY,
    doctorId INT NOT NULL,
    scheduleDate DATE NOT NULL,
    startTime TIME NOT NULL,
    endTime TIME NOT NULL,
    office VARCHAR(50) NOT NULL,

    CONSTRAINT chkScheduleTime
        CHECK (endTime > startTime),

    CONSTRAINT fkScheduleDoctor
        FOREIGN KEY (doctorId)
        REFERENCES User(id)
        ON DELETE RESTRICT,

    INDEX idxScheduleDoctorDate (doctorId, scheduleDate)
) ENGINE=InnoDB;


CREATE TABLE Pet (
    id INT AUTO_INCREMENT PRIMARY KEY,
    ownerId INT NOT NULL,
    name VARCHAR(50) NOT NULL,

    animalType VARCHAR(30) NOT NULL,
    breed VARCHAR(100) NULL,
    color VARCHAR(50) NULL,
    birthDate DATE NULL,
    chipNumber VARCHAR(50) NULL UNIQUE,
    gender VARCHAR(30) NULL,

    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',

    CONSTRAINT chkPetAnimalType
        CHECK (animalType IN (
            'CAT', 'DOG', 'BIRD', 'RODENT', 'REPTILE', 'OTHER'
        )),

    CONSTRAINT chkPetGender
        CHECK (gender IS NULL OR gender IN ('MALE', 'FEMALE')),

    CONSTRAINT chkPetStatus
        CHECK (status IN ('ACTIVE', 'DECEASED')),

    CONSTRAINT fkPetOwner
        FOREIGN KEY (ownerId)
        REFERENCES User(id)
        ON DELETE RESTRICT
) ENGINE=InnoDB;


CREATE TABLE Appointment (
    id INT AUTO_INCREMENT PRIMARY KEY,
    petId INT NOT NULL,
    doctorId INT NULL,
    startDateTime DATETIME NOT NULL,
    endDateTime DATETIME NULL,

    status VARCHAR(30) NOT NULL DEFAULT 'SCHEDULED',

    visitReason VARCHAR(500) NULL,
    createdAt DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chkAppointmentStatus
        CHECK (status IN (
            'SCHEDULED',
            'WAITING',
            'IN_PROGRESS',
            'COMPLETED',
            'CANCELLED',
            'NO_SHOW'
        )),

    CONSTRAINT chkAppointmentTime
        CHECK (
            endDateTime IS NULL
            OR endDateTime > startDateTime
        ),

    CONSTRAINT chkAppointmentDoctor
        CHECK (
            doctorId IS NOT NULL
            OR status IN ('WAITING', 'CANCELLED', 'NO_SHOW')
        ),

    CONSTRAINT fkAppointmentPet
        FOREIGN KEY (petId)
        REFERENCES Pet(id)
        ON DELETE RESTRICT,

    CONSTRAINT fkAppointmentDoctor
        FOREIGN KEY (doctorId)
        REFERENCES User(id)
        ON DELETE RESTRICT,

    INDEX idxAppointmentDoctorStart (doctorId, startDateTime)
) ENGINE=InnoDB;


CREATE TABLE AppointmentConclusion (
    id INT AUTO_INCREMENT PRIMARY KEY,
    appointmentId INT NOT NULL UNIQUE,
    symptoms TEXT NULL,
    diagnosis TEXT NULL,
    treatmentPlan TEXT NULL,

    CONSTRAINT fkConclusionAppointment
        FOREIGN KEY (appointmentId)
        REFERENCES Appointment(id)
        ON DELETE RESTRICT
) ENGINE=InnoDB;


CREATE TABLE MedicalFile (
    id INT AUTO_INCREMENT PRIMARY KEY,
    conclusionId INT NOT NULL,

    fileType VARCHAR(30) NOT NULL,

    filePathInSystem VARCHAR(500) NOT NULL,
    fileName VARCHAR(255) NOT NULL,
    uploadedAt DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chkMedicalFileType
        CHECK (fileType IN (
            'DOCUMENT',
            'IMAGE',
            'XRAY',
            'LAB_RESULT'
        )),

    CONSTRAINT fkMedicalFileConclusion
        FOREIGN KEY (conclusionId)
        REFERENCES AppointmentConclusion(id)
        ON DELETE RESTRICT
) ENGINE=InnoDB;


CREATE TABLE Service (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL UNIQUE,
    price DECIMAL(10, 2) NOT NULL,

    CONSTRAINT chkServicePrice
        CHECK (price >= 0)
) ENGINE=InnoDB;


CREATE TABLE ServiceOnAppointment (
    id INT AUTO_INCREMENT PRIMARY KEY,
    appointmentId INT NOT NULL,
    serviceId INT NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    priceAtAppointment DECIMAL(10, 2) NOT NULL,

    CONSTRAINT chkServiceOnAppQuantity
        CHECK (quantity > 0),

    CONSTRAINT chkServiceOnAppPrice
        CHECK (priceAtAppointment >= 0),

    CONSTRAINT fkServiceOnAppointmentAppointment
        FOREIGN KEY (appointmentId)
        REFERENCES Appointment(id)
        ON DELETE RESTRICT,

    CONSTRAINT fkServiceOnAppointmentService
        FOREIGN KEY (serviceId)
        REFERENCES Service(id)
        ON DELETE RESTRICT
) ENGINE=InnoDB;


CREATE TABLE Medication (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL UNIQUE,
    description TEXT NULL,
    price DECIMAL(10, 2) NOT NULL,
    stockQuantity INT NOT NULL DEFAULT 0,
    isVaccine BOOLEAN NOT NULL DEFAULT FALSE,
    revaccinationDays INT NULL,

    CONSTRAINT chkMedicationPrice
        CHECK (price >= 0),

    CONSTRAINT chkMedicationStock
        CHECK (stockQuantity >= 0),

    CONSTRAINT chkMedicationRevac
        CHECK (
            revaccinationDays IS NULL
            OR revaccinationDays > 0
        )
) ENGINE=InnoDB;


CREATE TABLE MedicationOnAppointment (
    id INT AUTO_INCREMENT PRIMARY KEY,
    appointmentId INT NOT NULL,
    medicationId INT NOT NULL,
    dosage VARCHAR(255) NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    priceAtAppointment DECIMAL(10, 2) NOT NULL,

    CONSTRAINT chkMedOnAppQuantity
        CHECK (quantity > 0),

    CONSTRAINT chkMedOnAppPrice
        CHECK (priceAtAppointment >= 0),

    CONSTRAINT fkMedicationOnAppointmentAppointment
        FOREIGN KEY (appointmentId)
        REFERENCES Appointment(id)
        ON DELETE RESTRICT,

    CONSTRAINT fkMedicationOnAppointmentMedication
        FOREIGN KEY (medicationId)
        REFERENCES Medication(id)
        ON DELETE RESTRICT
) ENGINE=InnoDB;


CREATE TABLE Payment (
    id INT AUTO_INCREMENT PRIMARY KEY,
    appointmentId INT NOT NULL UNIQUE,
    amount DECIMAL(10, 2) NOT NULL,

    paymentStatus VARCHAR(30) NOT NULL DEFAULT 'UNPAID',
    paymentMethod VARCHAR(30) NULL,
    paidAt DATETIME NULL,

    CONSTRAINT chkPaymentAmount
        CHECK (amount >= 0),

    CONSTRAINT chkPaymentStatus
        CHECK (paymentStatus IN (
            'UNPAID', 'PAID', 'REFUNDED'
        )),

    CONSTRAINT chkPaymentMethod
        CHECK (
            paymentMethod IS NULL
            OR paymentMethod IN ('CASH', 'CARD')
        ),

    CONSTRAINT fkPaymentAppointment
        FOREIGN KEY (appointmentId)
        REFERENCES Appointment(id)
        ON DELETE RESTRICT
) ENGINE=InnoDB;

-- Роли и специализация
INSERT INTO Role (name) VALUES ('ADMIN'), ('DOCTOR'), ('CLIENT');
INSERT INTO Specialization (name) VALUES ('Терапевт');

-- Пользователи (админ, врач, клиент)
INSERT INTO User (specializationId, phone, firstName, lastName, middleName, address)
VALUES
    (NULL, '+375(29)100-00-01', 'Анна', 'Смирнова', 'Олеговна', 'г. Минск, ул. Ленина, 10'),
    (1,    '+375(29)200-00-02', 'Иван', 'Петров',   'Сергеевич', 'г. Минск, пр. Независимости, 25'),
    (NULL, '+375(29)300-00-03', 'Мария', 'Козлова', 'Андреевна', 'г. Минск, ул. Сурганова, 5');

-- Привязка ролей
INSERT INTO UserRole (userId, roleId, email, passwordHash, isActive)
VALUES
    (1, 1, 'admin@vetclinic.local',  '$2a$10$examplehashadmin000000000000000000000000000000000000000', TRUE),
    (2, 2, 'doctor@vetclinic.local', '$2a$10$examplehashdoctor00000000000000000000000000000000000000', TRUE),
    (3, 3, NULL, NULL, TRUE);

-- Питомец клиента (id клиента = 3)
INSERT INTO Pet (ownerId, name, animalType, breed, color, birthDate, chipNumber, gender, status)
VALUES
    (3, 'Барсик', 'CAT', 'Британская короткошёрстная', 'Серый', '2022-05-15', 'CHIP-0001', 'MALE', 'ACTIVE');

-- Услуга и препарат
INSERT INTO Service (name, price)
VALUES ('Первичный осмотр', 45.00);

INSERT INTO Medication (name, description, price, stockQuantity, isVaccine, revaccinationDays)
VALUES ('Вакцина Нобивак', 'Комплексная вакцина', 30.00, 15, TRUE, 365);