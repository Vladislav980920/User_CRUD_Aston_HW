package org.example.service;

import org.example.dao.UserDao;
import org.example.exception.UserManagementException;
import org.example.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserDao userDao;

    @InjectMocks
    private UserServiceImpl userService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setName("Test User");
        testUser.setEmail("test@example.com");
        testUser.setAge(30);
    }

    @Test
    void createUser_ShouldReturnSavedUser() {
        when(userDao.save(any(User.class))).thenReturn(testUser);

        User createdUser = userService.createUser(testUser);

        assertNotNull(createdUser);
        assertEquals("Test User", createdUser.getName());
        verify(userDao, times(1)).save(any(User.class));
    }

    @Test
    void createUser_ShouldThrowException_WhenNameIsEmpty() {
        testUser.setName("");

        assertThrows(UserManagementException.class, () -> userService.createUser(testUser));
        verify(userDao, never()).save(any(User.class));
    }

    @Test
    void getAllUsers_ShouldReturnUserList() {
        when(userDao.findAll()).thenReturn(List.of(testUser));

        List<User> users = userService.getAllUsers();

        assertFalse(users.isEmpty());
        assertEquals(1, users.size());
        verify(userDao, times(1)).findAll();
    }

    @Test
    void getUserById_ShouldReturnUser_WhenExists() {
        when(userDao.findById(1L)).thenReturn(Optional.of(testUser));

        Optional<User> foundUser = userService.getUserById(1L);

        assertTrue(foundUser.isPresent());
        assertEquals("Test User", foundUser.get().getName());
        verify(userDao, times(1)).findById(1L);
    }

    @Test
    void getUserById_ShouldReturnEmpty_WhenNotExists() {
        when(userDao.findById(1L)).thenReturn(Optional.empty());

        Optional<User> foundUser = userService.getUserById(1L);

        assertFalse(foundUser.isPresent());
        verify(userDao, times(1)).findById(1L);
    }

    @Test
    void updateUser_ShouldUpdateExistingUser() {
        when(userDao.findById(1L)).thenReturn(Optional.of(testUser));
        User updatedDetails = new User();
        updatedDetails.setName("Updated Name");
        updatedDetails.setEmail("updated@test.com");
        updatedDetails.setAge(35);

        User updatedUser = userService.updateUser(1L, updatedDetails);

        assertEquals("Updated Name", updatedUser.getName());
        assertEquals("updated@test.com", updatedUser.getEmail());
        assertEquals(35, updatedUser.getAge());
        verify(userDao, times(1)).update(testUser);
    }

    @Test
    void updateUser_ShouldThrowException_WhenUserNotFound() {
        when(userDao.findById(1L)).thenReturn(Optional.empty());
        User updatedDetails = new User();

        assertThrows(UserManagementException.class,
                () -> userService.updateUser(1L, updatedDetails));
        verify(userDao, never()).update(any(User.class));
    }

    @Test
    void deleteUser_ShouldDeleteExistingUser() {
        when(userDao.findById(1L)).thenReturn(Optional.of(testUser));

        userService.deleteUser(1L);

        verify(userDao, times(1)).delete(1L);
    }

    @Test
    void deleteUser_ShouldThrowException_WhenUserNotFound() {
        when(userDao.findById(1L)).thenReturn(Optional.empty());

        assertThrows(UserManagementException.class,
                () -> userService.deleteUser(1L));
        verify(userDao, never()).delete(anyLong());
    }
}