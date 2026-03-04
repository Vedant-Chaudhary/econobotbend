package com.econobotTwo.EconobotTwoFinal;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class FileController {

    private final FirebaseTeacherFileService teacherFileService;
    private final StorageService storageService;
    private final SupabaseFileService supabaseFileService;

    public FileController(
            FirebaseTeacherFileService teacherFileService,
            StorageService storageService,
            SupabaseFileService supabaseFileService
    ) {
        this.teacherFileService = teacherFileService;
        this.storageService = storageService;
        this.supabaseFileService = supabaseFileService;
    }

    @PostMapping("/upload")
    public ResponseEntity<?> uploadFile(@RequestParam("file") MultipartFile file) {
        try {
            System.out.println("UPLOAD HIT: " + file.getOriginalFilename());

            // 1. Upload to Supabase
            String url = supabaseFileService.uploadTeacherFile(file);

            // 2. Save metadata to Firebase (optional)
            teacherFileService.saveTeacherFile( file.getOriginalFilename(), url).join();

            // 3. Return success response
            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "filename", file.getOriginalFilename(),
                    "url", url
            ));

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500)
                    .body(Map.of("error", e.getMessage()));
        }
    }
}
