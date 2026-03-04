package com.econobotTwo.EconobotTwoFinal;

import com.google.api.core.ApiFuture;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;

@Service
public class FirebaseTeacherFileService {

    // In-memory storage of uploaded files
    private final Map<Long, List<Map<String, Object>>> inMemoryFiles = new HashMap<>();

    private DatabaseReference getFilesRef() {
        return FirebaseDatabase.getInstance().getReference("teacher_files");
    }

    // Save uploaded file metadata
    public CompletableFuture<Void> saveTeacherFile(String filename, String url) {

        String files = "files";

        DatabaseReference ref = getFilesRef().child(files).push();

        Map<String, Object> fileData = Map.of(
                "filename", filename,
                "url", url,
                "uploadedAt", System.currentTimeMillis()
        );



        ApiFuture<Void> apiFuture = ref.setValueAsync(fileData);
        return toCompletableFuture(apiFuture);
    }

    // Get list of file URLs for a teacher
    public CompletableFuture<Map<String, String>> getFilesForTeacher(Long id) {
        CompletableFuture<Map<String, String>> future = new CompletableFuture<>();

        getFilesRef().child(String.valueOf(id))
                .addListenerForSingleValueEvent(new com.google.firebase.database.ValueEventListener() {

                    @Override
                    public void onDataChange(com.google.firebase.database.DataSnapshot snapshot) {

                        Map<String, String> fileMap = new HashMap<>();

                        for (com.google.firebase.database.DataSnapshot child : snapshot.getChildren()) {
                            String url = child.child("url").getValue(String.class);

                            if (url != null) {
                                fileMap.put(child.getKey(), url);
                            }
                        }

                        future.complete(fileMap);
                    }

                    @Override
                    public void onCancelled(com.google.firebase.database.DatabaseError error) {
                        future.completeExceptionally(error.toException());
                    }
                });

        return future;
    }

    // Get the in-memory list of files for a teacher
    public List<Map<String, Object>> getInMemoryFiles(Long id) {
        return inMemoryFiles.getOrDefault(id, new ArrayList<>());
    }

    // Convert ApiFuture to CompletableFuture
    protected static <T> CompletableFuture<T> toCompletableFuture(ApiFuture<T> apiFuture) {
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
