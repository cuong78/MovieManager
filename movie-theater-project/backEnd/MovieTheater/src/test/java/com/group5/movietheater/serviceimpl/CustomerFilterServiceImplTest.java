package com.group5.movietheater.serviceimpl;

import static com.group5.movietheater.enums.UserStatus.ACTIVE;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;

import com.group5.movietheater.dto.request.CustomerFilterRequest;
import com.group5.movietheater.dto.response.CustomerDetailedResponse;
import com.group5.movietheater.entity.*;
import com.group5.movietheater.repository.*;

public class CustomerFilterServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private CustomerLoyaltyRepository customerLoyaltyRepository;

    @Mock
    private BookingRepository bookingRepository;

    @InjectMocks
    private CustomerFilterServiceImpl service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    private User createUser(Long id, String username, String fullName, String email, String phone, Set<Role> roles) {
        User user = new User();
        user.setUserId(id);
        user.setUsername(username);
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPhone(phone);
        user.setRoles(roles);
        user.setStatus(ACTIVE);
        return user;
    }

    private Role createRole(String roleName) {
        Role role = new Role();
        role.setName(roleName);
        return role;
    }

    private Booking createBooking(User user, LocalDateTime bookingDate, BigDecimal price) {
        Booking b = new Booking();
        b.setUser(user);
        b.setBookingDate(bookingDate);
        b.setTotalPrice(price);
        return b;
    }

    private CustomerLoyalty createLoyalty(User user, String tierName) {
        LoyaltyTier tier = new LoyaltyTier();
        tier.setTierName(tierName);
        CustomerLoyalty loyalty = new CustomerLoyalty();
        loyalty.setUser(user);
        loyalty.setCurrentTier(tier);
        return loyalty;
    }

    @Test
    void testFilterCustomers_basicFiltering() {
        // Prepare users - one customer with MEMBER_ROLE, one non-customer
        Role memberRole = createRole("MEMBER");
        Role adminRole = createRole("ADMIN");

        User user1 = createUser(1L, "user1", "John Doe", "john@example.com", "1234567890", Set.of(memberRole));
        User user2 = createUser(2L, "user2", "Jane Smith", "jane@example.com", "0987654321", Set.of(adminRole));

        when(userRepository.findAll()).thenReturn(List.of(user1, user2));

        CustomerLoyalty loyalty1 = createLoyalty(user1, "Gold");
        when(customerLoyaltyRepository.findByUser(user1)).thenReturn(Optional.of(loyalty1));
        when(customerLoyaltyRepository.findByUser(user2)).thenReturn(Optional.empty());

        Booking booking1 = createBooking(user1, LocalDateTime.now().minusDays(5), new BigDecimal("50.00"));
        Booking booking2 = createBooking(user1, LocalDateTime.now().minusDays(1), new BigDecimal("75.00"));

        when(bookingRepository.findAllByUser(user1)).thenReturn(List.of(booking1, booking2));
        when(bookingRepository.findAllByUser(user2)).thenReturn(Collections.emptyList());

        CustomerFilterRequest request = new CustomerFilterRequest();
        request.setKeyword("john");
        request.setSortBy("bookingCount");
        request.setSortDirection("asc");
        request.setPage(0);
        request.setSize(10);

        var page = service.filterCustomers(request);

        // Only user1 matches (customer and keyword)
        assertEquals(1, page.getTotalElements());

        CustomerDetailedResponse result = page.getContent().get(0);
        assertEquals(user1.getUserId(), result.getUserId());
        assertEquals("Gold", result.getLoyaltyTier());
        assertEquals(2, result.getBookingCount());
        assertEquals(new BigDecimal("125.00"), result.getTotalSpending());
        assertEquals(user1.getFullName(), result.getFullName());

        // User2 should be filtered out as not a customer (no MEMBER_ROLE)
    }

    @Test
    void testFilterCustomers_loyaltyTierFiltering() {
        Role memberRole = createRole("MEMBER");

        User user1 = createUser(1L, "user1", "Alice", "alice@example.com", "1234567890", Set.of(memberRole));
        User user2 = createUser(2L, "user2", "Bob", "bob@example.com", "0987654321", Set.of(memberRole));

        when(userRepository.findAll()).thenReturn(List.of(user1, user2));

        when(customerLoyaltyRepository.findByUser(user1)).thenReturn(Optional.of(createLoyalty(user1, "Silver")));
        when(customerLoyaltyRepository.findByUser(user2)).thenReturn(Optional.of(createLoyalty(user2, "Gold")));

        when(bookingRepository.findAllByUser(any())).thenReturn(Collections.emptyList());

        CustomerFilterRequest request = new CustomerFilterRequest();
        request.setLoyaltyTier("Gold");

        var page = service.filterCustomers(request);

        assertEquals(1, page.getTotalElements());
        assertEquals("Bob", page.getContent().get(0).getFullName());
    }

    @Test
    void testExportCustomersToCSV_containsExpectedHeadersAndData() throws IOException {
        // Setup a user and customer details
        Role memberRole = createRole("MEMBER");
        User user = createUser(1L, "user1", "John Doe", "john@example.com", "1234567890", Set.of(memberRole));
        when(userRepository.findAll()).thenReturn(List.of(user));

        CustomerLoyalty loyalty = createLoyalty(user, "Gold");
        when(customerLoyaltyRepository.findByUser(user)).thenReturn(Optional.of(loyalty));

        Booking booking = createBooking(user, LocalDateTime.of(2023, 7, 23, 12, 0), new BigDecimal("100"));
        when(bookingRepository.findAllByUser(user)).thenReturn(List.of(booking));

        CustomerFilterRequest request = new CustomerFilterRequest();

        ResponseEntity<Resource> response = service.exportCustomersToCSV(request);

        assertEquals("attachment; filename=customers.csv", response.getHeaders().getFirst("Content-Disposition"));
        assertEquals("text/csv", response.getHeaders().getContentType().toString());

        Resource body = response.getBody();
        assertNotNull(body);

        // Read CSV content and assert it contains user info and headers
        Scanner scanner = new Scanner(body.getInputStream());
        String headerLine = scanner.nextLine();
        assertTrue(headerLine.contains("User ID"));
        String dataLine = scanner.nextLine();
        assertTrue(dataLine.contains("John Doe"));
        scanner.close();
    }
}
