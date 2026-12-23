package com.shobakaBarabaka.infSys3.service;

import com.shobakaBarabaka.infSys3.dto.RegisterRequest;
import com.shobakaBarabaka.infSys3.dto.UserResponse;
import com.shobakaBarabaka.infSys3.exception.FieldErrorException;
import com.shobakaBarabaka.infSys3.model.AppUser;
import com.shobakaBarabaka.infSys3.model.Role;
import com.shobakaBarabaka.infSys3.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final int BCRYPT_MAX_BYTES = 72;

    private final AppUserRepository users;
    private final PasswordEncoder encoder;

    @Transactional
    public UserResponse register(RegisterRequest req) {
        if (req.password().getBytes(StandardCharsets.UTF_8).length > BCRYPT_MAX_BYTES) {
            throw FieldErrorException.badRequest("password",
                    "Пароль слишком длинный (не более 72 байт)");
        }
        if (users.existsByUsername(req.username())) {
            throw FieldErrorException.conflict("username", "Это имя пользователя уже занято");
        }
        AppUser saved = users.save(
                new AppUser(req.username(), encoder.encode(req.password()), Role.USER));
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public UserResponse current(String username) {
        AppUser user = users.findByUsername(username)
                .orElseThrow(() -> new BadCredentialsException("Пользователь не найден"));
        return toResponse(user);
    }

    private UserResponse toResponse(AppUser u) {
        return new UserResponse(u.getId(), u.getUsername(), u.getRole());
    }
}