package com.econobotTwo.EconobotTwoFinal;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

@Service
public class SupabaseFileService {

    private final String SUPABASE_URL = "https://pytwnohkdsgfiugdqrld.supabase.co/storage/v1/object/teacher-files/";
    private final String SUPABASE_API_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6InB5dHdub2hrZHNnZml1Z2RxcmxkIiwicm9sZSI6InNlcnZpY2Vfcm9sZSIsImlhdCI6MTc2OTQ1MjczMSwiZXhwIjoyMDg1MDI4NzMxfQ.Jr-yEZId2aLigQ0dLgRO0h4oXX8DNwn7oQdzIFxBXok"; // use server key for backend uploads

    private final RestTemplate restTemplate = new RestTemplate();

    public String uploadTeacherFile(MultipartFile file) throws Exception {
        String filename = file.getOriginalFilename();

        HttpHeaders headers = new HttpHeaders();
        headers.set("apikey", SUPABASE_API_KEY);
        headers.set("Authorization", "Bearer " + SUPABASE_API_KEY);
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);

        HttpEntity<byte[]> entity = new HttpEntity<>(file.getBytes(), headers);

        ResponseEntity<String> response = restTemplate.exchange(
                SUPABASE_URL + filename,
                HttpMethod.POST,
                entity,
                String.class
        );

        if (response.getStatusCode().is2xxSuccessful()) {
            // Return public URL
            return SUPABASE_URL + filename;
        } else {
            throw new RuntimeException("Supabase upload failed: " + response.getBody());
        }
    }
}