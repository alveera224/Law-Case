package com.example.demo.service;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;
import com.example.demo.entity.User;

@Service
public class TokenService {

    private final Map<String, User> tokenMap = new ConcurrentHashMap<>();

    public String generateToken(User user) {
        String token = UUID.randomUUID().toString();
        tokenMap.put(token, user);
        return token;
    }

    public User getUserFromToken(String token) {
        if (token == null) return null;
        return tokenMap.get(token);
    }

    public boolean isValidToken(String token) {
        if (token == null) return false;
        return tokenMap.containsKey(token);
    }

    public void removeToken(String token) {
        if (token != null) {
            tokenMap.remove(token);
        }
    }
}
