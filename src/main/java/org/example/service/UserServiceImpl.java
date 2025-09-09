package org.example.service;

import org.example.dto.UserCreateRequest;
import org.example.dto.UserResponse;
import org.example.dto.UserUpdateRequest;
import org.example.exception.UserNotFoundException;
import org.example.model.User;
import org.example.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.client.circuitbreaker.CircuitBreaker;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final CircuitBreakerFactory circuitBreakerFactory;

    @Override
    @Transactional
    public UserResponse createUser(UserCreateRequest request) {
        CircuitBreaker circuitBreaker = circuitBreakerFactory.create("userService");

        return circuitBreaker.run(() -> {
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new DataIntegrityViolationException("Email already exists");
            }

            User user = User.builder()
                    .name(request.getName())
                    .email(request.getEmail())
                    .age(request.getAge())
                    .createdAt(LocalDateTime.now())
                    .build();

            User savedUser = userRepository.save(user);
            return mapToResponse(savedUser);
        }, throwable -> {
            log.error("Circuit breaker fallback for createUser", throwable);
            throw new RuntimeException("Service temporarily unavailable");
        });
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserResponse> getAllUsers(Pageable pageable) {
        CircuitBreaker circuitBreaker = circuitBreakerFactory.create("userService");

        return circuitBreaker.run(() ->
                        userRepository.findAll(pageable).map(this::mapToResponse),
                throwable -> {
                    log.error("Circuit breaker fallback for getAllUsers", throwable);
                    return Page.empty();
                }
        );
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        CircuitBreaker circuitBreaker = circuitBreakerFactory.create("userService");

        return circuitBreaker.run(() -> {
            User user = userRepository.findById(id)
                    .orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));
            return mapToResponse(user);
        }, throwable -> {
            log.error("Circuit breaker fallback for getUserById", throwable);
            throw new RuntimeException("Service temporarily unavailable");
        });
    }

    @Override
    @Transactional
    public UserResponse updateUser(Long id, UserUpdateRequest request) {
        CircuitBreaker circuitBreaker = circuitBreakerFactory.create("userService");

        return circuitBreaker.run(() -> {
            User user = userRepository.findById(id)
                    .orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));

            if (!request.getEmail().equals(user.getEmail()) &&
                    userRepository.existsByEmail(request.getEmail())) {
                throw new DataIntegrityViolationException("Email already exists");
            }

            user.setName(request.getName());
            user.setEmail(request.getEmail());
            user.setAge(request.getAge());

            User updatedUser = userRepository.save(user);
            return mapToResponse(updatedUser);
        }, throwable -> {
            log.error("Circuit breaker fallback for updateUser", throwable);
            throw new RuntimeException("Service temporarily unavailable");
        });
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        CircuitBreaker circuitBreaker = circuitBreakerFactory.create("userService");

        circuitBreaker.run(() -> {
            if (!userRepository.existsById(id)) {
                throw new UserNotFoundException("User not found with id: " + id);
            }
            userRepository.deleteById(id);
            return null;
        }, throwable -> {
            log.error("Circuit breaker fallback for deleteUser", throwable);
            throw new RuntimeException("Service temporarily unavailable");
        });
    }

    private UserResponse mapToResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .age(user.getAge())
                .createdAt(user.getCreatedAt())
                .build();
    }
}