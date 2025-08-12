package com.example.LibraryManagement.services;

import com.example.LibraryManagement.models.Fine;
import com.example.LibraryManagement.repository.FineRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Service layer for Fine operations.
 * Handles business logic related to managing fines.
 */
@Service
public class FineService {

    @Autowired
    private FineRepository fineRepository;

    /**
     * Retrieves all fines.
     * @return A list of all Fine entities.
     */
    public List<Fine> getAllFines() {
        return fineRepository.findAll();
    }

    /**
     * Retrieves a fine by its ID.
     * @param id The ID of the fine.
     * @return An Optional containing the Fine if found.
     */
    public Optional<Fine> getFineById(Long id) {
        return fineRepository.findById(id);
    }

    /**
     * Creates a new fine.
     * This method is typically called internally by LoanService when a book is returned late.
     * @param fine The Fine object to save.
     * @return The created Fine entity.
     */
    public Fine createFine(Fine fine) {
        return fineRepository.save(fine);
    }

    /**
     * Updates an existing fine.
     * @param id The ID of the fine to update.
     * @param fineDetails The updated fine details.
     * @return The updated Fine entity, or null if not found.
     */
    public Fine updateFine(Long id, Fine fineDetails) {
        Optional<Fine> optionalFine = fineRepository.findById(id);
        if (optionalFine.isPresent()) {
            Fine existingFine = optionalFine.get();
            existingFine.setAmount(fineDetails.getAmount());
            existingFine.setPaid(fineDetails.isPaid());
            // Loan cannot be changed for an existing fine
            return fineRepository.save(existingFine);
        }
        return null;
    }

    /**
     * Marks a fine as paid.
     * @param id The ID of the fine to mark as paid.
     * @return The updated Fine entity, or null if not found.
     */
    public Fine markFinePaid(Long id) {
        Optional<Fine> optionalFine = fineRepository.findById(id);
        if (optionalFine.isPresent()) {
            Fine fine = optionalFine.get();
            fine.setPaid(true);
            return fineRepository.save(fine);
        }
        return null;
    }

    /**
     * Marks a fine as unpaid.
     * @param id The ID of the fine to mark as unpaid.
     * @return The updated Fine entity, or null if not found.
     */
    public Fine markFineUnpaid(Long id) {
        Optional<Fine> optionalFine = fineRepository.findById(id);
        if (optionalFine.isPresent()) {
            Fine fine = optionalFine.get();
            fine.setPaid(false);
            return fineRepository.save(fine);
        }
        return null;
    }

    /**
     * Deletes a fine record.
     * @param id The ID of the fine to delete.
     */
    public void deleteFine(Long id) {
        fineRepository.deleteById(id);
    }
}
