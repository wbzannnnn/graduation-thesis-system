package com.thesis.service;

import com.thesis.Entity.User;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** 单机演示用会话。每个用户只保留最近一次登录，重启后需要重新登录。 */
@Service
public class LoginTokens {
    private record Session(Integer userId, Instant expires) {}
    private final Map<String, Session> sessions = new HashMap<>();

    public synchronized String issue(User user) {
        Instant now = Instant.now();
        sessions.values().removeIf(s -> !s.expires().isAfter(now) || s.userId().equals(user.getId()));
        String token = UUID.randomUUID().toString();
        sessions.put(token, new Session(user.getId(), now.plus(2, ChronoUnit.HOURS)));
        return token;
    }

    public synchronized Integer requireUser(String authorization) {
        Session session = authorization != null && authorization.startsWith("Bearer ")
                ? sessions.get(authorization.substring(7)) : null;
        if (session == null || !session.expires().isAfter(Instant.now())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "请重新登录");
        }
        return session.userId();
    }
}
