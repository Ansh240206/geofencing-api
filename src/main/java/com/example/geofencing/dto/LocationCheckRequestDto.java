package com.example.geofencing.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LocationCheckRequestDto {

    @NotNull(message = "Location coordinates are required")
    @Valid
    private CoordinateDto location;
}
