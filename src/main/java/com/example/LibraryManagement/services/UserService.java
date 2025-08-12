package com.example.LibraryManagement.services;

import com.example.LibraryManagement.models.User;
import com.example.LibraryManagement.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Service layer for User operations.
 * Contains business logic and interacts with the UserRepository.
 */
@Service // Marks this class as a Spring service
public class UserService {

    @Autowired // Injects UserRepository dependency
    private UserRepository userRepository;

    /**
     * Retrieves all users from the database.
     * @return A list of all users.
     */
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    /**
     * Retrieves a user by their ID.
     * @param id The ID of the user to retrieve.
     * @return An Optional containing the user if found, or empty if not.
     */
    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    /**
     * Creates a new user.
     * @param user The user object to save.
     * @return The saved user with its generated ID.
     */
    public User createUser(User user) {
        // Ensure totalBooksBorrowed and totalBooksReturned are 0 for new users as per requirement
        user.setTotalBooksBorrowed(0);
        user.setTotalBooksReturned(0);
        return userRepository.save(user);
    }

    /**
     * Updates an existing user.
     * @param id The ID of the user to update.
     * @param userDetails The updated user details.
     * @return The updated user, or null if the user with the given ID was not found.
     */
    public User updateUser(Long id, User userDetails) {
        Optional<User> optionalUser = userRepository.findById(id);
        if (optionalUser.isPresent()) {
            User existingUser = optionalUser.get();
            existingUser.setUsername(userDetails.getUsername());
            existingUser.setPhoneNumber(userDetails.getPhoneNumber());
            // Keep totalBooksBorrowed and totalBooksReturned as they are, or update if provided
            // For now, they are set to 0 in the frontend, so they'll be 0 unless explicitly changed by backend logic
            existingUser.setTotalBooksBorrowed(userDetails.getTotalBooksBorrowed());
            existingUser.setTotalBooksReturned(userDetails.getTotalBooksReturned());
            existingUser.setRegisteredDate(userDetails.getRegisteredDate());
            return userRepository.save(existingUser);
        }
        return null; // Or throw an exception
    }

    /**
     * Deletes a user by their ID.
     * @param id The ID of the user to delete.
     */
    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }
}