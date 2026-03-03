package com.bookstore.service;

import com.bookstore.model.User;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * UserService — manages user registration, authentication, and profile updates.
 *
 * Fan-in  (Ca) : OrderService, PaymentService, DeliveryService, NotificationService = 4
 * Fan-out (Ce) : 0   (no dependency on other services)
 * Instability  : 0 / (4 + 0) = 0.00  →  Fully Stable
 */
public class UserService {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    private static final int MIN_PASSWORD_LENGTH = 8;

    // Simulated in-memory store
    private Map<Integer, User> userStore = new HashMap<>();
    private int nextId = 1;

    // ── Registration ───────────────────────────────────────────────────────────

    public User registerUser(String name, String email, String phone,
                             String address, String role) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be blank.");
        }
        if (!isValidEmail(email)) {
            throw new IllegalArgumentException("Invalid email format: " + email);
        }
        if (isEmailTaken(email)) {
            throw new IllegalStateException("Email already registered: " + email);
        }
        User user = new User(nextId++, name.trim(), email, phone, address, role);
        userStore.put(user.getUserId(), user);
        System.out.println("[UserService] Registered: " + user);
        return user;
    }

    // ── Authentication ─────────────────────────────────────────────────────────

    public boolean authenticate(String email, String password) {
        if (email == null || password == null) return false;
        if (password.length() < MIN_PASSWORD_LENGTH)  return false;
        // Simplified: just check if user exists (real impl would check hashed pw)
        return userStore.values().stream()
                        .anyMatch(u -> u.getEmail().equalsIgnoreCase(email));
    }

    // ── Profile Management ─────────────────────────────────────────────────────

    public User getUserById(int userId) {
        User u = userStore.get(userId);
        if (u == null) throw new IllegalArgumentException("User not found: " + userId);
        return u;
    }

    public User updateProfile(int userId, String phone, String address) {
        User u = getUserById(userId);
        if (phone   != null) u.setPhone(phone);
        if (address != null) u.setAddress(address);
        System.out.println("[UserService] Profile updated for userId=" + userId);
        return u;
    }

    public boolean deactivateUser(int userId) {
        User u = getUserById(userId);
        u.setActive(false);
        System.out.println("[UserService] Deactivated userId=" + userId);
        return true;
    }

    public boolean activateUser(int userId) {
        User u = getUserById(userId);
        u.setActive(true);
        System.out.println("[UserService] Activated userId=" + userId);
        return true;
    }

    // ── Admin Queries ──────────────────────────────────────────────────────────

    public List<User> getAllUsers() {
        return new ArrayList<>(userStore.values());
    }

    public List<User> getActiveUsers() {
        List<User> result = new ArrayList<>();
        for (User u : userStore.values()) {
            if (u.isActive()) result.add(u);
        }
        return result;
    }

    // ── Helpers ────────────────────────────────────────────────────────────────

    private boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email).matches();
    }

    private boolean isEmailTaken(String email) {
        return userStore.values().stream()
                        .anyMatch(u -> u.getEmail().equalsIgnoreCase(email));
    }
}
