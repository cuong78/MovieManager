package com.group5.movietheater.dto.request;

import java.util.Set;

import jakarta.validation.constraints.NotBlank;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RoleRequest {
    @NotBlank
    private String name;

    private String description;
    private Set<String> permissionNames;
}
