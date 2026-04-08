package org.example.calculator;

import org.example.db.model.Payment;

import java.math.BigDecimal;
import java.util.List;

public interface PaymentCalculator {
    List<Payment> calculate(BigDecimal amount, int termMonths, BigDecimal annualInterestRate);
}
