package com.healthcare.user.dto;

import java.time.LocalDate;
import lombok.Data;

@Data
public class PatientProfileDTO {
    private Long id;
    private Long userId;
    private String firstName;
    private String lastName;
    private String contactNumber;
    private LocalDate dob;
    private String email;
    private String profilePicture;
    private String address;
    private String gender;
    private String bloodGroup;
}
