package com.vava.backend.Config;

import com.vava.backend.Entity.Role;
import com.vava.backend.Entity.User;
import com.vava.backend.Repository.RoleRepository;
import com.vava.backend.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.HashSet;

@Component
@RequiredArgsConstructor
public class AdminAndRoleInitializer implements CommandLineRunner {
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;

    @Override
    public void run(String... args) throws Exception {
        insertIfNotExist("ROLE_STUDENT");
        insertIfNotExist("ROLE_ADMIN");

        User user = new User();
        user.setUsername("Admin");
        user.setEmail("admin@gmail.com");
        user.setPassword(passwordEncoder.encode("admin@viva123"));
        user.setStatus("ACTIVE");
        user.setRoles(new HashSet<>(Collections.singleton(roleRepository.findByName("ROLE_ADMIN").get())));
        insertAdminIfNotExit(user);
    }

    public void insertIfNotExist(String roleName) {
        if(!roleRepository.existsByName(roleName)) {
            Role role = new Role(null, roleName);
            roleRepository.save(role);
        }
    }

    public void insertAdminIfNotExit(User user) {
        if(!userRepository.existsByEmail(user.getEmail())) {
            userRepository.save(user);
        }
    }
}
