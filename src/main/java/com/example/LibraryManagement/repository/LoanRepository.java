package com.example.LibraryManagement.repository;

import com.example.LibraryManagement.models.Loan;
import com.example.LibraryManagement.models.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LoanRepository extends JpaRepository<Loan, Long> {
    long countByBookAndStatus(Book book, String status);

    List<Loan> findByBookAndStatus(Book book, String status);

    List<Loan> findByUserAndStatus(com.example.LibraryManagement.models.User user, String status);

    List<Loan> findByUser(com.example.LibraryManagement.models.User user);

    List<Loan> findByBook(Book book);
}