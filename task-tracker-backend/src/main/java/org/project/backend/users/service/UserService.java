package org.project.backend.users.service;

import org.project.common.dto.EmailMessageDto;
import org.project.backend.dto.UserDtoRequest;
import org.project.backend.dto.UserDtoResponse;
import org.project.backend.exception.ConflictException;
import org.project.backend.exception.NotFoundException;
import org.project.backend.kafka.KafkaProducerService;
import org.project.backend.users.model.User;
import org.project.backend.users.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.security.core.userdetails.User.builder;

@Service
public class UserService implements UserDetailsService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final KafkaProducerService kafkaProducerService;

    @Autowired
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, KafkaProducerService kafkaProducerService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.kafkaProducerService = kafkaProducerService;
    }

    @Transactional
    public User register(UserDtoRequest userDtoRequest) {
        if (userRepository.existsByEmail(userDtoRequest.getEmail())) {
            throw new ConflictException("Email already exists");
        }
        User user = new User(userDtoRequest.getEmail(),
                passwordEncoder.encode(userDtoRequest.getPassword())
        );
        try {
            User saved = userRepository.save(user);
            kafkaProducerService.sendEmail(new EmailMessageDto(saved.getEmail(), "Register", "Thanks for register"));
            return saved;
        } catch (DataIntegrityViolationException e) {
            throw new ConflictException("User already exists");
        }
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return userRepository.findByEmail(email)
                .map(user -> builder()
                        .username(user.getEmail())
                        .password(user.getPassword())
                        .authorities("ROLE_USER")
                        .build())
                .orElseThrow(() -> new NotFoundException("User not found"));
    }
    @Transactional(readOnly = true)
    public User getByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User not found"));
    }

    @Transactional (readOnly = true)
    public User findById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(()-> new NotFoundException("User not found"));
    }
}
