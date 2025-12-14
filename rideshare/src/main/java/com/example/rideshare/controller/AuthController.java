package com.example.rideshare.controller;

import com.example.rideshare.dto.AuthRequest;
import com.example.rideshare.model.User;
import com.example.rideshare.service.UserService;
import com.example.rideshare.util.JwtUtil;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager manager;
    private final UserService service;
    private final JwtUtil jwt;

    public AuthController(AuthenticationManager manager, UserService service, JwtUtil jwt) {
        this.manager = manager;
        this.service = service;
        this.jwt = jwt;
    }

    @PostMapping("/register")
    public User register(@RequestBody User user) {
        return service.register(user.getUsername(), user.getPassword(), user.getRole());
    }

    @PostMapping("/login")
    public Map<String, String> login(@RequestBody AuthRequest req) {
        manager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        req.getUsername(), req.getPassword())
        );

        String role = service.loadUserByUsername(req.getUsername())
                .getAuthorities().iterator().next().getAuthority();

        String token = jwt.generateToken(req.getUsername(), role);
        return Map.of("token", token);
    }
}
