package com.econobotTwo.EconobotTwoFinal;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.web.bind.annotation.*;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final UserRepository userRepository;
    private final FirebaseUserService firebaseUserService;
    private final JavaMailSender mailSender;

    public AuthController(UserRepository userRepository, FirebaseUserService firebaseUserService, JavaMailSender mailSender) {
        this.userRepository = userRepository;
        this.firebaseUserService = firebaseUserService;
        this.mailSender = mailSender;
    }

    private boolean isValidPassword(String password) {
        if (password.length() < 8) return false;
        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) return true;
        }
        return false;
    }

    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody Map<String, String> body)
            throws ExecutionException, InterruptedException {

        String email = body.get("email");
        String password = body.get("password");
        String username = body.get("username");
        String roleStr = body.get("role");
        System.out.println("BODY RECEIVED: " + body);

        if (email == null || password == null || username == null || roleStr == null) {
            throw new RuntimeException("Missing fields in request");
        }

        if (!isValidPassword(password)) {
            throw new RuntimeException("Password must be at least 8 characters long and contain at least one uppercase letter");
        }

        Integer role = Integer.valueOf(roleStr);

        if (userRepository.findByEmail(email) != null) {
            throw new RuntimeException("Email already exists");
        }

        User user = new User();
        user.setId(System.currentTimeMillis());
        user.setEmail(email);
        user.setUsername(username);
        user.setPasswordHash(String.valueOf(password.hashCode()));
        user.setRole(role);

        System.out.println("➡ Saving to Firebase...");
        firebaseUserService.saveUser(user).get();
        System.out.println("Registration successful!");

        return Map.of("id", user.getId(), "email", user.getEmail());
    }

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> body)
            throws ExecutionException, InterruptedException {

        String email = body.get("email");
        String password = body.get("password");
        String role = body.get("role");

        // Fetch user from Firebase
        User user = firebaseUserService.findByEmail(email).get();

        if (user == null) {
            throw new RuntimeException("Invalid login");
        }

        // Validate password
        String hashedPassword = String.valueOf(password.hashCode());
        if (!user.getPasswordHash().equals(hashedPassword)) {
            throw new RuntimeException("Invalid login");
        }

        return Map.of(
                "id", user.getId(),
                "email", user.getEmail(),
                "role", user.getRole()

        );


    }

    @PostMapping("/forgot-password")
    public Map<String, String> forgotPassword(@RequestBody Map<String, String> body) throws ExecutionException, InterruptedException {
        String email = body.get("email").trim(); // trim whitespace
        System.out.println("Forgot password requested for email: '" + email + "'");

        // Fetch user from Firebase using your existing service
        User user = firebaseUserService.findByEmail(email).get();

        if (user == null) {
            System.out.println("User not found for email: " + email);
            return Map.of("status", "error", "message", "Email not found");
        }

        // Generate temporary password
        String tempPassword = UUID.randomUUID().toString().substring(0, 8);

        // Update user object
        user.setPasswordHash(String.valueOf(tempPassword.hashCode()));
        firebaseUserService.saveUser(user).get();
        System.out.println("Temporary password set for user: " + email);

        // Send email
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(user.getEmail());
        message.setSubject("Password Reset");
        message.setText("Your temporary password is: " + tempPassword);
        mailSender.send(message);
        System.out.println("Password reset email sent to: " + email);

        return Map.of("status", "success", "message", "Password reset email sent");
    }

    @PatchMapping("/change-password")
    public ResponseEntity<?> changePassword(@RequestBody Map<String, String> body) throws ExecutionException, InterruptedException {
        String email = body.get("email"); // user must be logged in, so this can be fetched from session/jwt
        String oldPassword = body.get("oldPassword");
        String newPassword = body.get("newPassword");

        if (email == null || oldPassword == null || newPassword == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Missing fields"));
        }

        // Fetch user from Firebase
        User user = firebaseUserService.findByEmail(email).get();
        if (user == null) {
            return ResponseEntity.status(404).body(Map.of("error", "User not found"));
        }

        // Validate old password
        String hashedOld = String.valueOf(oldPassword.hashCode());
        if (!user.getPasswordHash().equals(hashedOld)) {
            return ResponseEntity.status(403).body(Map.of("error", "Old password is incorrect"));
        }

        // Validate new password (example: min 8 chars + uppercase)
        if (newPassword.length() < 8 || !newPassword.chars().anyMatch(Character::isUpperCase)) {
            return ResponseEntity.badRequest().body(Map.of("error", "Password must be at least 8 characters long and contain an uppercase letter"));
        }

        // Save new password
        user.setPasswordHash(String.valueOf(newPassword.hashCode()));
        firebaseUserService.saveUser(user).get();

        return ResponseEntity.ok(Map.of("status", "success", "message", "Password changed successfully"));
    }
    @PostMapping("/request-role-upgrade")
    public ResponseEntity<?> requestRoleUpgrade(@RequestBody Map<String, String> body) throws ExecutionException, InterruptedException {
        String email = body.get("email").trim(); // the student email requesting upgrade

        if (email == null) return ResponseEntity.badRequest().body(Map.of("error", "Email required"));

        User user = firebaseUserService.findByEmail(email).get();
        if (user == null) return ResponseEntity.status(404).body(Map.of("error", "User not found"));

        if (user.getRole() == 2) {
            return ResponseEntity.badRequest().body(Map.of("error", "User is already a teacher"));
        }

        // Check if a pending request already exists
        java.util.List<Map<String, Object>> pendingRequests = firebaseUserService.findRoleUpgradeRequestsByEmailAndStatus(email, "PENDING").get();
        if (!pendingRequests.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Role upgrade request already pending"));
        }

        // Create request
        Map<String, Object> requestData = new HashMap<>();
        requestData.put("userEmail", email);
        requestData.put("requestedRole", 2);
        requestData.put("status", "PENDING");
        requestData.put("createdAt", LocalDateTime.now().toString());


        firebaseUserService.saveRoleUpgradeRequest(requestData).get();

        return ResponseEntity.ok(Map.of("status", "success", "message", "Role upgrade request submitted"));
    }
    @GetMapping("/pending-role-upgrades")
    public ResponseEntity<?> getPendingRoleUpgrades() throws ExecutionException, InterruptedException {
        // Fetch all requests with status "PENDING"
        java.util.List<Map<String, Object>> pendingRequests = firebaseUserService.findRoleUpgradeRequestsByStatus("PENDING").get();

        return ResponseEntity.ok(pendingRequests);
    }
    @PostMapping("/approve-role")
    public ResponseEntity<?> approveRole(@RequestBody Map<String, String> body) throws ExecutionException, InterruptedException {
        String requestId = body.get("requestId");
        String teacherEmail = body.get("teacherEmail"); // teacher who approves

        if (requestId == null || teacherEmail == null) return ResponseEntity.badRequest().body(Map.of("error", "Missing fields"));

        Map<String, Object> request = firebaseUserService.findRoleUpgradeRequestById(requestId).get();
        if (request == null) return ResponseEntity.status(404).body(Map.of("error", "Request not found"));

        String userEmail = (String) request.get("userEmail");

        // Update user role
        User user = firebaseUserService.findByEmail(userEmail).get();
        if (user == null) return ResponseEntity.status(404).body(Map.of("error", "User not found"));

        user.setRole(2);
        firebaseUserService.saveUser(user).get();

        // Mark request approved
        request.put("status", "APPROVED");
        request.put("reviewedBy", teacherEmail);
        request.put("reviewedAt", LocalDateTime.now().toString());
        firebaseUserService.updateRoleUpgradeRequest(requestId, request).get();

        return ResponseEntity.ok(Map.of("status", "success", "message", "User role upgraded to teacher"));
    }
}


