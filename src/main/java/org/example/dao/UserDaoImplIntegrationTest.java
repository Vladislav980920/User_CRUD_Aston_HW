package org.example.dao;

import org.example.model.User;
import org.example.util.HibernateUtil;
import org.junit.jupiter.api.*;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class UserDaoImplIntegrationTest {

    @Container
    private static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine")
            .withDatabaseName("usersdb")
            .withUsername("postgres")
            .withPassword("1234");

    private static UserDaoImpl userDao;

    @BeforeAll
    static void setup() {
        // Override Hibernate configuration for tests
        System.setProperty("hibernate.connection.url", postgres.getJdbcUrl());
        System.setProperty("hibernate.connection.username", postgres.getUsername());
        System.setProperty("hibernate.connection.password", postgres.getPassword());

        userDao = new UserDaoImpl();
    }

    @AfterAll
    static void tearDown() {
        HibernateUtil.shutdown();
    }

    @Test
    @Order(1)
    void save_ShouldSaveUser() {
        User user = new User();
        user.setName("Test User");
        user.setEmail("test@example.com");
        user.setAge(30);
        user.setCreatedAt(LocalDateTime.now());

        User savedUser = userDao.save(user);

        assertNotNull(savedUser.getId());
        assertEquals("Test User", savedUser.getName());
        assertEquals("test@example.com", savedUser.getEmail());
        assertEquals(30, savedUser.getAge());
    }

    @Test
    @Order(2)
    void findById_ShouldReturnUser() {
        User user = new User();
        user.setName("Find User");
        user.setEmail("find@example.com");
        User savedUser = userDao.save(user);

        Optional<User> foundUser = userDao.findById(savedUser.getId());

        assertTrue(foundUser.isPresent());
        assertEquals(savedUser.getId(), foundUser.get().getId());
    }

    @Test
    @Order(3)
    void findAll_ShouldReturnAllUsers() {
        userDao.save(new User());
        userDao.save(new User());

        List<User> users = userDao.findAll();

        assertFalse(users.isEmpty());
        assertTrue(users.size() >= 2);
    }

    @Test
    @Order(4)
    void update_ShouldUpdateUser() {
        User user = new User();
        User savedUser = userDao.save(user);

        savedUser.setName("Updated Name");
        userDao.update(savedUser);

        Optional<User> updatedUser = userDao.findById(savedUser.getId());

        assertTrue(updatedUser.isPresent());
        assertEquals("Updated Name", updatedUser.get().getName());
    }

    @Test
    @Order(5)
    void delete_ShouldRemoveUser() {
        User user = new User();
        User savedUser = userDao.save(user);

        userDao.delete(savedUser.getId());
        Optional<User> deletedUser = userDao.findById(savedUser.getId());

        assertFalse(deletedUser.isPresent());
    }
}