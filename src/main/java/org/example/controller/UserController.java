package org.example.controller;

import org.example.dto.UserCreateRequest;
import org.example.dto.UserUpdateRequest;
import org.example.dto.UserResponse;
import org.example.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@Slf4j
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "User Management", description = "API for managing users")
public class UserController {
    private final UserService userService;

    @Operation(
            summary = "Create a new user",
            description = "Creates a new user with the provided details. Validates input and checks for duplicate email."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "User created successfully",
                    content = @Content(schema = @Schema(implementation = UserResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "409", description = "Email already exists")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse createUser(@Valid @RequestBody UserCreateRequest request) {
        log.info("Creating user with email: {}", request.getEmail());
        UserResponse response = userService.createUser(request);
        return addLinks(response);
    }

    @Operation(
            summary = "Get all users with pagination",
            description = "Retrieves a paginated list of all users in the system."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Users retrieved successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid pagination parameters")
    })
    @GetMapping
    public PagedModel<UserResponse> getAllUsers(
            @Parameter(description = "Pagination parameters (page, size, sort)")
            Pageable pageable) {
        log.info("Retrieving all users with pagination: {}", pageable);
        Page<UserResponse> usersPage = userService.getAllUsers(pageable);

        // Создаем PagedModel с ссылками
        PagedModel<UserResponse> pagedModel = PagedModel.of(
                usersPage.getContent().stream()
                        .map(this::addLinks)
                        .toList(),
                new PagedModel.PageMetadata(
                        usersPage.getSize(),
                        usersPage.getNumber(),
                        usersPage.getTotalElements(),
                        usersPage.getTotalPages()
                )
        );

        // Добавляем ссылки для пагинации
        if (usersPage.hasNext()) {
            pagedModel.add(linkTo(methodOn(UserController.class)
                    .getAllUsers(Pageable.ofSize(usersPage.getSize())
                            .withPage(usersPage.getNumber() + 1)))
                    .withRel("next"));
        }

        if (usersPage.hasPrevious()) {
            pagedModel.add(linkTo(methodOn(UserController.class)
                    .getAllUsers(Pageable.ofSize(usersPage.getSize())
                            .withPage(usersPage.getNumber() - 1)))
                    .withRel("prev"));
        }

        pagedModel.add(linkTo(methodOn(UserController.class)
                .getAllUsers(pageable))
                .withSelfRel());

        return pagedModel;
    }

    @Operation(
            summary = "Get user by ID",
            description = "Retrieves a specific user by their unique identifier."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User found",
                    content = @Content(schema = @Schema(implementation = UserResponse.class))),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @GetMapping("/{id}")
    public UserResponse getUserById(
            @Parameter(description = "ID of the user to retrieve", example = "1")
            @PathVariable Long id) {
        log.info("Retrieving user by ID: {}", id);
        UserResponse response = userService.getUserById(id);
        return addLinks(response);
    }

    @Operation(
            summary = "Update user",
            description = "Updates an existing user's information. Validates input and checks for duplicate email."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User updated successfully",
                    content = @Content(schema = @Schema(implementation = UserResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "404", description = "User not found"),
            @ApiResponse(responseCode = "409", description = "Email already exists")
    })
    @PutMapping("/{id}")
    public UserResponse updateUser(
            @Parameter(description = "ID of the user to update", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody UserUpdateRequest request) {
        log.info("Updating user with ID: {}", id);
        UserResponse response = userService.updateUser(id, request);
        return addLinks(response);
    }

    @Operation(
            summary = "Delete user",
            description = "Deletes a user from the system by their unique identifier."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "User deleted successfully"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Object deleteUser(
            @Parameter(description = "ID of the user to delete", example = "1")
            @PathVariable Long id) {
        log.info("Deleting user with ID: {}", id);
        userService.deleteUser(id);
        return null;
    }

    private UserResponse addLinks(UserResponse userResponse) {
        return userResponse
                .add(linkTo(methodOn(UserController.class).getUserById(userResponse.getId())).withSelfRel())
                .add(linkTo(methodOn(UserController.class).updateUser(userResponse.getId(), null)).withRel("update"))
                .add(linkTo(methodOn(UserController.class).deleteUser(userResponse.getId())).withRel("delete"))
                .add(linkTo(methodOn(UserController.class).getAllUsers(Pageable.unpaged())).withRel("users"));
    }
}