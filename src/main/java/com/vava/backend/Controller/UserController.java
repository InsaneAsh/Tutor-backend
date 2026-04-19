package com.vava.backend.Controller;

import com.vava.backend.Service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Objects;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PutMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> uplaodImage(
            @RequestPart("image") MultipartFile image,
            Authentication authentication
    ) {
        if(!Objects.requireNonNull(image.getContentType()).startsWith("image/")){
            throw new RuntimeException("Invalid file type");
        }
        userService.uploadUserImage(authentication.getName(), image);
        return ResponseEntity.ok("Image Uploaded successfully");
    }

    @PutMapping("/remove")
    public ResponseEntity<String> removeImage(Authentication authentication) {
        userService.deleteUserImage(authentication.getName());
        return ResponseEntity.ok("Image removed successfully");
    }
}
