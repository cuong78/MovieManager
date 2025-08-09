package com.group5.movietheater.serviceimpl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import com.group5.movietheater.entity.LoyaltyTier;
import com.group5.movietheater.entity.PasswordResetToken;
import com.group5.movietheater.entity.RefreshToken;
import com.group5.movietheater.entity.Role;
import com.group5.movietheater.entity.User;
import com.group5.movietheater.entity.VerificationToken;
import com.group5.movietheater.entity.CustomerLoyalty;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken.Payload;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.group5.movietheater.constant.PredefinedRole;
import com.group5.movietheater.dto.request.FacebookLoginRequest;
import com.group5.movietheater.dto.request.GoogleLoginRequest;
import com.group5.movietheater.dto.request.LoginRequest;
import com.group5.movietheater.dto.request.UserRegistrationRequest;
import com.group5.movietheater.dto.response.UserResponse;
import com.group5.movietheater.repository.UserRepository;
import com.group5.movietheater.repository.VerificationTokenRepository;
import com.group5.movietheater.repository.UserActivityLogRepository;
import com.group5.movietheater.repository.PasswordResetTokenRepository;
import com.group5.movietheater.repository.RoleRepository;
import com.group5.movietheater.enums.Gender;
import com.group5.movietheater.enums.UserStatus;
import com.group5.movietheater.exception.exceptions.BadRequestException;
import com.group5.movietheater.exception.exceptions.ConflictException;
import com.group5.movietheater.exception.exceptions.NotFoundException;
import com.group5.movietheater.mapper.UserMapper;
import com.group5.movietheater.repository.CustomerLoyaltyRepository;
import com.group5.movietheater.repository.LoyaltyTierRepository;
import com.group5.movietheater.service.AuthenticationService;
import com.group5.movietheater.service.EmailService;
import com.group5.movietheater.service.RefreshTokenService;
import com.group5.movietheater.service.TokenService;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class AuthenticationServiceImpl implements AuthenticationService {

    // Constants to avoid duplicate literals
    private static final String NAME_FIELD = "name";
    private static final String MALE_GENDER = "male";
    private static final String FEMALE_GENDER = "female";
    private static final String MEMBER_ROLE_NOT_FOUND = "MEMBER role not found";
    private static final String GOOGLE_AUTH_FAILED = "Google authentication failed: ";
    private static final String FACEBOOK_AUTH_FAILED = "Facebook authentication failed: ";

    @Value("${spring.security.oauth2.client.registration.google.client-id}")
    private String googleClientID;

    @Value("${spring.security.oauth2.client.registration.facebook.client-id}")
    private String facebookClientId;

    @Value("${spring.security.oauth2.client.registration.facebook.client-secret}")
    private String facebookClientSecret;

    @Value("${frontend.url.email.verification}")
    private String emailVerificationUrl;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private RefreshTokenService refreshTokenService;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PasswordResetTokenRepository passwordResetTokenRepository;

    @Autowired
    private UserActivityLogRepository userActivityLogRepository;

    @Autowired
    VerificationTokenRepository verificationTokenRepository;

    @Autowired
    EmailService emailService;

    @Autowired
    RoleRepository roleRepository;

    @Autowired
    LoyaltyTierRepository loyaltyTierRepository;

    @Autowired
    CustomerLoyaltyRepository customerLoyaltyRepository;

    @Override
    @Transactional
    public User register(UserRegistrationRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new ConflictException("Username already exists");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("Email already exists");
        }

        if (userRepository.existsByPhone(request.getPhone())) {
            throw new ConflictException("Phone number already exists");
        }

        if (userRepository.existsByIdentityCard(request.getIdentityCard())) {
            throw new ConflictException("Identity card already exists");
        }

        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .email(request.getEmail())
                .fullName(request.getFullName())
                .dateOfBirth(request.getDateOfBirth())
                .gender(request.getGender())
                .identityCard(request.getIdentityCard())
                .phone(request.getPhone())
                .address(request.getAddress())
                .status(UserStatus.ACTIVE)
                .isVerify(false)
                .build();

        // Fixed: Use interface type instead of implementation
        Set<Role> roles = new HashSet<>();
        roleRepository.findById(PredefinedRole.MEMBER_ROLE).ifPresent(roles::add);

        user.setRoles(roles);

        User savedUser = userRepository.save(user);

        // Tạo verification token
        String token = UUID.randomUUID().toString();
        createVerificationToken(savedUser, token);

        // Gửi email xác thực
        sendVerificationEmail(savedUser, token);

        // Create default loyalty data for the user
        savedUser = createDefaultLoyaltyData(savedUser);

        return savedUser;
    }

    private void createVerificationToken(User user, String token) {
        VerificationToken verificationToken = new VerificationToken(token, user);
        verificationTokenRepository.save(verificationToken);
    }

    private void sendVerificationEmail(User user, String token) {
        String subject = "Xác thực tài khoản";
        String verificationUrl = emailVerificationUrl + "?token=" + token;
        String text = "Chào " + user.getFullName() + ",\n\n"
                + "Vui lòng nhấp vào liên kết sau để xác thực tài khoản của bạn:\n"
                + verificationUrl + "\n\n"
                + "Liên kết có hiệu lực trong 24 giờ.";

        emailService.sendEmail(user.getEmail(), subject, text);
    }

    @Override
    public void verifyAccount(String token) {
        VerificationToken verificationToken = verificationTokenRepository.findByToken(token);
        if (verificationToken == null) {
            throw new BadRequestException("Token không hợp lệ");
        }

        if (verificationToken.isExpired()) {
            throw new BadRequestException("Token đã hết hạn");
        }

        User user = verificationToken.getUser();
        user.setVerify(true);
        userRepository.save(user);

        verificationTokenRepository.delete(verificationToken);
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository
                .findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Account not found"));
    }

    @Override
    public UserResponse login(LoginRequest loginRequest) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword()));
            User user = userRepository
                    .findByUsername(loginRequest.getUsername())
                    .orElseThrow(() -> new UsernameNotFoundException("User not found"));

            if (!user.isVerify()) {
                throw new DisabledException("Account not verified. Please check your email.");
            }

        } catch (BadCredentialsException e) {
            // Fixed: Preserve stack trace
            throw new BadRequestException("Username/ password is invalid. Please try again!", e);
        } catch (LockedException e) {
            // Fixed: Preserve stack trace
            throw new BadRequestException("Account has been locked!", e);
        } catch (Exception e) {
            // Fixed: Preserve stack trace
            throw new BadRequestException("Login failed: " + e.getMessage(), e);
        }

        User user = userRepository
                .findByUsername(loginRequest.getUsername())
                .orElseThrow(() -> new UsernameNotFoundException("User not found after authentication"));

        // Tạo authentication với authorities từ permissions
        Authentication authentication =
                new UsernamePasswordAuthenticationToken(user.getUsername(), null, user.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);

        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);
        String token = tokenService.generateToken(user);

        return UserMapper.toResponse(user, token, refreshToken.getToken());
    }

    private Date calculateExpiryDate() {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.SECOND, 3600);
        return new Date(cal.getTime().getTime());
    }

    @Override
    public User validatePasswordResetToken(String token) {
        PasswordResetToken passToken = passwordResetTokenRepository.findByToken(token);
        if (passToken.getExpiryDate().before(new Date())) {
            throw new IllegalArgumentException("Token expired");
        }
        return passToken.getUser();
    }

    @Override
    public void changePassword(User user, String newPassword) {
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    @Override
    public void deleteResetToken(String token) {
        PasswordResetToken resetToken = passwordResetTokenRepository.findByToken(token);
        passwordResetTokenRepository.delete(resetToken);
    }

    @Override
    public UserResponse authenticateWithGoogle(GoogleLoginRequest request) {
        try {
            if (request.getIdToken() == null || isBlankString(request.getIdToken())) {
                throw new IllegalArgumentException("Google ID token cannot be null or empty");
            }

            // Fixed: Guard log statement
            if (log.isDebugEnabled()) {
                log.debug(
                        "Attempting to verify Google token: {}",
                        request.getIdToken()
                                .substring(
                                        0, Math.min(10, request.getIdToken().length())) + "...");
            }

            if (request.getIdToken().startsWith("ya29.")) {
                if (log.isDebugEnabled()) {
                    log.debug("Detected Google access token, using Google API to get user info");
                }
                return authenticateWithGoogleAccessToken(request.getIdToken());
            }

            GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(
                    new NetHttpTransport(), new GsonFactory())
                    .setAudience(Collections.singletonList(googleClientID))
                    .build();

            GoogleIdToken idToken = verifier.verify(request.getIdToken());
            if (idToken == null) {
                throw new BadRequestException("Invalid Google ID token");
            }

            @SuppressWarnings("PMD.LooseCoupling")
            Payload payload = idToken.getPayload();
            String email = payload.getEmail();
            String name = (String) payload.get(NAME_FIELD);

            return getUserResponse(email, name);
        } catch (Exception e) {
            log.error("Error authenticating with Google", e);
            // Fixed: Preserve stack trace
            throw new BadRequestException(GOOGLE_AUTH_FAILED + e.getMessage(), e);
        }
    }

    @Override
    public UserResponse getUserResponse(String email, String name) {
        User user = userRepository.findByEmail(email).orElse(null);

        if (user == null) {
            // Lấy role MEMBER từ database
            Role memberRole = roleRepository
                    .findByName("MEMBER")
                    .orElseThrow(() -> new NotFoundException(MEMBER_ROLE_NOT_FOUND));

            user = User.builder()
                    .username(email.substring(0, email.indexOf('@')))
                    .fullName(name)
                    .email(email)
                    .password(passwordEncoder.encode(""))
                    .status(UserStatus.ACTIVE)
                    .createdAt(LocalDateTime.now())
                    .phone("")
                    .address("")
                    .identityCard("")
                    .dateOfBirth(LocalDateTime.now().toLocalDate())
                    .gender(Gender.OTHER)
                    .isVerify(true)
                    .roles(new HashSet<>())
                    .build();

            // Thêm role cho user
            user.getRoles().add(memberRole);

            user = userRepository.save(user);
        }

        // Create default loyalty data for the user
        user = createDefaultLoyaltyData(user);

        String token = tokenService.generateToken(user);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);

        return UserMapper.toResponse(user, token, refreshToken.getToken());
    }

    private UserResponse authenticateWithGoogleAccessToken(String accessToken) {
        try {
            RestTemplate restTemplate = new RestTemplate();
            @SuppressWarnings("PMD.LooseCoupling")
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(accessToken);
            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                    "https://www.googleapis.com/oauth2/v3/userinfo",
                    HttpMethod.GET,
                    entity,
                    new ParameterizedTypeReference<Map<String, Object>>() {});

            Map<String, Object> userInfo = response.getBody();
            if (userInfo == null) {
                throw new BadRequestException("Failed to get user info from Google API");
            }

            String email = (String) userInfo.get("email");
            String name = (String) userInfo.get(NAME_FIELD);

            if (email == null) {
                throw new BadRequestException("Email not provided by Google API");
            }

            return authenticateWithOAuth2(email, name);
        } catch (Exception e) {
            log.error("Error authenticating with Google access token", e);
            // Fixed: Preserve stack trace
            throw new BadRequestException(GOOGLE_AUTH_FAILED + e.getMessage(), e);
        }
    }

    @Override
    public UserResponse authenticateWithOAuth2(String email, String name) {
        try {
            return getUserResponse(email, name);
        } catch (Exception e) {
            log.error("Error authenticating with OAuth2", e);
            // Fixed: Preserve stack trace
            throw new BadRequestException("OAuth2 authentication failed: " + e.getMessage(), e);
        }
    }

    @Override
    public UserResponse authenticateWithFacebook(FacebookLoginRequest request) {
        try {
            if (request.getAccessToken() == null || isBlankString(request.getAccessToken())) {
                throw new IllegalArgumentException("Facebook access token cannot be null or empty");
            }

            // Fixed: Guard log statement
            if (log.isDebugEnabled()) {
                log.debug(
                        "Attempting to verify Facebook token: {}",
                        request.getAccessToken()
                                .substring(
                                        0,
                                        Math.min(
                                                10, request.getAccessToken().length())) + "...");
            }

            String fields = "id,name,email,first_name,last_name,picture,gender,birthday,location";
            String url = String.format(
                    "https://graph.facebook.com/me?fields=%s&access_token=%s", fields, request.getAccessToken());

            RestTemplate restTemplate = new RestTemplate();
            ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.GET, null, Map.class);
            Map<String, Object> userInfo = response.getBody();
            if (userInfo == null) throw new RuntimeException("Failed to get user info from Facebook API");

            if (log.isDebugEnabled()) {
                log.debug("Retrieved user info from Facebook API: {}", userInfo);
            }

            String email = (String) userInfo.get("email");
            String name = (String) userInfo.get(NAME_FIELD);
            String gender = (String) userInfo.get("gender");
            String birthday = (String) userInfo.get("birthday");

            Map<String, Object> picture = (Map<String, Object>) userInfo.get("picture");
            if (picture != null) {
                Map<String, Object> data = (Map<String, Object>) picture.get("data");
                if (data != null) data.get("url");
            }

            String locationName = null;
            Map<String, Object> location = (Map<String, Object>) userInfo.get("location");
            if (location != null) locationName = (String) location.get(NAME_FIELD);

            if (email == null) {
                String userId = (String) userInfo.get("id");
                email = userId + "@facebook.com";
            }

            return authenticateWithFacebookOAuth2(
                    email, name, gender, birthday, locationName);

        } catch (Exception e) {
            log.error("Error authenticating with Facebook", e);
            // Fixed: Preserve stack trace
            throw new RuntimeException(FACEBOOK_AUTH_FAILED + e.getMessage(), e);
        }
    }

    private UserResponse authenticateWithFacebookOAuth2(
            String email,
            String name,
            String gender,
            String birthday,
            String location) {
        try {
            User user = userRepository.findByEmail(email).orElse(null);

            if (user == null) {
                String baseUsername = email.substring(0, email.indexOf('@'));
                String username = baseUsername;
                int suffix = 1;
                while (userRepository.existsByUsername(username)) {
                    username = baseUsername + suffix++;
                }

                // Fixed: Use constants instead of literals
                Gender userGender = Gender.OTHER;
                if (MALE_GENDER.equalsIgnoreCase(gender)) userGender = Gender.MALE;
                else if (FEMALE_GENDER.equalsIgnoreCase(gender)) userGender = Gender.FEMALE;

                // Lấy role MEMBER từ database
                Role memberRole = roleRepository
                        .findByName(PredefinedRole.MEMBER_ROLE)
                        .orElseThrow(() -> new NotFoundException(MEMBER_ROLE_NOT_FOUND));

                user = User.builder()
                        .username(username)
                        .fullName(name)
                        .email(email)
                        .password(passwordEncoder.encode(""))
                        .status(UserStatus.ACTIVE)
                        .createdAt(LocalDateTime.now())
                        .phone("")
                        .address(location != null ? location : "")
                        .identityCard("")
                        .dateOfBirth(birthday != null ? LocalDate.parse(birthday) : LocalDate.now())
                        .gender(userGender)
                        .isVerify(true)
                        .roles(new HashSet<>())
                        .build();

                // Thêm role cho user
                user.getRoles().add(memberRole);

                user = userRepository.save(user);
            } else {
                boolean updated = false;

                if (name != null && !name.equals(user.getFullName())) {
                    user.setFullName(name);
                    updated = true;
                }

                // Fixed: Use constants instead of literals
                if (MALE_GENDER.equalsIgnoreCase(gender) && user.getGender() != Gender.MALE) {
                    user.setGender(Gender.MALE);
                    updated = true;
                } else if (FEMALE_GENDER.equalsIgnoreCase(gender) && user.getGender() != Gender.FEMALE) {
                    user.setGender(Gender.FEMALE);
                    updated = true;
                }

                // Kiểm tra và thêm role MEMBER nếu chưa có
                boolean hasMemberRole = user.getRoles().stream()
                        .anyMatch(role -> PredefinedRole.MEMBER_ROLE.equalsIgnoreCase(role.getName()));

                if (!hasMemberRole) {
                    Role memberRole = roleRepository
                            .findByName(PredefinedRole.MEMBER_ROLE)
                            .orElseThrow(() -> new NotFoundException(MEMBER_ROLE_NOT_FOUND));
                    user.getRoles().add(memberRole);
                    updated = true;
                }

                if (user.getStatus() != UserStatus.ACTIVE) {
                    user.setStatus(UserStatus.ACTIVE);
                    updated = true;
                }

                if (updated) {
                    user = userRepository.save(user);
                }
            }

            // Create default loyalty data for the user
            user = createDefaultLoyaltyData(user);

            String token = tokenService.generateToken(user);
            RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);

            return UserMapper.toResponse(user, token, refreshToken.getToken());

        } catch (Exception e) {
            log.error("Error authenticating with Facebook OAuth2", e);
            // Fixed: Preserve stack trace
            throw new RuntimeException("Facebook OAuth2 authentication failed: " + e.getMessage(), e);
        }
    }

    /**
     * Creates default loyalty data for a user if they don't already have it.
     * @param user The user to create loyalty data for
     * @return The updated user with loyalty data
     */
    private User createDefaultLoyaltyData(User user) {
        // Check if user already has loyalty data
        if (user.getCustomerLoyalty() != null) {
            return user;
        }

        try {
            // Find the lowest tier (tier with lowest threshold points)
            LoyaltyTier lowestTier = loyaltyTierRepository.findAll().stream()
                    .min(Comparator.comparingInt(LoyaltyTier::getThresholdPoints))
                    .orElse(null);

            // Create new CustomerLoyalty with 0 points
            CustomerLoyalty loyalty = CustomerLoyalty.builder()
                    .user(user)
                    .loyaltyPoints(0)
                    .currentPoints(0)
                    .currentTier(lowestTier)
                    .build();

            // Save the loyalty data
            loyalty = customerLoyaltyRepository.save(loyalty);

            // Set the loyalty data to the user
            user.setCustomerLoyalty(loyalty);
            return userRepository.save(user);
        } catch (Exception e) {
            // Fixed: Guard log statement
            if (log.isErrorEnabled()) {
                log.error("Error creating default loyalty data for user: {}", user.getUserId(), e);
            }
            // Return the user without loyalty data if there's an error
            return user;
        }
    }

    @Override
    public void createPasswordResetTokenForAccount(User user, String token) {
        // Xóa tất cả token cũ trước khi tạo mới (đảm bảo chỉ token mới nhất có hiệu lực)
        deleteAllResetTokensByUser(user);

        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setToken(token);
        resetToken.setUser(user);
        resetToken.setExpiryDate(calculateExpiryDate());
        passwordResetTokenRepository.save(resetToken);
    }

    @Override
    public void deleteAllResetTokensByUser(User user) {
        passwordResetTokenRepository.deleteByUser(user);
    }

    // Thêm phương thức mới để xử lý reset password qua token
    @Override
    public void resetPasswordWithToken(String token, String newPassword) {
        User user = validatePasswordResetToken(token);
        changePassword(user, newPassword);
        deleteResetToken(token);
    }

    @Override
    public void changeUserPassword(String oldPassword, String newPassword) {
        // Get current authenticated user
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        User user = userRepository
                .findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        // Verify old password matches
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BadRequestException("Old password is incorrect");
        }

        // Fixed: Use efficient blank string check
        if (isBlankString(newPassword)) {
            throw new BadRequestException("New password cannot be empty");
        }

        if (newPassword.equals(oldPassword)) {
            throw new BadRequestException("New password must be different from old password");
        }

        // Update password
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }


    private boolean isBlankString(String str) {
        return str == null || str.isBlank();
    }
}