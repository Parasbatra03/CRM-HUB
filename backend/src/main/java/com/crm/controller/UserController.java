package com.crm.controller;

import com.crm.dto.UserDTO;
import com.crm.model.User;
import com.crm.repository.UserRepository;
import com.crm.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:8080", "http://localhost:5500", "file://"})
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    /**
     * Get current user info
     */
    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'SALES', 'VIEWER')")
    public ResponseEntity<?> getCurrentUser(Authentication authentication) {
        User currentUser = (User) authentication.getPrincipal();
        return ResponseEntity.ok(UserDTO.fromEntity(currentUser));
    }

    /**
     * Get all users (ADMIN only)
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserDTO>> getAllUsers() {
        List<User> users = userRepository.findAll();
        List<UserDTO> userDTOs = users.stream()
                .map(UserDTO::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(userDTOs);
    }

    /**
     * Get users by role (ADMIN/MANAGER only)
     */
    @GetMapping("/by-role/{role}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<List<UserDTO>> getUsersByRole(@PathVariable String role) {
        try {
            User.Role userRole = User.Role.valueOf(role.toUpperCase());
            List<User> users = userRepository.findByRole(userRole);
            List<UserDTO> userDTOs = users.stream()
                    .map(UserDTO::fromEntity)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(userDTOs);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Get user by ID
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<?> getUserById(@PathVariable Long id) {
        Optional<User> user = userRepository.findById(id);
        if (user.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
        }
        return ResponseEntity.ok(UserDTO.fromEntity(user.get()));
    }

    /**
     * Create new user (ADMIN only)
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createUser(@RequestBody UserDTO userDTO) {
        try {
            // Check if username already exists
            if (userRepository.existsByUsername(userDTO.getUsername())) {
                return ResponseEntity.badRequest().body("Username already exists");
            }

            User user = new User();
            user.setUsername(userDTO.getUsername());
            user.setEmail(userDTO.getEmail());
            user.setFirstName(userDTO.getFirstName());
            user.setLastName(userDTO.getLastName());
            user.setRole(User.Role.valueOf(userDTO.getRole().toUpperCase()));
            user.setActive(true);

            User savedUser = userService.registerUser(user, "DefaultPassword123"); // Default password
            return ResponseEntity.status(HttpStatus.CREATED).body(UserDTO.fromEntity(savedUser));

        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error creating user: " + e.getMessage());
        }
    }

    /**
     * Update user (ADMIN only)
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateUser(@PathVariable Long id, @RequestBody UserDTO userDTO) {
        try {
            Optional<User> existingUser = userRepository.findById(id);

            if (existingUser.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
            }

            User user = existingUser.get();

            // Update fields
            if (userDTO.getFirstName() != null) user.setFirstName(userDTO.getFirstName());
            if (userDTO.getLastName() != null) user.setLastName(userDTO.getLastName());
            if (userDTO.getEmail() != null) user.setEmail(userDTO.getEmail());
            if (userDTO.getRole() != null) {
                user.setRole(User.Role.valueOf(userDTO.getRole().toUpperCase()));
            }

            User updatedUser = userRepository.save(user);
            return ResponseEntity.ok(UserDTO.fromEntity(updatedUser));

        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error updating user: " + e.getMessage());
        }
    }

    /**
     * Delete user (ADMIN only)
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        try {
            Optional<User> user = userRepository.findById(id);

            if (user.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
            }

            userRepository.deleteById(id);
            return ResponseEntity.ok("User deleted successfully");

        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error deleting user: " + e.getMessage());
        }
    }

    /**
     * Update user password
     */
    @PutMapping("/{id}/password")
    @PreAuthorize("hasRole('ADMIN') or @userService.canUpdateUserPassword(#id, authentication)")
    public ResponseEntity<?> updatePassword(@PathVariable Long id, 
                                           @RequestParam String currentPassword,
                                           @RequestParam String newPassword) {
        try {
            Optional<User> user = userRepository.findById(id);

            if (user.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
            }

            userService.changePassword(user.get(), currentPassword, newPassword);
            return ResponseEntity.ok("Password updated successfully");

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error updating password: " + e.getMessage());
        }
    }

    /**
     * Activate/Deactivate user
     */
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateUserStatus(@PathVariable Long id, @RequestParam boolean active) {
        try {
            Optional<User> user = userRepository.findById(id);

            if (user.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
            }

            user.get().setActive(active);
            User updatedUser = userRepository.save(user.get());

            return ResponseEntity.ok(UserDTO.fromEntity(updatedUser));

        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error updating user status: " + e.getMessage());
        }
    }

    /**
     * Get active sales team members
     */
    @GetMapping("/sales-team/active")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'SALES')")
    public ResponseEntity<List<UserDTO>> getActiveSalesTeam() {
        List<User> users = userRepository.findByRoleAndActiveTrue(User.Role.SALES);
        List<UserDTO> userDTOs = users.stream()
                .map(UserDTO::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(userDTOs);
    }

    /**
     * Get user statistics
     */
    @GetMapping("/stats")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getUserStats() {
        try {
            long totalUsers = userRepository.count();
            long activeUsers = userRepository.countByActiveTrue();
            long adminCount = userRepository.countByRole(User.Role.ADMIN);
            long managerCount = userRepository.countByRole(User.Role.MANAGER);
            long salesCount = userRepository.countByRole(User.Role.SALES);
            long viewerCount = userRepository.countByRole(User.Role.VIEWER);

            return ResponseEntity.ok(new Object() {
                public final long total = totalUsers;
                public final long active = activeUsers;
                public final long inactive = totalUsers - activeUsers;
                public final long admins = adminCount;
                public final long managers = managerCount;
                public final long sales = salesCount;
                public final long viewers = viewerCount;
            });

        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error retrieving statistics: " + e.getMessage());
        }
    }
}
