package com.healthcare.appointment.dto;

import com.healthcare.appointment.enums.AppointmentStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateStatusDTO {
    @NotNull(message = "Status cannot be null")
    private AppointmentStatus status;
}
