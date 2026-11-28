package com.healthcare.user.dto;

import java.time.LocalDate;
import lombok.Data;

@Data
public class DoctorProfileDTO {
    private Long id;
    private Long userId;
    private String firstName;
    private String lastName;
    private String specialty;
    private String email;
    private String experience;
    private boolean isApproved;
    private String profilePicture;
    private String address;
    private String phone;
    private String contactNumber;
    private LocalDate dob;
    private String department;
    private String qualification;
    private Double consultationFee;
}
