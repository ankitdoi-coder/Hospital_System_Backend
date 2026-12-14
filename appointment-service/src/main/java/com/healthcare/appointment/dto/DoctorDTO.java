package com.healthcare.appointment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DoctorDTO {
    private Long id;
    private Long userId;
    private String fullName;
    private String firstName;
    private String lastName;
    private String email;
    private String specialization;
    private String specialty;
    private String department;
    private Double consultationFee;
    private String profilePicture;
}
