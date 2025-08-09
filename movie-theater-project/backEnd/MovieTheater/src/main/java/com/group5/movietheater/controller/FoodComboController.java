package com.group5.movietheater.controller;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.web.bind.annotation.*;

import com.group5.movietheater.dto.request.FoodComboRequest;
import com.group5.movietheater.dto.response.ResponseObject;
import com.group5.movietheater.service.FoodComboService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;

@EnableMethodSecurity
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@SecurityRequirement(name = "api")
public class FoodComboController {

    private static final String ADMIN_ROLE = "hasRole('ADMIN')";
    
    private final FoodComboService foodComboService;

    // Member APIs - chỉ trả về active combos, không có status
    @GetMapping("/foodCombos/getAll")
    public ResponseEntity<ResponseObject> getAllCombos() {
        return buildResponse(foodComboService.getAllCombos());
    }

    @GetMapping("/foodCombos/{id}")
    public ResponseEntity<ResponseObject> getComboById(@PathVariable("id") Long comboId) {
        return buildResponse(foodComboService.getComboById(comboId));
    }

    // Admin APIs - trả về tất cả combos (active + soft deleted), có status
    @PreAuthorize(ADMIN_ROLE)
    @GetMapping("/admin/foodCombos/getAll")
    public ResponseEntity<ResponseObject> getAllCombosForAdmin() {
        return buildResponse(foodComboService.getAllCombosForAdmin());
    }

    @PreAuthorize(ADMIN_ROLE)
    @GetMapping("/admin/foodCombos/{id}")
    public ResponseEntity<ResponseObject> getComboByIdForAdmin(@PathVariable("id") Long comboId) {
        return buildResponse(foodComboService.getComboByIdForAdmin(comboId));
    }

    // Common APIs - Chỉ admin mới có quyền tạo, sửa, xóa
    @PreAuthorize(ADMIN_ROLE)
    @PostMapping("/foodCombos")
    public ResponseEntity<ResponseObject> createCombo(@Valid @RequestBody FoodComboRequest request) {
        return buildResponse(foodComboService.createCombo(request));
    }

    @PreAuthorize(ADMIN_ROLE)
    @PutMapping("/foodCombos/{id}")
    public ResponseEntity<ResponseObject> updateCombo(
            @PathVariable Long id, @Valid @RequestBody FoodComboRequest request) {
        return buildResponse(foodComboService.updateCombo(id, request));
    }

    @PreAuthorize(ADMIN_ROLE)
    @DeleteMapping("/foodCombos/{id}")
    public ResponseEntity<ResponseObject> deleteFoodCombo(@PathVariable Long id) {
        return buildResponse(foodComboService.deleteCombo(id));
    }

    @PreAuthorize(ADMIN_ROLE)
    @PatchMapping("/foodCombos/{id}/activate")
    public ResponseEntity<ResponseObject> activateFoodCombo(@PathVariable Long id) {
        return buildResponse(foodComboService.activateCombo(id));
    }

    private ResponseEntity<ResponseObject> buildResponse(ResponseObject response) {
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}
