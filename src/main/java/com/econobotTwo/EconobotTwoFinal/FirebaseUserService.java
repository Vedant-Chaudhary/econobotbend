package com.econobotTwo.EconobotTwoFinal;

import com.google.api.core.ApiFuture;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;

@Service
public class FirebaseUserService {

    private static DatabaseReference getUsersRef() {
        return FirebaseDatabase.getInstance().getReference("users");
    }

    private static DatabaseReference getRoleUpgradeRequestsRef() {
        return FirebaseDatabase.getInstance().getReference("roleUpgradeRequests");
    }

    // ---------------- USERS ---------------- //

    public static CompletableFuture<User> findByEmail(String email) {
        CompletableFuture<User> future = new CompletableFuture<>();

        getUsersRef().orderByChild("email").equalTo(email)
                .addListenerForSingleValueEvent(new com.google.firebase.database.ValueEventListener() {
                    @Override
                    public void onDataChange(com.google.firebase.database.DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            for (com.google.firebase.database.DataSnapshot child : snapshot.getChildren()) {
                                User user = child.getValue(User.class);
                                future.complete(user);
                                return;
                            }
                        }
                        future.complete(null);
                    }

                    @Override
                    public void onCancelled(com.google.firebase.database.DatabaseError error) {
                        future.completeExceptionally(error.toException());
                    }
                });

        return future;
    }

    public CompletableFuture<Void> saveUser(User user) {
        String id = String.valueOf(user.getId());
        ApiFuture<Void> apiFuture = getUsersRef().child(id).setValueAsync(user);
        return toCompletableFuture(apiFuture);
    }

    // ---------------- ROLE UPGRADE REQUESTS ---------------- //

    // Create a new request and return its generated ID
    public CompletableFuture<String> saveRoleUpgradeRequest(Map<String, Object> request) {
        String requestId = UUID.randomUUID().toString();
        request.put("id", requestId); // store the ID inside the object
        ApiFuture<Void> apiFuture = getRoleUpgradeRequestsRef().child(requestId).setValueAsync(request);
        return toCompletableFuture(apiFuture).thenApply(v -> requestId);
    }

    public CompletableFuture<Map<String, Object>> findRoleUpgradeRequestById(String requestId) {
        CompletableFuture<Map<String, Object>> future = new CompletableFuture<>();
        getRoleUpgradeRequestsRef().child(requestId)
                .addListenerForSingleValueEvent(new com.google.firebase.database.ValueEventListener() {
                    @Override
                    public void onDataChange(com.google.firebase.database.DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            Map<String, Object> request = (Map<String, Object>) snapshot.getValue();
                            request.put("id", snapshot.getKey());
                            future.complete(request);
                        } else {
                            future.complete(null);
                        }
                    }

                    @Override
                    public void onCancelled(com.google.firebase.database.DatabaseError error) {
                        future.completeExceptionally(error.toException());
                    }
                });
        return future;
    }

    // Fetch requests by user email + status
    public CompletableFuture<List<Map<String, Object>>> findRoleUpgradeRequestsByEmailAndStatus(String email, String status) {
        CompletableFuture<List<Map<String, Object>>> future = new CompletableFuture<>();
        getRoleUpgradeRequestsRef()
                .addListenerForSingleValueEvent(new com.google.firebase.database.ValueEventListener() {
                    @Override
                    public void onDataChange(com.google.firebase.database.DataSnapshot snapshot) {
                        List<Map<String, Object>> results = new ArrayList<>();
                        for (com.google.firebase.database.DataSnapshot child : snapshot.getChildren()) {
                            Map<String, Object> request = (Map<String, Object>) child.getValue();
                            if (email.equals(request.get("userEmail")) && status.equals(request.get("status"))) {
                                request.put("id", child.getKey());
                                results.add(request);
                            }
                        }
                        future.complete(results);
                    }

                    @Override
                    public void onCancelled(com.google.firebase.database.DatabaseError error) {
                        future.completeExceptionally(error.toException());
                    }
                });
        return future;
    }

    // Fetch all requests by status (e.g., "PENDING") for teachers
    public CompletableFuture<List<Map<String, Object>>> findRoleUpgradeRequestsByStatus(String status) {
        CompletableFuture<List<Map<String, Object>>> future = new CompletableFuture<>();
        getRoleUpgradeRequestsRef()
                .addListenerForSingleValueEvent(new com.google.firebase.database.ValueEventListener() {
                    @Override
                    public void onDataChange(com.google.firebase.database.DataSnapshot snapshot) {
                        List<Map<String, Object>> results = new ArrayList<>();
                        for (com.google.firebase.database.DataSnapshot child : snapshot.getChildren()) {
                            Map<String, Object> request = (Map<String, Object>) child.getValue();
                            if (status.equals(request.get("status"))) {
                                request.put("id", child.getKey());
                                results.add(request);
                            }
                        }
                        future.complete(results);
                    }

                    @Override
                    public void onCancelled(com.google.firebase.database.DatabaseError error) {
                        future.completeExceptionally(error.toException());
                    }
                });
        return future;
    }

    // Update a role upgrade request
    public CompletableFuture<Void> updateRoleUpgradeRequest(String requestId, Map<String, Object> request) {
        ApiFuture<Void> apiFuture = getRoleUpgradeRequestsRef().child(requestId).setValueAsync(request);
        return toCompletableFuture(apiFuture);
    }

    // ---------------- UTILITY ---------------- //

    private static <T> CompletableFuture<T> toCompletableFuture(ApiFuture<T> apiFuture) {
        CompletableFuture<T> completable = new CompletableFuture<>();
        apiFuture.addListener(() -> {
            try {
                completable.complete(apiFuture.get());
            } catch (Exception e) {
                completable.completeExceptionally(e);
            }
        }, Executors.newSingleThreadExecutor());
        return completable;
    }
}
