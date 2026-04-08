package org.example.db.model;

import java.math.BigDecimal;

public class Payment {
    private int monthNumber;
    private BigDecimal totalPayment;
    private BigDecimal interestPayment;
    private BigDecimal principalPayment;
    private BigDecimal remainingDebt;

    public Payment(int monthNumber, BigDecimal totalPayment, BigDecimal interestPayment, BigDecimal principalPayment, BigDecimal remainingDebt) {
        this.monthNumber = monthNumber;
        this.totalPayment = totalPayment;
        this.interestPayment = interestPayment;
        this.principalPayment = principalPayment;
        this.remainingDebt = remainingDebt;
    }

    public int getMonthNumber() {
        return monthNumber;
    }

    public void setMonthNumber(int monthNumber) {
        this.monthNumber = monthNumber;
    }

    public BigDecimal getTotalPayment() {
        return totalPayment;
    }

    public void setTotalPayment(BigDecimal totalPayment) {
        this.totalPayment = totalPayment;
    }

    public BigDecimal getInterestPayment() {
        return interestPayment;
    }

    public void setInterestPayment(BigDecimal interestPayment) {
        this.interestPayment = interestPayment;
    }

    public BigDecimal getPrincipalPayment() {
        return principalPayment;
    }

    public void setPrincipalPayment(BigDecimal principalPayment) {
        this.principalPayment = principalPayment;
    }

    public BigDecimal getRemainingDebt() {
        return remainingDebt;
    }

    public void setRemainingDebt(BigDecimal remainingDebt) {
        this.remainingDebt = remainingDebt;
    }
}
