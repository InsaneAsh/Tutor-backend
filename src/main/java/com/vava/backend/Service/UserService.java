package com.vava.backend.Service;

import com.vava.backend.Entity.User;
import com.vava.backend.Repository.UserRepository;
import com.vava.backend.helper.ImageHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final ImageHelper imageHelper;

    @Transactional
    public void uploadUserImage(String email, MultipartFile image) {
        User existingUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Invalid user email!"));
        String newImageUrl;
        if(existingUser.getImageUrl() != null)  {
            newImageUrl = imageHelper.replaceImage(existingUser.getImageUrl(), image);
        } else {
            newImageUrl = imageHelper.saveImage(image);
        }

        existingUser.setImageUrl(newImageUrl);
        userRepository.save(existingUser);
    }

    @Transactional
    public void deleteUserImage(String email) {
        User existingUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Invalid user email!"));
        if(existingUser.getImageUrl() != null)  {
           imageHelper.deleteImage(existingUser.getImageUrl());
        }

        existingUser.setImageUrl(null);
        userRepository.save(existingUser);
    }
}
