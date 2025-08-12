package com.example.LibraryManagement.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;


@Entity
@Table(name = "users")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String username;
    private String phoneNumber;
    private int totalBooksBorrowed;
    private int totalBooksReturned;
    private LocalDate registeredDate;

    public User() {
    }

    public User(String username, String phoneNumber, int totalBooksBorrowed, int totalBooksReturned, LocalDate registeredDate) {
        this.username = username;
        this.phoneNumber = phoneNumber;
        this.totalBooksBorrowed = totalBooksBorrowed;
        this.totalBooksReturned = totalBooksReturned;
        this.registeredDate = registeredDate;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public int getTotalBooksBorrowed() {
        return totalBooksBorrowed;
    }

    public void setTotalBooksBorrowed(int totalBooksBorrowed) {
        this.totalBooksBorrowed = totalBooksBorrowed;
    }

    public int getTotalBooksReturned() {
        return totalBooksReturned;
    }

    public void setTotalBooksReturned(int totalBooksReturned) {
        this.totalBooksReturned = totalBooksReturned;
    }

    public LocalDate getRegisteredDate() {
        return registeredDate;
    }

    public void setRegisteredDate(LocalDate registeredDate) {
        this.registeredDate = registeredDate;
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", totalBooksBorrowed=" + totalBooksBorrowed +
                ", totalBooksReturned=" + totalBooksReturned +
                ", registeredDate=" + registeredDate +
                '}';
    }
}