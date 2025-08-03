package org.example;

import org.example.dao.UserDao;
import org.example.dao.UserDaoImpl;
import org.example.model.User;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.util.HibernateUtil;
import org.hibernate.Session;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Scanner;

public class MainApp {
    private static final Logger logger = LogManager.getLogger(MainApp.class);
    private static final UserDao userDao = new UserDaoImpl();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {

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
            System.out.println("\nUser Management System");
            System.out.println("1. Create User");
            System.out.println("2. View All Users");
            System.out.println("3. View User by ID");
            System.out.println("4. Update User");
            System.out.println("5. Delete User");
            System.out.println("6. Exit");
            System.out.print("Enter your choice: ");

            int choice = scanner.nextInt();
            scanner.nextLine(); // consume newline

            try {
                switch (choice) {
                    case 1:
                        createUser();
                        break;
                    case 2:
                        viewAllUsers();
                        break;
                    case 3:
                        viewUserById();
                        break;
                    case 4:
                        updateUser();
                        break;
                    case 5:
                        deleteUser();
                        break;
                    case 6:
                        running = false;
                        break;
                    default:
                        System.out.println("Invalid choice. Please try again.");
                }
            } catch (Exception e) {
                logger.error("Error occurred: {}", e.getMessage());
                System.out.println("Error: " + e.getMessage());
            }
        }

        HibernateUtil.shutdown();
        logger.info("Application stopped");
    }

    private static void createUser() {
        System.out.print("Enter name: ");
        String name = scanner.nextLine();

        System.out.print("Enter email: ");
        String email = scanner.nextLine();

        System.out.print("Enter age: ");
        int age = scanner.nextInt();
        scanner.nextLine(); // consume newline

        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setAge(age);
        user.setCreatedAt(LocalDateTime.now());

        userDao.save(user);
        System.out.println("User created successfully with ID: " + user.getId());
    }

    private static void viewAllUsers() {
        List<User> users = userDao.findAll();
        if (users.isEmpty()) {
            System.out.println("No users found.");
        } else {
            System.out.println("\nList of Users:");
            users.forEach(user -> System.out.printf(
                    "ID: %d, Name: %s, Email: %s, Age: %d, Created At: %s%n",
                    user.getId(), user.getName(), user.getEmail(),
                    user.getAge(), user.getCreatedAt()
            ));
        }
    }

    private static void viewUserById() {
        System.out.print("Enter user ID: ");
        Long id = scanner.nextLong();
        scanner.nextLine(); // consume newline

        var user = userDao.findById(id);
        if (user.isPresent()) {
            System.out.printf(
                    "\nUser Details:\nID: %d\nName: %s\nEmail: %s\nAge: %d\nCreated At: %s%n",
                    user.get().getId(), user.get().getName(),
                    user.get().getEmail(), user.get().getAge(),
                    user.get().getCreatedAt()
            );
        } else {
            System.out.println("User not found with ID: " + id);
        }
    }

    private static void updateUser() {
        System.out.print("Enter user ID to update: ");
        Long id = scanner.nextLong();
        scanner.nextLine(); // consume newline

        var userOptional = userDao.findById(id);
        if (userOptional.isEmpty()) {
            System.out.println("User not found with ID: " + id);
            return;
        }

        User user = userOptional.get();

        System.out.print("Enter new name (current: " + user.getName() + "): ");
        String name = scanner.nextLine();
        if (!name.isEmpty()) {
            user.setName(name);
        }

        System.out.print("Enter new email (current: " + user.getEmail() + "): ");
        String email = scanner.nextLine();
        if (!email.isEmpty()) {
            user.setEmail(email);
        }

        System.out.print("Enter new age (current: " + user.getAge() + "): ");
        String ageInput = scanner.nextLine();
        if (!ageInput.isEmpty()) {
            user.setAge(Integer.parseInt(ageInput));
        }

        userDao.update(user);
        System.out.println("User updated successfully.");
    }

    private static void deleteUser() {
        System.out.print("Enter user ID to delete: ");
        Long id = scanner.nextLong();
        scanner.nextLine(); // consume newline

        var user = userDao.findById(id);
        if (user.isPresent()) {
            userDao.delete(id);
            System.out.println("User deleted successfully.");
        } else {
            System.out.println("User not found with ID: " + id);
        }
    }
}