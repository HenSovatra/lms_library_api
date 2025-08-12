package com.example.LibraryManagement.controller;

import com.example.LibraryManagement.models.Fine;
import com.example.LibraryManagement.services.FineService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.Map;

@RestController
@RequestMapping("/api/fines")
@CrossOrigin(origins = "*")
public class FineController {

    @Autowired
    private FineService fineService;

    @GetMapping
    public List<Fine> getAllFines() {
        return fineService.getAllFines();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Fine> getFineById(@PathVariable Long id) {
        Optional<Fine> fine = fineService.getFineById(id);
        return fine.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/paid")
    public ResponseEntity<Fine> markFinePaid(@PathVariable Long id) {
        Fine updatedFine = fineService.markFinePaid(id);
        if (updatedFine != null) {
            return ResponseEntity.ok(updatedFine);
        }
        return ResponseEntity.notFound().build();
    }

    @PutMapping("/{id}/unpaid")
    public ResponseEntity<Fine> markFineUnpaid(@PathVariable Long id) {
        Fine updatedFine = fineService.markFineUnpaid(id);
        if (updatedFine != null) {
            return ResponseEntity.ok(updatedFine);
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFine(@PathVariable Long id) {
        fineService.deleteFine(id);
        return ResponseEntity.noContent().build();
    }
}
