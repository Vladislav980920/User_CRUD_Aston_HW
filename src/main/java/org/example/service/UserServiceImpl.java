package org.example.service;

import org.example.dto.UserCreateRequest;
import org.example.dto.UserEvent;
import org.example.dto.UserResponse;
import org.example.dto.UserUpdateRequest;
import org.example.exception.UserNotFoundException;
import org.example.model.User;
import org.example.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final KafkaTemplate<String, UserEvent> kafkaTemplate;
    private static final String USER_TOPIC = "user-events";

    @Override
    @Transactional
    public UserResponse createUser(UserCreateRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DataIntegrityViolationException("Email already exists");
        }

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .age(request.getAge())
                .build();

        User savedUser = userRepository.save(user);

        // Отправка события в Kafka
        UserEvent event = UserEvent.builder()
                .operation("CREATE")
                .email(savedUser.getEmail())
                .name(savedUser.getName())
                .build();
        kafkaTemplate.send(USER_TOPIC, event);
        log.info("Sent CREATE event to Kafka for user: {}", savedUser.getEmail());

        return mapToResponse(savedUser);
    }

    @Override
    public Page<UserResponse> getAllUsers(Pageable pageable) {
        return null;
    }

    @Override
    public UserResponse getUserById(Long id) {
        return null;
    }

    @Override
    public UserResponse updateUser(Long id, UserUpdateRequest request) {
        return null;
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));

        userRepository.deleteById(id);


        UserEvent event = UserEvent.builder()
                .operation("DELETE")
                .email(user.getEmail())
                .name(user.getName())
                .build();
        kafkaTemplate.send(USER_TOPIC, event);
        log.info("Sent DELETE event to Kafka for user: {}", user.getEmail());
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