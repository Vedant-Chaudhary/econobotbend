package com.econobotTwo.EconobotTwoFinal;

import com.google.api.core.ApiFuture;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;

@Service
public class GeminiService {

    private final Client geminiClient;
    private final FirebaseTeacherFileService teacherFileService;

    public GeminiService(FirebaseTeacherFileService teacherFileService) {
        this.teacherFileService = teacherFileService;
        this.geminiClient = Client.builder()
                .apiKey("AIzaSyAD7kflTs9dykxJ1dyQnaPVzh_vhyv618s") // Store securely in production
                .build();
    }

    /**
     * Builds a structured AI prompt by combining system instructions, teacher files, and student input,
     * sends it to Gemini, and saves the prompt + response to Firebase under the user ID.
     *
     * @param studentPrompt Student’s text input
     * @param userId        User ID of the student
     * @param userRole      User role (e.g., student, teacher) for later access
     * @return Generated AI text
     */
    public String generatePrompt(String studentPrompt, Long userId, int userRole) {

        // --- 1. Build prompt ---
        List<Map<String, Object>> teacherFiles = teacherFileService.getInMemoryFiles(userId);

        StringBuilder promptBuilder = new StringBuilder();
        promptBuilder.append("System instructions:\n");
        promptBuilder.append(
                "You are an educational AI tutor. Provide explanations, guidance, and examples based on available resources and your knowledge of economics. " +
                        "additionally please read all the pdfs and files present in this file:https://pytwnohkdsgfiugdqrld.supabase.co/storage/v1/object/teacher-files/ " +
                        "and use these files as means to answer questiosn, supplementing that with your general knowledge of economics to fill the gaps. please also be aware, any time there is a mention of files uploaded in the prompt it is referring to the supabase link \n\n"
        );

        promptBuilder.append("Student prompt:\n");
        promptBuilder.append(studentPrompt).append("\n");

        String finalPrompt = promptBuilder.toString();

        // --- 2. Call Gemini API ---
        GenerateContentResponse response = geminiClient.models.generateContent(
                "gemini-2.5-flash",
                finalPrompt,
                null
        );

        String aiText = response.text();

        // --- 3. Save to Firebase ---
        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("ai_responses")
                .child(String.valueOf(userId))
                .push(); // unique key per prompt

        Map<String, Object> data = new HashMap<>();
        data.put("userId", userId);
        data.put("role", userRole);
        data.put("prompt", studentPrompt);
        data.put("response", aiText);
        data.put("timestamp", System.currentTimeMillis());

        ApiFuture<Void> future = ref.setValueAsync(data);

        // Optional: handle completion asynchronously
        future.addListener(() -> {
            try {
                future.get(); // blocks until write completes
                System.out.println("Saved AI response for user " + userId);
            } catch (Exception e) {
                System.err.println("Failed to save AI response: " + e.getMessage());
            }
        }, Executors.newSingleThreadExecutor());

        return aiText;
    }
}