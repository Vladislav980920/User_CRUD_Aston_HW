package org.example.dao;

import org.example.model.User;
import org.example.util.HibernateUtil;
import org.hibernate.Session;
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

    @BeforeEach
    void clearDatabase() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            session.beginTransaction();
            session.createMutationQuery("DELETE FROM User").executeUpdate();
            session.getTransaction().commit();
        } catch (Exception e) {
            fail("Failed to clear database: " + e.getMessage());
        }
    }

    @AfterAll
    static void tearDown() {
        HibernateUtil.shutdown();
    }

    @Test
    @Order(1)
    @DisplayName("Сохранение пользователя должно работать корректно")
    void save_ShouldSaveUser() {
        User user = new User();
        user.setName("Test User");
        user.setEmail("test@example.com");
        user.setAge(30);
        user.setCreatedAt(LocalDateTime.now());

        User savedUser = userDao.save(user);

        assertNotNull(savedUser.getId(), "ID сохранённого пользователя не должен быть null");
        assertEquals("Test User", savedUser.getName());
        assertEquals("test@example.com", savedUser.getEmail());
        assertEquals(30, savedUser.getAge());
        assertNotNull(savedUser.getCreatedAt());
    }

    @Test
    @Order(2)
    @DisplayName("Поиск по ID должен возвращать сохранённого пользователя")
    void findById_ShouldReturnUser() {
        User user = new User();
        user.setName("Find User");
        user.setEmail("find@example.com");
        User savedUser = userDao.save(user);

        Optional<User> foundUser = userDao.findById(savedUser.getId());

        assertTrue(foundUser.isPresent(), "Пользователь должен быть найден");
        assertEquals(savedUser.getId(), foundUser.get().getId());
        assertEquals("Find User", foundUser.get().getName());
        assertEquals("find@example.com", foundUser.get().getEmail());
    }

    @Test
    @Order(3)
    @DisplayName("Поиск всех пользователей должен возвращать всех сохранённых пользователей")
    void findAll_ShouldReturnAllUsers() {
        // Arrange
        User user1 = new User();
        user1.setName("User 1");
        user1.setEmail("user1@example.com");

        User user2 = new User();
        user2.setName("User 2");
        user2.setEmail("user2@example.com");

        // Act
        userDao.save(user1);
        userDao.save(user2);

        List<User> users = userDao.findAll();

        // Assert
        assertNotNull(users, "Возвращаемый список пользователей не должен быть null");
        assertEquals(2, users.size(), "Должны вернуться ровно 2 пользователя");
        assertTrue(users.stream().anyMatch(u -> "User 1".equals(u.getName())),
                "User 1 должен быть в результате");
        assertTrue(users.stream().anyMatch(u -> "User 2".equals(u.getName())),
                "User 2 должен быть в результате");
    }

    @Test
    @Order(4)
    @DisplayName("Обновление пользователя должно изменять его данные")
    void update_ShouldUpdateUser() {
        User user = new User();
        user.setName("Original Name");
        user.setEmail("original@example.com");
        User savedUser = userDao.save(user);

        savedUser.setName("Updated Name");
        savedUser.setEmail("updated@example.com");
        userDao.update(savedUser);

        Optional<User> updatedUser = userDao.findById(savedUser.getId());

        assertTrue(updatedUser.isPresent(), "Пользователь должен быть найден после обновления");
        assertEquals("Updated Name", updatedUser.get().getName());
        assertEquals("updated@example.com", updatedUser.get().getEmail());
    }

    @Test
    @Order(5)
    @DisplayName("Удаление пользователя должно удалять его из базы данных")
    void delete_ShouldRemoveUser() {
        User user1 = new User();
        user1.setName("User 1");
        user1.setEmail("user1@example.com");  // Обязательное поле

        User user2 = new User();
        user2.setName("User 2");
        user2.setEmail("user2@example.com");  // Обязательное поле

        userDao.save(user1);
        User savedUser2 = userDao.save(user2);

        userDao.delete(savedUser2.getId());

        List<User> remainingUsers = userDao.findAll();
        assertEquals(1, remainingUsers.size(), "Должен остаться только один пользователь");
        assertEquals(user1.getId(), remainingUsers.get(0).getId(), "Оставшийся пользователь должен быть user1");

        assertFalse(userDao.findById(savedUser2.getId()).isPresent(), "Удалённый пользователь не должен находиться");
    }
}