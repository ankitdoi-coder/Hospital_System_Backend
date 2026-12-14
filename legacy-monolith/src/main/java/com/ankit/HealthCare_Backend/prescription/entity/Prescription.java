package com.ankit.HealthCare_Backend.prescription.entity;

import com.ankit.HealthCare_Backend.Audits.BaseAuditEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Prescription extends BaseAuditEntity{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "appointment_Id", nullable = false)
    private Long appointmentId;

    @Column(name = "medication_details")
    private String medicationDetails;

    @Column(name = "dosage")
    private String dosages;

   
}