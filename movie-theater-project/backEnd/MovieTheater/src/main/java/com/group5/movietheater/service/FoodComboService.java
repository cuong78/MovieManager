package com.group5.movietheater.service;

import com.group5.movietheater.dto.request.FoodComboRequest;
import com.group5.movietheater.dto.response.ResponseObject;

public interface FoodComboService {
    // Member APIs - chỉ trả về active combos, không có status
    ResponseObject getAllCombos();
    ResponseObject getComboById(Long comboId);

    // Admin APIs - trả về tất cả combos (active + soft deleted), có status
    ResponseObject getAllCombosForAdmin();
    ResponseObject getComboByIdForAdmin(Long comboId);

    // Common APIs
    ResponseObject createCombo(FoodComboRequest request);
    ResponseObject updateCombo(Long id, FoodComboRequest request);
    ResponseObject deleteCombo(Long id);
    ResponseObject activateCombo(Long id); // Restore soft deleted combo
}
