package com.ies.auth_service.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.ies.auth_service.dto.CitizenUserRequest;
import com.ies.auth_service.dto.ForgotPasswordRequest;
import com.ies.auth_service.dto.LoginRequest;
import com.ies.auth_service.dto.LoginResponse;
import com.ies.auth_service.dto.RegisterRequest;
import com.ies.auth_service.dto.ResetPasswordRequest;
import com.ies.auth_service.dto.StatusUpdateRequest;
import com.ies.auth_service.dto.UserResponse;
import com.ies.auth_service.dto.feign.EmailRequest;
import com.ies.auth_service.entity.BlacklistedToken;
import com.ies.auth_service.entity.PasswordResetToken;
import com.ies.auth_service.entity.User;
import com.ies.auth_service.enums.AccountStatus;
import com.ies.auth_service.enums.Role;
import com.ies.auth_service.exception.BadRequestException;
import com.ies.auth_service.exception.DuplicateResourceException;
import com.ies.auth_service.exception.ForbiddenException;
import com.ies.auth_service.exception.ResourceNotFoundException;
import com.ies.auth_service.feign.NotificationFeignClient;
import com.ies.auth_service.repository.BlacklistedTokenRepository;
import com.ies.auth_service.repository.PasswordResetTokenRepository;
import com.ies.auth_service.repository.UserRepository;
import com.ies.auth_service.service.AuthService;
import com.ies.auth_service.service.JwtService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Production-ready enterprise implementation handling core business operations
 * mapped to the {@link AuthService} layout.
 * <p>
 * Handles secure employee onboarding, citizen registration pipelines, detailed
 * login validation layers, login threshold lockdown protocols (5 failed
 * attempts locks for 5 minutes, 10 failed attempts locks permanently), and
 * dynamic template interpolation for inter-service communication.
 * </p>
 *
 * @author IES
 * @version 1.0
 * @since 2026
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtService jwtService;
	private final PasswordResetTokenRepository tokenRepository;
	private final NotificationFeignClient notificationFeignClient;
	private final BlacklistedTokenRepository blacklistedTokenRepository;

	@Value("classpath:templates/account-setup.html")
	private org.springframework.core.io.Resource accountSetupTemplate;

	@Value("classpath:templates/password-reset.html")
	private org.springframework.core.io.Resource passwordResetTemplate;

	@Value("${frontend.base-url}")
	private String frontendBaseUrl;

	/**
	 * Reads a classpath storage asset resource structure context fully down into an
	 * un-padded String wrapper.
	 *
	 * @param resource the Spring Resource template reference targeting static local
	 *                 markup configurations
	 * @return the raw content payload translated cleanly as a UTF-8 String template
	 *         string
	 * @throws ResourceNotFoundException if physical file input-output reads miss or
	 *                                   collapse during stream setup
	 */
	private String readTemplate(org.springframework.core.io.Resource resource) {
		try (java.io.InputStream inputStream = resource.getInputStream()) {
			return new String(inputStream.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
		} catch (java.io.IOException e) {
			log.error("Failed to read email template configuration file from classpath.", e);
			throw new ResourceNotFoundException("Failed to read email template from system storage");
		}
	}

	/**
	 * Locates a user account record matching the explicit target lookup email
	 * string.
	 *
	 * @param email the unique electronic mail address to query against the
	 *              persistent registry
	 * @return a data transfer view model containing target user metadata profiles
	 */
	@Override
	public UserResponse findByEmail(String email) {
		log.debug("Searching profile record for email address: {}", email);
		User user = userRepository.findByEmail(email)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));

		return UserResponse.builder().id(user.getId()).name(user.getName()).email(user.getEmail())
				.phoneNumber(user.getPhoneNumber()).role(user.getRole()).status(user.getStatus()).build();
	}

	/**
	 * Retrieves all registered case worker profiles for administrative management
	 * views.
	 *
	 * @return a list of {@link UserResponse} view models representing all case
	 *         workers
	 */
	@Override
	public List<UserResponse> getAllCaseWorkers() {
		log.debug("Fetching all case worker profile records for administrative view.");
		List<User> caseWorkers = userRepository.findAllByRole(Role.CASE_WORKER);

		return caseWorkers.stream()
				.map(user -> UserResponse.builder().id(user.getId()).name(user.getName()).email(user.getEmail())
						.phoneNumber(user.getPhoneNumber()).role(user.getRole()).status(user.getStatus()).build())
				.toList();
	}

	/**
	 * Onboards an internal enterprise system employee or case worker instance.
	 * Generates a temporary access key credential and dispatches setup details
	 * out-of-band.
	 *
	 * @param request the registration details container capturing worker
	 *                information
	 * @return the saved user metadata representation mapping the new account entry
	 */
	@Override
	@Transactional
	public UserResponse register(RegisterRequest request) {
		log.info("Processing case worker registration request for email: {}", request.getEmail());

		if (userRepository.existsByEmail(request.getEmail())) {
			log.warn("Registration rejected: Account registration conflict for email {}", request.getEmail());
			throw new DuplicateResourceException("Email already exists");
		}

		String tempPassword = UUID.randomUUID().toString().substring(0, 12);

		User user = User.builder().name(request.getName()).email(request.getEmail())
				.password(passwordEncoder.encode(tempPassword)).phoneNumber(request.getPhoneNumber())
				.role(Role.CASE_WORKER).status(AccountStatus.INACTIVE).build();

		User savedUser = userRepository.save(user);
		log.info("Case worker base record saved successfully with generated ID: {}", savedUser.getId());

		String token = UUID.randomUUID().toString();
		PasswordResetToken resetToken = PasswordResetToken.builder().token(token).user(savedUser)
				.expiryDate(LocalDateTime.now().plusHours(24)).build();

		tokenRepository.save(resetToken);

		String setupLink = frontendBaseUrl + "/reset-password?token=" + token;

		String emailBody = readTemplate(accountSetupTemplate).replace("{{name}}", savedUser.getName())
				.replace("{{link}}", setupLink);

		log.info("Dispatching confirmation HTML payload to notification service for user ID: {}", savedUser.getId());
		notificationFeignClient.sendEmail(EmailRequest.builder().to(savedUser.getEmail())
				.subject("IES Account Created - Set Your Password").body(emailBody).build());

		return UserResponse.builder().id(savedUser.getId()).name(savedUser.getName()).email(savedUser.getEmail())
				.phoneNumber(savedUser.getPhoneNumber()).role(savedUser.getRole()).status(savedUser.getStatus())
				.build();
	}

	/**
	 * Authenticates credentials submitted during security challenges. Evaluates
	 * security locking matrix constraints and tracking rules before issuing active
	 * sessions.
	 *
	 * @param request the challenge credentials containing email and password
	 *                attributes
	 * @return a token payload wrapper granting platform system access context
	 */
	@Override
	@org.springframework.transaction.annotation.Transactional(noRollbackFor = { BadRequestException.class,
			ForbiddenException.class })
	public LoginResponse login(LoginRequest request) {
		log.info("Processing login request attempt for email identity: {}", request.getEmail());

		User user = userRepository.findByEmail(request.getEmail()).orElseThrow(() -> {
			log.warn("Login rejection: No profile mapped to email entity {}", request.getEmail());
			return new BadRequestException("Invalid email or password");
		});

		if (user.getStatus() == AccountStatus.INACTIVE) {
			log.warn("Login rejection: Account state is set to INACTIVE for user ID {}", user.getId());
			throw new ForbiddenException("Account is Inactive, Please Activate your Account");
		}

		if (user.getStatus() == AccountStatus.LOCKED) {
			if (user.getFailedAttempts() >= 10) {
				log.error("Login isolation rule triggered: Blocked credential entry for permanently LOCKED user ID {}",
						user.getId());
				throw new ForbiddenException(
						"Account is permanently locked due to 10 failed attempts. Please contact the Admin.");
			}

			if (user.getLockTime() != null && user.getLockTime().plusMinutes(5).isAfter(LocalDateTime.now())) {
				long secondsRemaining = java.time.Duration
						.between(LocalDateTime.now(), user.getLockTime().plusMinutes(5)).toSeconds();
				log.warn(
						"Login isolation rule triggered: Account under temporary cooldown matrix lock for user ID {}. Cooldown remaining: {} seconds.",
						user.getId(), secondsRemaining);

				long minutes = secondsRemaining / 60;
				long seconds = secondsRemaining % 60;
				throw new ForbiddenException(
						String.format("Account is temporarily locked. Try again in %d min, %d sec.", minutes, seconds));
			} else {
				log.info("Temporary lockout frame expired. Resetting status to ACTIVE for user ID: {}", user.getId());
				user.setStatus(AccountStatus.ACTIVE);
				user.setLockTime(null);
				userRepository.save(user);
			}
		}

		if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
			int currentFailed = user.getFailedAttempts() + 1;
			user.setFailedAttempts(currentFailed);
			log.warn(
					"Security Event: Credential validation failure registered for user ID {}. Tracking failed sequence index: {}",
					user.getId(), currentFailed);

			if (currentFailed >= 10) {
				user.setStatus(AccountStatus.LOCKED);
				user.setLockTime(null);
				userRepository.save(user);
				log.error(
						"Security Escalation: User ID {} has crossed maximum system validation thresholds and is now permanently LOCKED.",
						user.getId());
				throw new ForbiddenException("Account has been permanently locked due to 10 failed attempts.");
			} else if (currentFailed >= 5) {
				user.setStatus(AccountStatus.LOCKED);
				user.setLockTime(LocalDateTime.now());
				userRepository.save(user);
				log.warn(
						"Security Escalation: User ID {} has been assigned a temporary 5-minute cooldown safety lock block.",
						user.getId());
				throw new ForbiddenException("Account has been temporarily locked for 5 minutes.");
			} else {
				userRepository.save(user);
				throw new BadRequestException("Invalid email or password");
			}
		}

		log.info(
				"Authentication validated. Resetting metrics counters and releasing JWT session context token for user ID: {}",
				user.getId());
		user.setFailedAttempts(0);
		user.setLockTime(null);
		user.setStatus(AccountStatus.ACTIVE);
		userRepository.save(user);

		String token = jwtService.generateToken(user);

		return LoginResponse.builder().id(user.getId()).name(user.getName()).email(user.getEmail()).role(user.getRole())
				.accessToken(token).build();
	}

	/**
	 * Provisions a self-service public consumer citizen registration account
	 * instantly.
	 *
	 * @param request the details container capturing citizen contact metrics
	 * @return the auto-assigned unique database primary tracking key identifier
	 */
	@Override
	@Transactional
	public UUID createCitizenUser(CitizenUserRequest request) {
		log.info("Processing self-service Citizen user enrollment request for email: {}", request.getEmail());

		if (userRepository.existsByEmail(request.getEmail())) {
			log.warn("Citizen registration rejected: Email duplicate match for address {}", request.getEmail());
			throw new DuplicateResourceException("Email already exists");
		}

		User user = new User();
		user.setName(request.getName());
		user.setEmail(request.getEmail());
		user.setPassword(passwordEncoder.encode(request.getPassword()));
		user.setPhoneNumber(request.getPhoneNumber());
		user.setRole(Role.CITIZEN);
		user.setStatus(AccountStatus.ACTIVE);

		User savedUser = userRepository.save(user);
		log.info("Citizen user profile successfully provisioned with auto-generated entry ID: {}", savedUser.getId());
		return savedUser.getId();
	}

	/**
	 * Initiates out-of-band communication containing single-use password recovery
	 * paths.
	 *
	 * @param request the container mapping the target identity email requested for
	 *                recovery
	 */
	@Override
	@Transactional
	public void forgotPassword(ForgotPasswordRequest request) {
		log.info("Processing password recovery transaction mapping check for entry email: {}", request.getEmail());
		User user = userRepository.findByEmail(request.getEmail()).orElseThrow(() -> {
			log.warn("Recovery rejected: No registered user matched to identity query address {}", request.getEmail());
			return new ResourceNotFoundException("User not found with this email");
		});

		tokenRepository.deleteByUser(user);

		String token = UUID.randomUUID().toString();
		PasswordResetToken resetToken = PasswordResetToken.builder().token(token).user(user)
				.expiryDate(LocalDateTime.now().plusMinutes(15)).build();

		tokenRepository.save(resetToken);

		String resetLink = frontendBaseUrl + "/reset-password?token=" + token;

		String emailBody = readTemplate(passwordResetTemplate).replace("{{name}}", user.getName()).replace("{{link}}",
				resetLink);

		log.info("Dispatching secure recovery verification token context block via email to user ID: {}", user.getId());
		notificationFeignClient.sendEmail(EmailRequest.builder().to(user.getEmail())
				.subject("IES Password Reset Request").body(emailBody).build());
	}

	/**
	 * Consumes verification signature traces to re-sync security credential mapping
	 * records.
	 *
	 * @param request the container combining valid single-use tokens and updated
	 *                credential maps
	 */
	@Override
	@Transactional
	public void resetPassword(ResetPasswordRequest request) {
		log.info("Processing token authorization request check step for password recovery execution.");
		PasswordResetToken resetToken = tokenRepository.findByToken(request.getToken()).orElseThrow(() -> {
			log.warn(
					"Credential reset signature processing failed: Verification token record string match not located inside table index.");
			return new ResourceNotFoundException("Invalid password reset token");
		});

		if (resetToken.isExpired()) {
			tokenRepository.delete(resetToken);
			log.warn(
					"Credential reset signature processing rejected: Security token associated with user ID {} has expired.",
					resetToken.getUser().getId());
			throw new BadRequestException("Password reset token has expired");
		}

		User user = resetToken.getUser();
		user.setPassword(passwordEncoder.encode(request.getNewPassword()));
		user.setStatus(AccountStatus.ACTIVE);

		user.setFailedAttempts(0);
		user.setLockTime(null);

		userRepository.save(user);
		tokenRepository.delete(resetToken);
		log.info(
				"Credential synchronization successful. Security profile updated and session tracking link consumed for user ID: {}",
				user.getId());
	}

	/**
	 * Executes administrative overrides altering account capability states
	 * targeting internal workers.
	 *
	 * @param userId  the system primary key tracking the target account entity
	 * @param request the structural status configuration changes being applied
	 */
	@Override
	@Transactional
	public void updateWorkerStatus(UUID userId, StatusUpdateRequest request) {
		log.info("Administrative command intercepted: Altering account status parameters for user ID: {} to status: {}",
				userId, request.getStatus());
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

		user.setStatus(request.getStatus());
		user.setFailedAttempts(0);
		user.setLockTime(null);
		userRepository.save(user);

		if (request.getStatus() == AccountStatus.INACTIVE || request.getStatus() == AccountStatus.LOCKED) {
			log.info(
					"Evicting active cryptographic sessions and cleaning active pending transaction states for administrative isolated user ID: {}",
					userId);
			tokenRepository.deleteByUser(user);
		}
	}

	/**
	 * Explicitly destroys session validity records by intercepting and blacklisting
	 * the provided token.
	 *
	 * @param authorizationHeader the raw Bearer string block passed inside incoming
	 *                            HTTP request context
	 */
	@Override
	@Transactional
	public void logout(String authorizationHeader) {
		if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
			throw new BadRequestException("Invalid or missing Authorization header");
		}

		String token = authorizationHeader.substring(7);
		java.util.Date expirationDate = jwtService.extractExpiration(token);

		LocalDateTime expiryLocalDateTime = expirationDate.toInstant().atZone(java.time.ZoneId.systemDefault())
				.toLocalDateTime();

		BlacklistedToken blacklistedToken = BlacklistedToken.builder().token(token).expiryDate(expiryLocalDateTime)
				.build();

		blacklistedTokenRepository.save(blacklistedToken);
		log.info(
				"Active session signature revoked. Token mapped successfully to local application isolation blacklist until expiry deadline: {}",
				expiryLocalDateTime);
	}

}