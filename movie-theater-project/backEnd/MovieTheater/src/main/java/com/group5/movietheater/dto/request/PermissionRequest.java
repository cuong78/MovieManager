package com.group5.movietheater.dto.request;

import jakarta.validation.constraints.NotBlank;

import lombok.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PermissionRequest {
    @NotBlank(message = "Permission name is required")
    private String name;

    private String code;
    private String description;
}
