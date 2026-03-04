/*package com.econobotTwo.EconobotTwoFinal;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

@RestController
@RequestMapping("/api")  // optional, for grouping your endpoints
@CrossOrigin(origins = "*")
public class RoleRequestController {

    private final FirebaseUserService firebaseUserService;
    private final EmailService emailService; // assuming you have this service

    // Inject services via constructor
    public RoleRequestController(FirebaseUserService firebaseUserService, EmailService emailService) {
        this.firebaseUserService = firebaseUserService;
        this.emailService = emailService;
    }

    @PostMapping("/role-request")
    public ResponseEntity<?> requestRole(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        String token = UUID.randomUUID().toString();

        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("role_requests")
                .push();

        ref.setValueAsync(Map.of(
                "email", email,
                "requestedRole", 2,
                "status", "pending",
                "token", token
        ));

        emailService.sendApprovalEmail(email, token);

        return ResponseEntity.ok(Map.of("message", "Request submitted"));
    }

    @GetMapping("/approve-role")
    public ResponseEntity<?> approveRole(@RequestParam String token)
            throws ExecutionException, InterruptedException {

        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("role_requests");

        // Use get() to return an ApiFuture<DataSnapshot>
        com.google.api.core.ApiFuture<com.google.firebase.database.DataSnapshot> future = ref.get();

        DataSnapshot snapshot = future.get(); // blocks until data is fetched

        for (DataSnapshot child : snapshot.getChildren()) {
            String storedToken = child.child("token").getValue(String.class);

            if (token.equals(storedToken)) {
                String email = child.child("email").getValue(String.class);

                // Use the injected service instance
                User user = firebaseUserService.findByEmail(email).get();
                if (user == null) {
                    return ResponseEntity.status(404).body("User not found");
                }

                user.setRole(2);
                firebaseUserService.saveUser(user).get();

                child.getRef().child("status").setValueAsync("approved");

                return ResponseEntity.ok("Teacher access approved");
            }
        }

        return ResponseEntity.status(400).body("Invalid token");
    }
}*/