package org.example;

import org.example.dao.UserDaoImpl;
import org.example.model.User;
import org.example.service.UserService;
import org.example.service.UserServiceImpl;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.util.HibernateUtil;
import org.hibernate.Session;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Scanner;

public class MainApp {
    private static final Logger logger = LogManager.getLogger(MainApp.class);
    private static final UserService userService = new UserServiceImpl(new UserDaoImpl());
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        // Test database connection
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            logger.info("Hibernate connection test successful");
        } catch (Exception e) {
            logger.error("Failed to connect to database", e);
            System.out.println("Failed to connect to database: " + e.getMessage());
            return;
        }

        logger.info("Application started");

        boolean running = true;
        while (running) {
            printMenu();
            int choice = getIntInput("Enter your choice: ");

            try {
                switch (choice) {
                    case 1 -> createUser();
                    case 2 -> viewAllUsers();
                    case 3 -> viewUserById();
                    case 4 -> updateUser();
                    case 5 -> deleteUser();
                    case 6 -> running = false;
                    default -> System.out.println("Invalid choice. Please try again.");
                }
            } catch (Exception e) {
                logger.error("Error occurred: {}", e.getMessage());
                System.out.println("Error: " + e.getMessage());
            }
        }

        HibernateUtil.shutdown();
        logger.info("Application stopped");
        scanner.close();
    }

    private static void printMenu() {
        System.out.println("\nUser Management System");
        System.out.println("1. Create User");
        System.out.println("2. View All Users");
        System.out.println("3. View User by ID");
        System.out.println("4. Update User");
        System.out.println("5. Delete User");
        System.out.println("6. Exit");
    }

    private static int getIntInput(String prompt) {
        System.out.print(prompt);
        while (!scanner.hasNextInt()) {
            System.out.println("Please enter a valid number!");
            scanner.next(); // consume invalid input
            System.out.print(prompt);
        }
        int input = scanner.nextInt();
        scanner.nextLine(); // consume newline
        return input;
    }

    private static void createUser() {
        System.out.println("\nCreate New User");
        String name = getStringInput("Enter name: ");
        String email = getStringInput("Enter email: ");
        int age = getIntInput("Enter age: ");

        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setAge(age);

        try {
            User createdUser = userService.createUser(user);
            System.out.println("User created successfully with ID: " + createdUser.getId());
            logger.info("Created new user with ID: {}", createdUser.getId());
        } catch (Exception e) {
            System.out.println("Error creating user: " + e.getMessage());
            logger.error("Error creating user", e);
        }
    }

    private static void viewAllUsers() {
        try {
            List<User> users = userService.getAllUsers();
            if (users.isEmpty()) {
                System.out.println("\nNo users found.");
            } else {
                System.out.println("\nList of Users:");
                System.out.println("------------------------------------------------------------------");
                System.out.printf("%-5s %-20s %-25s %-5s %-20s%n",
                        "ID", "Name", "Email", "Age", "Created At");
                System.out.println("------------------------------------------------------------------");

                users.forEach(user -> System.out.printf("%-5d %-20s %-25s %-5d %-20s%n",
                        user.getId(),
                        truncate(user.getName(), 18),
                        truncate(user.getEmail(), 23),
                        user.getAge(),
                        user.getCreatedAt()));
            }
            logger.info("Viewed all users, total: {}", users.size());
        } catch (Exception e) {
            System.out.println("Error retrieving users: " + e.getMessage());
            logger.error("Error retrieving users", e);
        }
    }

    private static void viewUserById() {
        Long id = (long) getIntInput("Enter user ID: ");

        try {
            var user = userService.getUserById(id);
            if (user.isPresent()) {
                System.out.println("\nUser Details:");
                System.out.println("----------------------------------------");
                System.out.printf("%-15s: %d%n", "ID", user.get().getId());
                System.out.printf("%-15s: %s%n", "Name", user.get().getName());
                System.out.printf("%-15s: %s%n", "Email", user.get().getEmail());
                System.out.printf("%-15s: %d%n", "Age", user.get().getAge());
                System.out.printf("%-15s: %s%n", "Created At", user.get().getCreatedAt());
                logger.info("Viewed user with ID: {}", id);
            } else {
                System.out.println("User not found with ID: " + id);
                logger.warn("User not found with ID: {}", id);
            }
        } catch (Exception e) {
            System.out.println("Error retrieving user: " + e.getMessage());
            logger.error("Error retrieving user with ID: {}", id, e);
        }
    }

    private static void updateUser() {
        Long id = (long) getIntInput("Enter user ID to update: ");

        try {
            var userOptional = userService.getUserById(id);
            if (userOptional.isEmpty()) {
                System.out.println("User not found with ID: " + id);
                return;
            }

            User existingUser = userOptional.get();
            System.out.println("\nCurrent User Details:");
            System.out.printf("%-15s: %s%n", "Name", existingUser.getName());
            System.out.printf("%-15s: %s%n", "Email", existingUser.getEmail());
            System.out.printf("%-15s: %d%n", "Age", existingUser.getAge());

            User updatedUser = new User();
            updatedUser.setName(getStringInputWithDefault(
                    "Enter new name (current: " + existingUser.getName() + "): ",
                    existingUser.getName()));
            updatedUser.setEmail(getStringInputWithDefault(
                    "Enter new email (current: " + existingUser.getEmail() + "): ",
                    existingUser.getEmail()));
            updatedUser.setAge(getIntInputWithDefault(
                    "Enter new age (current: " + existingUser.getAge() + "): ",
                    existingUser.getAge()));

            userService.updateUser(id, updatedUser);
            System.out.println("User updated successfully.");
            logger.info("Updated user with ID: {}", id);
        } catch (Exception e) {
            System.out.println("Error updating user: " + e.getMessage());
            logger.error("Error updating user with ID: {}", id, e);
        }
    }

    private static void deleteUser() {
        Long id = (long) getIntInput("Enter user ID to delete: ");

        try {
            userService.deleteUser(id);
            System.out.println("User deleted successfully.");
            logger.info("Deleted user with ID: {}", id);
        } catch (Exception e) {
            System.out.println("Error deleting user: " + e.getMessage());
            logger.error("Error deleting user with ID: {}", id, e);
        }
    }

    // Helper methods
    private static String getStringInput(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private static String getStringInputWithDefault(String prompt, String defaultValue) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();
        return input.isEmpty() ? defaultValue : input;
    }

    private static int getIntInputWithDefault(String prompt, int defaultValue) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();
        return input.isEmpty() ? defaultValue : Integer.parseInt(input);
    }

    private static String truncate(String str, int length) {
        if (str == null) return "";
        return str.length() > length ? str.substring(0, length - 3) + "..." : str;
    }
}