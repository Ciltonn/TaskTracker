package org.project.backend.auth;

import jakarta.servlet.http.HttpServletRequest;
import org.project.backend.dto.UserDtoRequest;
import org.project.backend.dto.UserDtoResponse;
import org.project.backend.exception.NotFoundException;
import org.project.backend.security.JwtService;
import org.project.backend.users.model.User;
import org.project.backend.users.repository.UserRepository;
import org.project.backend.users.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final UserService userService;
    private final JwtService jwtService;

    @Autowired
    public AuthController(AuthenticationManager authenticationManager, UserService userService, JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.userService = userService;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> signIn(@RequestBody UserDtoRequest userDtoRequest) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(userDtoRequest.getEmail(), userDtoRequest.getPassword()));
        User user = userService.getByEmail(userDtoRequest.getEmail());
        String token = jwtService.generationToken(user);
        return ResponseEntity.ok()
                .header("Authorization", "Bearer " + token)
                .body(Map.of("message", "Login successful"));
    }

    @PostMapping("/sign-out")
    public ResponseEntity<Void> signOut(HttpServletRequest httpServletRequest) {
        return ResponseEntity.noContent().build();
    }
}
