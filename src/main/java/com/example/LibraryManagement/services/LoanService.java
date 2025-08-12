package com.example.LibraryManagement.services;


import com.example.LibraryManagement.models.Book;
import com.example.LibraryManagement.models.Loan;
import com.example.LibraryManagement.models.User;
import com.example.LibraryManagement.models.Fine;
import com.example.LibraryManagement.repository.BookRepository;
import com.example.LibraryManagement.repository.LoanRepository;
import com.example.LibraryManagement.repository.UserRepository;
import com.example.LibraryManagement.repository.FineRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Service
public class LoanService {

    @Autowired
    private LoanRepository loanRepository;

    @Autowired
    private BookRepository bookRepository; // Still needed for fetching Book entity

    @Autowired
    private UserRepository userRepository; // Still needed for fetching User entity

    @Autowired
    private FineRepository fineRepository; // Needed for Fine operations

    @Autowired
    private BookService bookService; // Inject BookService to trigger recalculations

    private static final BigDecimal FINE_PER_DAY = new BigDecimal("0.50");

    public List<Loan> getAllLoans() {
        return loanRepository.findAll();
    }

    public Optional<Loan> getLoanById(Long id) {
        return loanRepository.findById(id);
    }

    public Loan createLoan(Loan loan) {
        Book book = bookRepository.findById(loan.getBook().getId())
                .orElseThrow(() -> new RuntimeException("Book not found with ID: " + loan.getBook().getId()));

        User user = userRepository.findById(loan.getUser().getId())
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + loan.getUser().getId()));

        List<Loan> userActiveLoans = loanRepository.findByUserAndStatus(user, "Active");
        LocalDate today = LocalDate.now();

        boolean hasOverdueLoan = userActiveLoans.stream()
                .anyMatch(activeLoan -> activeLoan.getDueDate().isBefore(today));

        if (hasOverdueLoan) {
            throw new RuntimeException("User '" + user.getUsername() + "' has an overdue loan and cannot borrow new books.");
        }

        loan.setBook(book);
        loan.setUser(user);
        loan.setStatus("Active");
        loan.setReturnDate(null);

        Loan savedLoan = loanRepository.save(loan);

        bookService.recalculateAvailableCopies(book.getId());

        return savedLoan;
    }


    @Transactional
    public Loan returnLoan(Long loanId, LocalDate returnDate) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new RuntimeException("Loan not found with ID: " + loanId));

        if ("Returned".equals(loan.getStatus())) {
            throw new RuntimeException("Book for loan ID " + loanId + " has already been returned.");
        }

        // Update loan details
        loan.setReturnDate(returnDate);
        loan.setStatus("Returned");
        Loan updatedLoan = loanRepository.save(loan);

        // Trigger recalculation of available copies for the associated book via BookService
        if (loan.getBook() != null) {
            bookService.recalculateAvailableCopies(loan.getBook().getId());
        }

        // Calculate and create fine if overdue
        if (returnDate.isAfter(loan.getDueDate())) {
            long daysOverdue = ChronoUnit.DAYS.between(loan.getDueDate(), returnDate);
            BigDecimal fineAmount = FINE_PER_DAY.multiply(new BigDecimal(daysOverdue));

            Fine fine = new Fine(loan, fineAmount, false); // Create a new Fine object
            fineRepository.save(fine); // Save the fine
        }

        return updatedLoan;
    }

    @Transactional
    public void deleteLoan(Long id) {
        Loan loan = loanRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Loan not found with ID: " + id));

        Long bookId = null;
        if (loan.getBook() != null) {
            bookId = loan.getBook().getId(); // Get book ID before deleting loan
        }

        // Delete associated fines first to avoid foreign key constraint issues
        Optional<Fine> existingFine = fineRepository.findByLoanId(id);
        existingFine.ifPresent(fine -> fineRepository.delete(fine));

        loanRepository.deleteById(id);

        // If the loan was active, recalculate available copies for the book via BookService
        // This ensures the count is correct after an active loan is removed
        if ("Active".equals(loan.getStatus()) && bookId != null) {
            bookService.recalculateAvailableCopies(bookId);
        }
    }
}