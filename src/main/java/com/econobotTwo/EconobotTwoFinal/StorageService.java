package com.econobotTwo.EconobotTwoFinal;

import com.google.cloud.storage.Blob;
import com.google.cloud.storage.Bucket;
import com.google.firebase.cloud.StorageClient;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@Service
public class StorageService {

    public String uploadTeacherFile(MultipartFile file) {

        try {
            System.out.println("STORAGE: start upload");
            Bucket bucket = StorageClient.getInstance().bucket();
            System.out.println("STORAGE: bucket OK");

            String filename =
                    "teachers/"+
                            UUID.randomUUID() + "-" +
                            file.getOriginalFilename();

            Blob blob = bucket.create(
                    filename,
                    file.getBytes(),
                    file.getContentType()
            );
            System.out.println("STORAGE: file created");

            // Make file public
            blob.createAcl(com.google.cloud.storage.Acl.of(
                    com.google.cloud.storage.Acl.User.ofAllUsers(),
                    com.google.cloud.storage.Acl.Role.READER
            ));

            return String.format(
                    "https://storage.googleapis.com/%s/%s",
                    bucket.getName(),
                    filename
            );

        } catch (Exception e) {
            throw new RuntimeException("File upload failed", e);
        }
    }
}