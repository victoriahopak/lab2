package com.dev.bank.services;

import com.dev.bank.models.request.AuthLoginRequest;
import com.dev.bank.models.request.AuthRegisterRequest;
import com.dev.bank.models.response.AuthLoginResponse;
import com.dev.bank.models.response.AuthRegisterResponse;
import com.dev.bank.services.client.AuthenticationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.util.regex.Pattern;

@Service
public class AuthenticationServiceImpl implements AuthenticationService {
    private static final Logger logger = LoggerFactory.getLogger(AuthenticationServiceImpl.class);

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,6}$",
            Pattern.CASE_INSENSITIVE
    );

    private static final Pattern HAS_UPPERCASE = Pattern.compile("[A-Z]");
    private static final Pattern HAS_LOWERCASE = Pattern.compile("[a-z]");
    private static final Pattern HAS_DIGIT = Pattern.compile("[0-9]");
    private static final int MIN_PASSWORD_LENGTH = 8;


    @Override
    public AuthLoginResponse login(AuthLoginRequest request) {
        logger.info("Starting login process for user: {}", request.getUsername());
        AuthLoginResponse response = new AuthLoginResponse();

        final String username = request.getUsername();
        if (isNullOrEmpty(username)) {
            logger.warn("Login validation failed: 'username' field is required.");
            response.setSuccess(false);
            response.setMessage("Username field is required.");
            return response;
        }

        final String password = request.getPassword();
        if (isNullOrEmpty(password)) {
            logger.warn("Login validation failed for {}: 'password' field is required.", username);
            response.setSuccess(false);
            response.setMessage("Password field is required");
            return response;
        }

        if (password.length() < MIN_PASSWORD_LENGTH) {
            logger.warn("Login validation failed for {}: password is too short.", username);
            response.setSuccess(false);
            response.setMessage("Invalid username or password."); // Generic message for login
            return response;
        }

        logger.info("User {} logged in successfully.", username);
        response.setSuccess(true);
        response.setMessage("User has been logged in successfully");
        response.setToken("mock-jwt-token-123456789"); // Return a mock token
        return response;
    }

    @Override
    public AuthRegisterResponse register(AuthRegisterRequest request) {
        logger.info("Starting registration process for new user: {}", request.getUsername());
        AuthRegisterResponse response = new AuthRegisterResponse();

        final String username = request.getUsername();
        if (isNullOrEmpty(username)) {
            logger.warn("Registration validation failed: 'username' field is required.");
            response.setSuccess(false);
            response.setMessage("Username field is required.");
            return response;
        }

        final String password = request.getPassword();
        if (!isPasswordStrong(password)) {
            logger.warn("Registration validation failed for {}: password is not strong enough.", username);
            response.setSuccess(false);
            response.setMessage(
                    "Password is not strong enough. " +
                            "It must be at least " + MIN_PASSWORD_LENGTH + " characters long " +
                            "and contain at least one uppercase letter, one lowercase letter, and one digit."
            );
            return response;
        }

        final String email = request.getEmail();
        if (!isValidEmail(email)) {
            logger.warn("Registration validation failed for {}: invalid email format or empty field.", username);
            response.setSuccess(false);
            response.setMessage("A valid email is required.");
            return response;
        }

        final String birthday = request.getBirthday();
        if (isNullOrEmpty(birthday)) {
            logger.warn("Registration validation failed for {}: 'birthday' field is required.", username);
            response.setSuccess(false);
            response.setMessage("Birthday field is required.");
            return response;
        }

        logger.info("User {} registered successfully. Email: {}, Birthday: {}",
                username, email, birthday);
        response.setSuccess(true);
        response.setMessage("User has been registered successfully.");
        return response;
    }

    private boolean isNullOrEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }

    private boolean isValidEmail(String email) {
        if (isNullOrEmpty(email)) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email).matches();
    }

    private boolean isPasswordStrong(String password) {
        if (isNullOrEmpty(password) || password.length() < MIN_PASSWORD_LENGTH) {
            return false;
        }

        boolean hasUpper = HAS_UPPERCASE.matcher(password).find();
        boolean hasLower = HAS_LOWERCASE.matcher(password).find();
        boolean hasDigit = HAS_DIGIT.matcher(password).find();

        return hasUpper && hasLower && hasDigit;
    }
}