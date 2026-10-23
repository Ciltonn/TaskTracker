package org.project.backend.users;

import jakarta.servlet.http.HttpServletRequest;
import org.project.backend.dto.UserDtoRequest;
import org.project.backend.dto.UserDtoResponse;
import org.project.backend.users.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/")
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final UserService userService;
    @Autowired
    public AuthController(AuthenticationManager authenticationManager, UserService userService) {
        this.authenticationManager = authenticationManager;
        this.userService = userService;
    }

    @PostMapping("/sign-in")
    public ResponseEntity<UserDtoResponse> signIn(@RequestBody UserDtoRequest userDtoRequest,
                                                  HttpServletRequest httpServletRequest) {
        return null;
    }
    @PostMapping("/sign-up")
    public ResponseEntity<UserDtoResponse> signUp(@RequestBody UserDtoRequest userDtoRequest,
                                                  HttpServletRequest httpServletRequest) {
        return null;
    }
    @PostMapping("/sign-out")
    public ResponseEntity<Void> signOut(HttpServletRequest httpServletRequest) {
        return null;
    }
}
