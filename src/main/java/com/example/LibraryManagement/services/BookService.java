package com.example.LibraryManagement.services;

import com.example.LibraryManagement.models.Book;
import com.example.LibraryManagement.repository.BookRepository;
import com.example.LibraryManagement.repository.LoanRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Service layer for Product operations.
 * Contains business logic and interacts with the ProductRepository.
 */
@Service // Marks this class as a Spring service
public class BookService {

    @Autowired // Injects BookRepository dependency
    private BookRepository bookRepository;

    @Autowired // Inject LoanRepository to count active loans
    private LoanRepository loanRepository;

    /**
     * Retrieves all books from the database and calculates their available copies.
     * @return A list of all books with updated availableCopies.
     */
    public List<Book> getAllBooks() {
        List<Book> books = bookRepository.findAll();
        // For each book, calculate available copies based on active loans
        books.forEach(book -> {
            long activeLoansCount = loanRepository.countByBookAndStatus(book, "Active");
            book.setAvailableCopies(book.getTotalCopies() - (int) activeLoansCount);
        });
        return books;
    }

    /**
     * Retrieves a book by its ID and calculates its available copies.
     * @param id The ID of the book to retrieve.
     * @return An Optional containing the book if found, or empty if not.
     */
    public Optional<Book> getBookById(Long id) {
        Optional<Book> bookOptional = bookRepository.findById(id);
        bookOptional.ifPresent(book -> {
            long activeLoansCount = loanRepository.countByBookAndStatus(book, "Active");
            book.setAvailableCopies(book.getTotalCopies() - (int) activeLoansCount);
        });
        return bookOptional;
    }

    /**
     * Creates a new book.
     * Sets availableCopies equal to totalCopies upon creation, then recalculates based on loans.
     * @param book The book object to save.
     * @return The saved book with its generated ID.
     */
    @Transactional // Ensure this operation is atomic
    public Book createBook(Book book) {
        // Initially set availableCopies to totalCopies
        book.setAvailableCopies(book.getTotalCopies());
        Book savedBook = bookRepository.save(book); // Save to get the ID for loan counting

        // After saving, recalculate based on any existing (unlikely for new book) or future loans
        // This call is important for consistency, especially if other operations (like loan creation)
        // happen immediately after book creation.
        recalculateAvailableCopies(savedBook.getId());

        return savedBook; // Return the updated book
    }

    /**
     * Updates an existing book.
     * Recalculates availableCopies based on changes to totalCopies and current active loans.
     * @param id The ID of the book to update.
     * @param bookDetails The updated book details.
     * @return The updated book, or null if the book with the given ID was not found.
     */
    @Transactional // Ensure this operation is atomic
    public Book updateBook(Long id, Book bookDetails) {
        Optional<Book> optionalBook = bookRepository.findById(id);
        if (optionalBook.isPresent()) {
            Book existingBook = optionalBook.get();

            // Update basic book details
            existingBook.setIsbn(bookDetails.getIsbn());
            existingBook.setTitle(bookDetails.getTitle());
            existingBook.setAuthor(bookDetails.getAuthor());
            existingBook.setGenre(bookDetails.getGenre());
            existingBook.setTotalCopies(bookDetails.getTotalCopies()); // Update total copies from details

            Book updatedBook = bookRepository.save(existingBook); // Save the updated book details first

            // Recalculate available copies based on current totalCopies and active loans
            recalculateAvailableCopies(updatedBook.getId());

            return updatedBook; // Return the updated book
        }
        return null; // Or throw an exception
    }

    /**
     * Deletes a book by its ID.
     * @param id The ID of the book to delete.
     */
    @Transactional // Ensure this operation is atomic
    public void deleteBook(Long id) {
        bookRepository.deleteById(id);
    }

    /**
     * Recalculates and updates the available copies for a specific book.
     * This method can be called by other services (e.g., LoanService)
     * to ensure book availability is always accurate after loan operations.
     * @param bookId The ID of the book to recalculate.
     */
    @Transactional // Ensure this operation is atomic
    public void recalculateAvailableCopies(Long bookId) {
        Optional<Book> optionalBook = bookRepository.findById(bookId);
        if (optionalBook.isPresent()) {
            Book book = optionalBook.get();
            long activeLoansCount = loanRepository.countByBookAndStatus(book, "Active");
            int newAvailableCopies = book.getTotalCopies() - (int) activeLoansCount;
            book.setAvailableCopies(Math.max(0, newAvailableCopies)); // Ensure it doesn't go below 0
            bookRepository.save(book); // Save the book with the updated available copies
        }
    }
}