package com.ankit.HealthCare_Backend.billing.entity;

import com.ankit.HealthCare_Backend.Audits.BaseAuditEntity;
import com.ankit.HealthCare_Backend.core.enums.BillingStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;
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
public class Billing extends BaseAuditEntity{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "Appointment Id", nullable = false)
    private Long appointmentId;
    
    @Column(name = "Amount",nullable = false)
    private int amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "Billing Status",nullable = false)
    private BillingStatus billing_status;   
}