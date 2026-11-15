package org.project.backend.users.controller;

import org.project.backend.dto.UserDtoRequest;
import org.project.backend.dto.UserDtoResponse;
import org.project.backend.security.JwtService;
import org.project.backend.users.model.User;
import org.project.backend.users.repository.UserRepository;
import org.project.backend.users.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
public class UserController {
    private final UserService userService;
    private final JwtService jwtService;

    @Autowired

    public UserController(UserService userService, JwtService jwtService) {
        this.userService = userService;
        this.jwtService = jwtService;
    }

    @PostMapping
    public ResponseEntity<UserDtoResponse> register(@RequestBody UserDtoRequest userDtoRequest) {
        User user = userService.register(userDtoRequest);
        String token = jwtService.generationToken(user);
        return ResponseEntity.status(HttpStatus.OK)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .body(new UserDtoResponse(user.getId(), user.getEmail()));
    }

    @GetMapping
    public ResponseEntity<UserDtoResponse> getCurrentUser(Authentication authentication) {
        String email = authentication.getName();
        User user = userService.getByEmail(email);
        return ResponseEntity.ok(new UserDtoResponse(user.getId(), user.getEmail()));
    }
}
