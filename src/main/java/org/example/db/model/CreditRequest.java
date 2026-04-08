package org.example.db.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class CreditRequest {
    private int id;
    private int userId;
    private BigDecimal amount;
    private int termMonths;
    private BigDecimal interestRate;
    private String paymentType;
    private LocalDateTime createdAt;

    public CreditRequest(int userId, BigDecimal amount, int termMonths, BigDecimal interestRate, String paymentType) {
        this.userId = userId;
        this.amount = amount;
        this.termMonths = termMonths;
        this.interestRate = interestRate;
        this.paymentType = paymentType;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public int getTermMonths() {
        return termMonths;
    }

    public void setTermMonths(int termMonths) {
        this.termMonths = termMonths;
    }

    public BigDecimal getInterestRate() {
        return interestRate;
    }

    public void setInterestRate(BigDecimal interestRate) {
        this.interestRate = interestRate;
    }

    public String getPaymentType() {
        return paymentType;
    }

    public void setPaymentType(String paymentType) {
        this.paymentType = paymentType;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
