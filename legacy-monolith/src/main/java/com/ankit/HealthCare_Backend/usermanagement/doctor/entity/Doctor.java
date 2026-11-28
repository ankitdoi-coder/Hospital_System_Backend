package com.ankit.HealthCare_Backend.usermanagement.doctor.entity;

import com.ankit.HealthCare_Backend.usermanagement.user.entity.User;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "doctors")
public class Doctor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true) // A user can only be one doctor
    private User user;

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    @Column(name = "specialization", nullable = false)
    private String specialty;

    @Column(name="is_approved",nullable = false)
    private boolean isApproved = false;

    @Column(name = "experience_years")
    private Integer experience;

    @Transient
    private String contactNumber;

    @Column(name="profile_picture")
    private String profilePicture;  //stores the url of PFP

    @Column(name="address")
    private String address;

    @Column(name="phone")
    private String phone;

    @Column(name="date_of_birth")
    private LocalDate dob;

}
