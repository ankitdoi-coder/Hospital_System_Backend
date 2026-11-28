package com.healthcare.user.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DoctorResponseDTO {
    private Long id;
    private Long userId;
    private String fullName;
    private String firstName;
    private String lastName;
    private String email;
    private String specialization;
    private String specialty;
    private String department;
    private String qualification;
    private Integer experienceYears;
    private String experience;
    private Double consultationFee;
    private boolean isApproved;
    private String profilePicture;
}
