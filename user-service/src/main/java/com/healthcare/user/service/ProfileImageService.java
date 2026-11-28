package com.healthcare.user.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.healthcare.user.entity.Doctor;
import com.healthcare.user.entity.Patient;
import com.healthcare.user.enums.Role;
import com.healthcare.user.repository.DoctorRepository;
import com.healthcare.user.repository.PatientRepository;
import com.healthcare.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ProfileImageService {
    private final Cloudinary cloudinary;
    private final UserRepository userRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;

    @Transactional
    public String upload(String email, MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) throw new IllegalArgumentException("File is empty");
        if (file.getContentType() == null || !file.getContentType().startsWith("image/")) {
            throw new IllegalArgumentException("File must be an image");
        }
        if (file.getSize() > 5L * 1024 * 1024) {
            throw new IllegalArgumentException("File size must be less than 5MB");
        }

        var user = userRepository.findByEmail(email.toLowerCase().trim())
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));
        Patient patient = null;
        Doctor doctor = null;
        if (user.getRole() == Role.ROLE_PATIENT) {
            patient = patientRepository.findByUserId(user.getId())
                    .orElseThrow(() -> new IllegalArgumentException("Patient profile not found"));
        } else if (user.getRole() == Role.ROLE_DOCTOR) {
            doctor = doctorRepository.findByUserId(user.getId())
                    .orElseThrow(() -> new IllegalArgumentException("Doctor profile not found"));
        } else {
            throw new IllegalArgumentException("Profile pictures are only available for patient and doctor accounts");
        }

        Map<?, ?> result = cloudinary.uploader().upload(file.getBytes(),
                ObjectUtils.asMap("folder", "healthcare/profiles", "resource_type", "image"));
        String imageUrl = (String) result.get("secure_url");
        if (patient != null) {
            patient.setProfilePicture(imageUrl);
        } else {
            doctor.setProfilePicture(imageUrl);
        }
        return imageUrl;
    }

    @Transactional
    public void delete(String email) throws IOException {
        var user = userRepository.findByEmail(email.toLowerCase().trim())
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));
        String imageUrl;
        if (user.getRole() == Role.ROLE_PATIENT) {
            Patient patient = patientRepository.findByUserId(user.getId())
                    .orElseThrow(() -> new IllegalArgumentException("Patient profile not found"));
            imageUrl = patient.getProfilePicture();
            patient.setProfilePicture(null);
        } else if (user.getRole() == Role.ROLE_DOCTOR) {
            Doctor doctor = doctorRepository.findByUserId(user.getId())
                    .orElseThrow(() -> new IllegalArgumentException("Doctor profile not found"));
            imageUrl = doctor.getProfilePicture();
            doctor.setProfilePicture(null);
        } else {
            throw new IllegalArgumentException("Profile pictures are only available for patient and doctor accounts");
        }

        String publicId = imageUrl == null ? null : extractPublicId(imageUrl);
        if (publicId != null) cloudinary.uploader().destroy(publicId, ObjectUtils.asMap("invalidate", true));
    }

    private String extractPublicId(String imageUrl) {
        int uploadIndex = imageUrl.indexOf("/upload/");
        if (uploadIndex < 0) return null;
        String path = imageUrl.substring(uploadIndex + "/upload/".length());
        String[] segments = path.split("/", 2);
        if (segments.length == 2 && segments[0].matches("v\\d+")) path = segments[1];
        int extensionIndex = path.lastIndexOf('.');
        return extensionIndex > 0 ? path.substring(0, extensionIndex) : path;
    }
}
