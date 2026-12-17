package com.shortvideo.backend.auth;

import com.shortvideo.backend.user.User;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Service
public class AuthService {

    private final MongoTemplate mongo;
    private final PasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthService(MongoTemplate mongo) {
        this.mongo = mongo;
    }

    public AuthDtos.AuthResponse register(
        AuthDtos.RegisterRequest request
    ) {
        String email = request.email().trim().toLowerCase();

        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException(
                "Пароль слишком длинный"
            );
        }

        Query query = Query.query(
            Criteria.where("email").is(email)
        );

        if (mongo.exists(query, User.class)) {
            throw new IllegalArgumentException(
                "Пользователь с таким email уже существует"
            );
        }

        String hash = encoder.encode(request.password());
        User user = mongo.save(new User(email, hash));

        return new AuthDtos.AuthResponse(
            user.getId(),
            user.getEmail(),
            "Регистрация успешна"
        );
    }

    public AuthDtos.AuthResponse login(
        AuthDtos.LoginRequest request
    ) {
        String email = request.email().trim().toLowerCase();

        User user = mongo.findOne(
            Query.query(Criteria.where("email").is(email)),
            User.class
        );

        if (user == null ||
            !encoder.matches(request.password(), user.getPasswordHash())) {
            throw new IllegalArgumentException(
                "Неверный email или пароль"
            );
        }

        return new AuthDtos.AuthResponse(
            user.getId(),
            user.getEmail(),
            "Вход выполнен"
        );
    }
}