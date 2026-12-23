package com.shobakaBarabaka.infSys3.security;

import com.shobakaBarabaka.infSys3.model.AppUser;
import com.shobakaBarabaka.infSys3.model.Role;
import com.shobakaBarabaka.infSys3.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class AdminInitializer implements ApplicationRunner {

    private final AppUserRepository users;
    private final PasswordEncoder encoder;

    @Value("${app.admin.username}")
    private String username;

    @Value("${app.admin.password}")
    private String password;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (users.existsByRole(Role.ADMIN)) {
            return;
        }
        AppUser admin = users.findByUsername(username)
                .orElseGet(() -> new AppUser(username, encoder.encode(password), Role.ADMIN));
        admin.setRole(Role.ADMIN);
        users.save(admin);
    }
}