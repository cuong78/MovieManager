 package com.group5.movietheater.serviceimpl;

 import com.group5.movietheater.dto.request.PromotionRequest;
 import com.group5.movietheater.dto.response.PromotionResponse;
 import com.group5.movietheater.dto.response.ResponseObject;
 import com.group5.movietheater.entity.LoyaltyTier;
 import com.group5.movietheater.entity.Promotion;
 import com.group5.movietheater.exception.exceptions.BadRequestException;
 import com.group5.movietheater.exception.exceptions.ResourceNotFoundException;
 import com.group5.movietheater.repository.LoyaltyTierRepository;
 import com.group5.movietheater.repository.PromotionRepository;
 import com.group5.movietheater.service.PromotionService;
 import org.junit.jupiter.api.BeforeEach;
 import org.junit.jupiter.api.Test;
 import org.mockito.InjectMocks;
 import org.mockito.Mock;
 import org.mockito.MockitoAnnotations;
 import org.springframework.data.domain.Page;
 import org.springframework.data.domain.PageImpl;
 import org.springframework.data.domain.PageRequest;
 import org.springframework.data.domain.Pageable;
 import org.springframework.http.HttpStatus;
 import org.springframework.http.ResponseEntity;

 import java.math.BigDecimal;
 import java.time.LocalDateTime;
 import java.util.Collections;
 import java.util.List;
 import java.util.Map;
 import java.util.Optional;

 import static org.junit.jupiter.api.Assertions.*;
 import static org.mockito.ArgumentMatchers.*;
 import static org.mockito.Mockito.*;

 class PromotionServiceImplTest {

     @Mock
     private PromotionRepository promotionRepository;
     @Mock
     private LoyaltyTierRepository loyaltyTierRepository;
     @InjectMocks
     private PromotionServiceImpl promotionService;

     @BeforeEach
     void setUp() {
         MockitoAnnotations.openMocks(this);
     }

     @Test
     void testGetAllPromotions_Success() {
         // Arrange
         Promotion mockPromotion = new Promotion(); // set fields if needed
         Page<Promotion> mockPage = new PageImpl<>(List.of(mockPromotion));
         Pageable pageable = PageRequest.of(0, 10);

         when(promotionRepository.findAll(any(Pageable.class))).thenReturn(mockPage);

         // Act
         ResponseEntity<ResponseObject> response = promotionService.getAllPromotions(0, 10);

         // Assert
         assertEquals(HttpStatus.OK, response.getStatusCode());
         assertNotNull(response.getBody().getData());
     }

     @Test
     void testCreatePromotion_Success() {
         PromotionRequest request = PromotionRequest.builder()
                 .title("Summer Sale")
                 .startDate(LocalDateTime.now().plusHours(1))
                 .endDate(LocalDateTime.now().plusDays(10))
                 .discountValue(BigDecimal.valueOf(15))
                 .description("Summer discount")
                 .imageUrl("summer.jpg")
                 .minimumOrderValue(BigDecimal.ZERO)
                 .build();

         when(promotionRepository.save(any(Promotion.class))).thenAnswer(inv -> inv.getArgument(0));

         ResponseEntity<ResponseObject> response = promotionService.createPromotion(request);

         assertEquals(200, response.getBody().getStatusCode());
         assertEquals("Promotion created successfully.", response.getBody().getMessage());
         verify(promotionRepository, times(1)).save(any(Promotion.class));
     }

     @Test
     void testUpdatePromotion_Success() {
         Long promotionId = 1L;
         PromotionRequest request = PromotionRequest.builder()
                 .title("Updated Promo")
                 .startDate(LocalDateTime.now().plusHours(1))
                 .endDate(LocalDateTime.now().plusDays(5))
                 .discountValue(BigDecimal.valueOf(10))
                 .description("Updated description")
                 .imageUrl("updated.jpg")
                 .minimumOrderValue(BigDecimal.ZERO)
                 .build();

         Promotion existing = new Promotion();
         when(promotionRepository.findById(promotionId)).thenReturn(Optional.of(existing));
         when(promotionRepository.save(any(Promotion.class))).thenAnswer(inv -> inv.getArgument(0));

         ResponseEntity<ResponseObject> response = promotionService.updatePromotion(promotionId, request);

         assertEquals(200, response.getBody().getStatusCode());
         assertEquals("Promotion updated successfully", response.getBody().getMessage());
     }

     @Test
     void testUpdatePromotion_NotFound() {
         Long promotionId = 100L;
         when(promotionRepository.findById(promotionId)).thenReturn(Optional.empty());

         assertThrows(ResourceNotFoundException.class, () ->
                 promotionService.updatePromotion(promotionId, PromotionRequest.builder().build()));
     }

     @Test
     void testDeletePromotion_Success() {
         Long promotionId = 1L;
         Promotion promotion = new Promotion();
         promotion.setStatus(false);
         when(promotionRepository.findById(promotionId)).thenReturn(Optional.of(promotion));

         ResponseEntity<ResponseObject> response = promotionService.deletePromotion(promotionId);

         assertEquals(200, response.getBody().getStatusCode());
         assertEquals("Promotion deleted successfully", response.getBody().getMessage());
         verify(promotionRepository, times(1)).delete(promotion);
     }

     @Test
     void testDeletePromotion_NotFound() {
         Long promotionId = 1L;
         when(promotionRepository.findById(promotionId)).thenReturn(Optional.empty());

         assertThrows(ResourceNotFoundException.class, () -> promotionService.deletePromotion(promotionId));
     }

     @Test
     void testCreatePromotion_Fails_WhenStartDateAfterEndDate() {
         PromotionRequest request = PromotionRequest.builder()
                 .title("Invalid Date Order")
                 .startDate(LocalDateTime.now().plusDays(10))
                 .endDate(LocalDateTime.now().plusDays(1))
                 .discountValue(BigDecimal.valueOf(15))
                 .description("Invalid")
                 .imageUrl("img.jpg")
                 .minimumOrderValue(BigDecimal.ZERO)
                 .build();

         assertThrows(Exception.class, () -> promotionService.createPromotion(request));
         verify(promotionRepository, never()).save(any());
     }

     @Test
     void testDeletePromotion_Fails_WhenActive() {
         Promotion promotion = new Promotion();
         promotion.setStatus(true); // active

         when(promotionRepository.findById(anyLong())).thenReturn(Optional.of(promotion));

         Exception ex = assertThrows(RuntimeException.class, () -> promotionService.deletePromotion(1L));
         assertTrue(ex.getMessage().contains("Cannot delete active promotion"));

         verify(promotionRepository, never()).delete(any());
     }

     @Test
     void testGetPromotionById_Success() {
         Promotion promotion = new Promotion();
         promotion.setPromotionId(1L);
         promotion.setTitle("Promo 1");
         promotion.setStartDate(LocalDateTime.now());
         promotion.setEndDate(LocalDateTime.now().plusDays(5));
         promotion.setDiscountValue(BigDecimal.valueOf(10));
         promotion.setDescription("desc");
         promotion.setImageUrl("url");
         promotion.setStatus(true);

         when(promotionRepository.findById(1L)).thenReturn(Optional.of(promotion));

         ResponseEntity<ResponseObject> response = promotionService.getPromotionById(1L);
         assertEquals(200, response.getBody().getStatusCode());
         assertEquals("Promotion retrieved successfully", response.getBody().getMessage());
     }

     @Test
     void testGetPromotionById_NotFound() {
         when(promotionRepository.findById(anyLong())).thenReturn(Optional.empty());
         assertThrows(Exception.class, () -> promotionService.getPromotionById(999L));
     }

     @Test
     void testTogglePromotionStatus_Success() {
         Promotion promotion = new Promotion();
         promotion.setStatus(true);

         when(promotionRepository.findById(1L)).thenReturn(Optional.of(promotion));
         when(promotionRepository.save(any())).thenReturn(promotion);

         ResponseEntity<ResponseObject> response = promotionService.togglePromotionStatus(1L);
         assertEquals(200, response.getBody().getStatusCode());
         assertTrue(response.getBody().getMessage().contains("updated"));
     }

     @Test
     void testTogglePromotionStatus_NotFound() {
         when(promotionRepository.findById(1L)).thenReturn(Optional.empty());
         assertThrows(Exception.class, () -> promotionService.togglePromotionStatus(1L));
     }

     @Test
     void testGetAvailablePromotionById_Success() {
         LocalDateTime now = LocalDateTime.now();
         Promotion promo = Promotion.builder()
                 .promotionId(1L)
                 .title("Promo")
                 .startDate(now.minusDays(2))
                 .endDate(now.plusDays(10))
                 .status(true)
                 .description("desc")
                 .imageUrl("img.jpg")
                 .discountValue(BigDecimal.TEN)
                 .build();

         when(promotionRepository.findById(1L)).thenReturn(Optional.of(promo));

         ResponseEntity<ResponseObject> response = promotionService.getAvailablePromotionById(1L);
         assertEquals(200, response.getStatusCode().value());
         assertEquals("Promotion retrieved successfully", response.getBody().getMessage());
     }

     @Test
     void testGetAvailablePromotionById_NotFound() {
         when(promotionRepository.findById(1L)).thenReturn(Optional.empty());

         assertThrows(BadRequestException.class, () -> promotionService.getAvailablePromotionById(1L));
     }

     @Test
     void testGetAvailablePromotionById_Inactive() {
         Promotion promo = Promotion.builder().status(false).build();
         when(promotionRepository.findById(1L)).thenReturn(Optional.of(promo));

         ResponseEntity<ResponseObject> response = promotionService.getAvailablePromotionById(1L);
         assertEquals(400, response.getStatusCode().value());
         assertEquals("Promotion not available", response.getBody().getMessage());
     }

     @Test
     void testGetUpcomingOrAvailablePromotions_Success() {
         LocalDateTime now = LocalDateTime.now();
         Promotion promo = Promotion.builder()
                 .startDate(now.plusDays(5))
                 .endDate(now.plusDays(20))
                 .status(true)
                 .title("Upcoming Promo")
                 .discountValue(BigDecimal.valueOf(10))
                 .imageUrl("url")
                 .build();

         when(promotionRepository.findByStartDateLessThanEqualAndEndDateGreaterThan(any(), any()))
                 .thenReturn(List.of(promo));

         ResponseEntity<ResponseObject> response = promotionService.getUpcomingOrAvailablePromotions();
         assertEquals(200, response.getStatusCode().value());
         assertEquals("Available promotions retrieved successfully", response.getBody().getMessage());
     }

     @Test
     void testGetUnavailablePromotions_Success() {
         LocalDateTime now = LocalDateTime.now();

         Promotion inactive = Promotion.builder()
                 .status(false)
                 .startDate(now.minusDays(5))
                 .endDate(now.plusDays(5))
                 .build();

         Promotion expired = Promotion.builder()
                 .status(true)
                 .startDate(now.minusDays(10))
                 .endDate(now.minusDays(1))
                 .build();

         Promotion notYetStarted = Promotion.builder()
                 .status(true)
                 .startDate(now.plusDays(5))
                 .endDate(now.plusDays(10))
                 .build();

         when(promotionRepository.findAll()).thenReturn(List.of(inactive, expired, notYetStarted));

         ResponseEntity<ResponseObject> response = promotionService.getUnavailablePromotions();

         assertEquals(200, response.getStatusCode().value());
         assertEquals("Unavailable promotions retrieved successfully", response.getBody().getMessage());

         // Correctly cast and extract data map
         @SuppressWarnings("unchecked")
         Map<String, Object> dataMap = (Map<String, Object>) response.getBody().getData();

         assertNotNull(dataMap);
         assertTrue(dataMap.containsKey("Promotions"));
         assertTrue(dataMap.containsKey("PromotionCount"));

         @SuppressWarnings("unchecked")
         List<PromotionResponse> promotions = (List<PromotionResponse>) dataMap.get("Promotions");

         assertEquals(3, promotions.size());
         assertEquals(3, dataMap.get("PromotionCount"));
     }

     @Test
     void testSearchPromotions_Success() {
         Promotion promo = Promotion.builder()
                 .promotionId(1L)
                 .title("Discount Promo")
                 .startDate(LocalDateTime.now())
                 .endDate(LocalDateTime.now().plusDays(5))
                 .discountValue(BigDecimal.valueOf(10))
                 .imageUrl("img.jpg")
                 .description("desc")
                 .status(true)
                 .build();

         Page<Promotion> mockPage = new PageImpl<>(List.of(promo));
         when(promotionRepository.findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(eq("discount"),
                 eq("discount"), any()))
                 .thenReturn(mockPage);

         ResponseEntity<ResponseObject> response = promotionService.searchPromotions("discount", 0, 10);
         assertEquals(200, response.getStatusCode().value());
         assertEquals("Search results:", response.getBody().getMessage());
     }

     @Test
     void testGetPromotionPageCount_Success() {
         when(promotionRepository.count()).thenReturn(25L); // e.g. 25 total

         ResponseObject response = promotionService.getPromotionPageCount(10); // 10 per page
         assertEquals(200, response.getStatusCode());
         assertEquals(3, response.getData()); // 25 / 10 = 2.5 -> 3 pages
     }

     @Test
     void testGetPromotionPageCount_InvalidSize() {
         assertThrows(RuntimeException.class, () -> promotionService.getPromotionPageCount(0));
     }

     @Test
     void testGetAvailablePromotions_Success() {
         // Arrange
         LocalDateTime now = LocalDateTime.now();
         Promotion availablePromo = Promotion.builder()
                 .promotionId(1L)
                 .title("Now Showing")
                 .startDate(now.minusDays(1))
                 .endDate(now.plusDays(1))
                 .status(true)
                 .discountValue(BigDecimal.valueOf(20))
                 .imageUrl("image.jpg")
                 .build();

         when(promotionRepository.findByStartDateLessThanEqualAndEndDateGreaterThan(any(), any()))
                 .thenReturn(List.of(availablePromo));

         // Act
         ResponseEntity<ResponseObject> response = promotionService.getAvailablePromotions();

         // Assert
         assertEquals(HttpStatus.OK, response.getStatusCode());
         assertEquals(200, response.getBody().getStatusCode());
         assertEquals("Available promotions retrieved successfully", response.getBody().getMessage());

         // Extract the Map from the response
         @SuppressWarnings("unchecked")
         Map<String, Object> dataMap = (Map<String, Object>) response.getBody().getData();

         // Assert Promotions list
         assertNotNull(dataMap);
         assertTrue(dataMap.containsKey("Promotions"));
         assertTrue(dataMap.containsKey("PromotionCount"));

         @SuppressWarnings("unchecked")
         List<PromotionResponse> promotions = (List<PromotionResponse>) dataMap.get("Promotions");

         assertEquals(1, promotions.size());
         assertEquals("Now Showing", promotions.get(0).getTitle());
         assertEquals(1, dataMap.get("PromotionCount"));
     }

     @Test
     void testCreatePromotion_SaveFails_ThrowsBadRequestException() {
         PromotionRequest request = PromotionRequest.builder()
                 .title("Failing Promo")
                 .startDate(LocalDateTime.now().plusHours(1))
                 .endDate(LocalDateTime.now().plusDays(1))
                 .discountValue(BigDecimal.valueOf(10))
                 .description("Should fail")
                 .imageUrl("image.jpg")
                 .minimumOrderValue(BigDecimal.ZERO)
                 .build();

         when(promotionRepository.save(any(Promotion.class))).thenThrow(new RuntimeException("DB failure"));

         BadRequestException exception = assertThrows(BadRequestException.class, () -> {
             promotionService.createPromotion(request);
         });

         assertEquals("Unsuccessfully add.", exception.getMessage());
     }

     @Test
     void testUpdatePromotion_SaveFails_ThrowsBadRequestException() {
         Long promotionId = 1L;

         Promotion existing = new Promotion();
         when(promotionRepository.findById(promotionId)).thenReturn(Optional.of(existing));

         PromotionRequest request = PromotionRequest.builder()
                 .title("Failing Update")
                 .startDate(LocalDateTime.now().plusHours(1))
                 .endDate(LocalDateTime.now().plusDays(5))
                 .discountValue(BigDecimal.valueOf(10))
                 .description("Update that should fail")
                 .imageUrl("fail.jpg")
                 .minimumOrderValue(BigDecimal.ZERO)
                 .build();

         when(promotionRepository.save(any(Promotion.class)))
                 .thenThrow(new RuntimeException("DB error"));

         BadRequestException exception = assertThrows(BadRequestException.class, () -> {
             promotionService.updatePromotion(promotionId, request);
         });

         assertEquals("Unsuccessfully updated.", exception.getMessage());
     }

     @Test
     void testGetAvailablePromotionById_StartWindowTooEarly_ThrowsException() {
         Long id = 1L;

         Promotion promotion = new Promotion();
         promotion.setPromotionId(id);
         promotion.setTitle("Too Early");
         promotion.setStartDate(LocalDateTime.now().plusDays(10)); // start in future
         promotion.setEndDate(LocalDateTime.now().plusDays(20));
         promotion.setStatus(true);

         when(promotionRepository.findById(id)).thenReturn(Optional.of(promotion));

         BadRequestException ex = assertThrows(BadRequestException.class, () -> {
             promotionService.getAvailablePromotionById(id);
         });

         assertEquals("Promotion not available", ex.getMessage());
     }





     @Test
     void testGetAllPromotions_InvalidPageOrSize() {
         assertThrows(IllegalArgumentException.class, () -> promotionService.getAllPromotions(-1, 10));
         assertThrows(IllegalArgumentException.class, () -> promotionService.getAllPromotions(0, 0));
     }

     @Test
     void testSearchPromotions_WithEmptySearchTerm_ReturnsEmptyResult() {
         Page<Promotion> emptyPage = new PageImpl<>(Collections.emptyList());
         when(promotionRepository.findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(eq(""), eq(""), any()))
                 .thenReturn(emptyPage);

         ResponseEntity<ResponseObject> response = promotionService.searchPromotions("", 0, 10);

         assertEquals(HttpStatus.OK, response.getStatusCode());
         assertEquals(0, ((List<?>) ((Map<?, ?>) response.getBody().getData()).get("Promotions")).size());
     }

     @Test
     void testTogglePromotionStatus_TogglesStatusCorrectly() {
         Promotion promotion = new Promotion();
         promotion.setStatus(true);

         when(promotionRepository.findById(1L)).thenReturn(Optional.of(promotion));
         when(promotionRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

         ResponseEntity<ResponseObject> response = promotionService.togglePromotionStatus(1L);

         assertEquals(HttpStatus.OK, response.getStatusCode());
         assertFalse(promotion.isStatus());
     }

     @Test
     void testDeletePromotion_AlreadyInactive() {
         Long id = 1L;
         Promotion promotion = new Promotion();
         promotion.setStatus(false);

         when(promotionRepository.findById(id)).thenReturn(Optional.of(promotion));

         ResponseEntity<ResponseObject> response = promotionService.deletePromotion(id);

         assertEquals(HttpStatus.OK, response.getStatusCode());
         verify(promotionRepository, times(1)).delete(promotion);
     }

     @Test
     void testGetPromotionPageCount_RepositoryThrowsException() {
         when(promotionRepository.count()).thenThrow(new RuntimeException("DB error"));

         RuntimeException ex = assertThrows(RuntimeException.class, () -> promotionService.getPromotionPageCount(10));
         assertEquals("DB error", ex.getMessage());
     }

     @Test
     void testGetUpcomingOrAvailablePromotions_EmptyList() {
         when(promotionRepository.findByStartDateLessThanEqualAndEndDateGreaterThan(any(), any()))
                 .thenReturn(Collections.emptyList());

         ResponseEntity<ResponseObject> response = promotionService.getUpcomingOrAvailablePromotions();

         assertEquals(HttpStatus.OK, response.getStatusCode());
         assertEquals(0, ((List<?>) ((Map<?, ?>) response.getBody().getData()).get("Promotions")).size());
     }

     @Test
     void testCreatePromotion_WithRequiredLoyaltyTier_Success() {
         PromotionRequest request = PromotionRequest.builder()
                 .title("Loyalty Promo")
                 .startDate(LocalDateTime.now().plusHours(1))
                 .endDate(LocalDateTime.now().plusDays(5))
                 .discountValue(BigDecimal.valueOf(20))
                 .description("Loyalty discount")
                 .imageUrl("loyalty.jpg")
                 .minimumOrderValue(BigDecimal.ZERO)
                 .requiredLoyaltyTierId(1L)
                 .build();

         LoyaltyTier tier = new LoyaltyTier();
         tier.setId(1L);

         when(loyaltyTierRepository.findById(1L)).thenReturn(Optional.of(tier));
         when(promotionRepository.save(any(Promotion.class))).thenAnswer(invocation -> invocation.getArgument(0));

         ResponseEntity<ResponseObject> response = promotionService.createPromotion(request);

         assertEquals(200, response.getBody().getStatusCode());
         assertEquals("Promotion created successfully.", response.getBody().getMessage());
         verify(loyaltyTierRepository, times(1)).findById(1L);
         verify(promotionRepository, times(1)).save(any(Promotion.class));
     }

     @Test
     void testCreatePromotion_WithRequiredLoyaltyTier_NotFound() {
         PromotionRequest request = PromotionRequest.builder()
                 .title("Loyalty Promo Fail")
                 .startDate(LocalDateTime.now().plusHours(1))
                 .endDate(LocalDateTime.now().plusDays(5))
                 .discountValue(BigDecimal.valueOf(20))
                 .description("Loyalty discount")
                 .imageUrl("loyalty.jpg")
                 .minimumOrderValue(BigDecimal.ZERO)
                 .requiredLoyaltyTierId(99L)
                 .build();

         when(loyaltyTierRepository.findById(99L)).thenReturn(Optional.empty());

         BadRequestException exception = assertThrows(BadRequestException.class, () -> {
             promotionService.createPromotion(request);
         });

         assertEquals("Unsuccessfully add.", exception.getMessage());

         Throwable cause = exception.getCause();
         assertNotNull(cause);
         assertTrue(cause instanceof ResourceNotFoundException);
         assertEquals("Loyalty tier not found", cause.getMessage()); // or actual message constant

         verify(loyaltyTierRepository, times(1)).findById(99L);
         verify(promotionRepository, never()).save(any());
     }
     @Test
     void testUpdatePromotion_WithRequiredLoyaltyTier_NotFound() {
         Long promoId = 1L;

         PromotionRequest request = PromotionRequest.builder()
                 .title("Loyalty Promo Fail Update")
                 .startDate(LocalDateTime.now().plusHours(1))
                 .endDate(LocalDateTime.now().plusDays(5))
                 .discountValue(BigDecimal.valueOf(20))
                 .description("Loyalty discount update")
                 .imageUrl("loyalty_update.jpg")
                 .minimumOrderValue(BigDecimal.ZERO)
                 .requiredLoyaltyTierId(99L)
                 .build();

         // Mock existing promotion found by ID
         Promotion existingPromo = Promotion.builder()
                 .promotionId(promoId)
                 .title("Old Promo")
                 .startDate(LocalDateTime.now())
                 .endDate(LocalDateTime.now().plusDays(2))
                 .discountValue(BigDecimal.valueOf(10))
                 .description("Old desc")
                 .imageUrl("old.jpg")
                 .status(true)
                 .build();

         when(promotionRepository.findById(promoId)).thenReturn(Optional.of(existingPromo));
         when(loyaltyTierRepository.findById(99L)).thenReturn(Optional.empty()); // Loyalty tier not found

         BadRequestException exception = assertThrows(BadRequestException.class, () -> {
             promotionService.updatePromotion(promoId, request);
         });

         assertEquals("Unsuccessfully updated.", exception.getMessage());

         Throwable cause = exception.getCause();
         assertNotNull(cause);
         assertTrue(cause instanceof ResourceNotFoundException);
         assertEquals("Loyalty tier not found", cause.getMessage());

         verify(promotionRepository, times(1)).findById(promoId);
         verify(loyaltyTierRepository, times(1)).findById(99L);
         verify(promotionRepository, never()).save(any());
     }
     @Test
     void testAssignLoyaltyTier_Success_AssignTier() {
         Long promotionId = 1L;
         Long loyaltyTierId = 2L;

         Promotion promo = Promotion.builder()
                 .promotionId(promotionId)
                 .title("Promo")
                 .build();

         LoyaltyTier tier = LoyaltyTier.builder()
                 .id(loyaltyTierId)
                 .tierName("Gold")
                 .build();

         when(promotionRepository.findById(promotionId)).thenReturn(Optional.of(promo));
         when(loyaltyTierRepository.findById(loyaltyTierId)).thenReturn(Optional.of(tier));
         when(promotionRepository.save(any(Promotion.class))).thenAnswer(invocation -> invocation.getArgument(0));

         ResponseEntity<ResponseObject> response = promotionService.assignLoyaltyTier(promotionId, loyaltyTierId);

         assertEquals(HttpStatus.OK, response.getStatusCode());
         assertNotNull(response.getBody());
         assertEquals("Loyalty tier Gold assigned to promotion successfully", response.getBody().getMessage());

         verify(promotionRepository, times(1)).findById(promotionId);
         verify(loyaltyTierRepository, times(1)).findById(loyaltyTierId);
         verify(promotionRepository, times(1)).save(promo);
         assertEquals(tier, promo.getRequiredLoyaltyTier());
     }

     @Test
     void testAssignLoyaltyTier_Success_RemoveTier() {
         Long promotionId = 1L;
         Long loyaltyTierId = null;

         Promotion promo = Promotion.builder()
                 .promotionId(promotionId)
                 .title("Promo")
                 .requiredLoyaltyTier(LoyaltyTier.builder().id(2L).tierName("Silver").build())
                 .build();

         when(promotionRepository.findById(promotionId)).thenReturn(Optional.of(promo));
         when(promotionRepository.save(any(Promotion.class))).thenAnswer(invocation -> invocation.getArgument(0));

         ResponseEntity<ResponseObject> response = promotionService.assignLoyaltyTier(promotionId, loyaltyTierId);

         assertEquals(HttpStatus.OK, response.getStatusCode());
         assertNotNull(response.getBody());
         assertEquals("Loyalty tier removed from promotion", response.getBody().getMessage());

         verify(promotionRepository, times(1)).findById(promotionId);
         verify(loyaltyTierRepository, never()).findById(any());
         verify(promotionRepository, times(1)).save(promo);
         assertNull(promo.getRequiredLoyaltyTier());
     }

     @Test
     void testAssignLoyaltyTier_PromotionNotFound() {
         Long promotionId = 1L;
         Long loyaltyTierId = 2L;

         when(promotionRepository.findById(promotionId)).thenReturn(Optional.empty());

         ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
             promotionService.assignLoyaltyTier(promotionId, loyaltyTierId);
         });

         assertEquals("Promotion not found", exception.getMessage());

         verify(promotionRepository, times(1)).findById(promotionId);
         verify(loyaltyTierRepository, never()).findById(any());
         verify(promotionRepository, never()).save(any());
     }

     @Test
     void testAssignLoyaltyTier_LoyaltyTierNotFound() {
         Long promotionId = 1L;
         Long loyaltyTierId = 99L;

         Promotion promo = Promotion.builder()
                 .promotionId(promotionId)
                 .title("Promo")
                 .build();

         when(promotionRepository.findById(promotionId)).thenReturn(Optional.of(promo));
         when(loyaltyTierRepository.findById(loyaltyTierId)).thenReturn(Optional.empty());

         ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
             promotionService.assignLoyaltyTier(promotionId, loyaltyTierId);
         });

         assertEquals("Loyalty tier not found", exception.getMessage());

         verify(promotionRepository, times(1)).findById(promotionId);
         verify(loyaltyTierRepository, times(1)).findById(loyaltyTierId);
         verify(promotionRepository, never()).save(any());
     }

 }

