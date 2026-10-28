package org.project.backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class UserDtoRequest {
    @NotBlank(message = "Email cannot be empty")
    @Email(message = "Email must be correct")
    private String email;
    @NotBlank(message = "Password cannot be empty")
    @Size(min=8, message = ("Password size must be min 8 characters"))
    private String password;
}
