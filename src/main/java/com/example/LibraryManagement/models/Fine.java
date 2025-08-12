package com.example.LibraryManagement.models;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.math.BigDecimal;


@Entity
@Table(name = "fines")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Fine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "loan_id", nullable = false, unique = true)
    private Loan loan;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false)
    private boolean paid;

    public Fine() {
    }

    public Fine(Loan loan, BigDecimal amount, boolean paid) {
        this.loan = loan;
        this.amount = amount;
        this.paid = paid;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Loan getLoan() {
        return loan;
    }

    public void setLoan(Loan loan) {
        this.loan = loan;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public boolean isPaid() {
        return paid;
    }

    public void setPaid(boolean paid) {
        this.paid = paid;
    }

    @Override
    public String toString() {
        return "Fine{" +
                "id=" + id +
                ", loanId=" + (loan != null ? loan.getId() : "N/A") +
                ", amount=" + amount +
                ", paid=" + paid +
                '}';
    }
}