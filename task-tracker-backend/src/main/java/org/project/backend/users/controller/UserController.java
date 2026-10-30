package org.project.backend.users.controller;

import org.project.backend.dto.UserDtoRequest;
import org.project.backend.dto.UserDtoResponse;
import org.project.backend.users.model.User;
import org.project.backend.users.repository.UserRepository;
import org.project.backend.users.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
public class UserController {
    private final UserService userService;
    private final UserRepository userRepository;
    @Autowired

    public UserController(UserService userService, UserRepository userRepository) {
        this.userService = userService;
        this.userRepository = userRepository;
    }
    @PostMapping
    public ResponseEntity<UserDtoResponse> register(@RequestBody UserDtoRequest userDtoRequest) {
        return ResponseEntity.ok(userService.register(userDtoRequest));
    }
    @GetMapping
    public ResponseEntity<UserDtoResponse> getCurrentUser(Authentication authentication) {
        String email = authentication.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return ResponseEntity.ok(new UserDtoResponse(user.getId(), user.getEmail()));
    }
}
