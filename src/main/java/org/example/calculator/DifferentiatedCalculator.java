package org.example.calculator;

import org.example.db.model.Payment;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public class DifferentiatedCalculator implements PaymentCalculator {

    @Override
    public List<Payment> calculate(BigDecimal amount, int termMonths, BigDecimal annualInterestRate) {
        List<Payment> payments = new ArrayList<>();

        BigDecimal monthlyRate = annualInterestRate
                .divide(BigDecimal.valueOf(100), 10, RoundingMode.HALF_EVEN)
                .divide(BigDecimal.valueOf(12), 10, RoundingMode.HALF_EVEN);

        BigDecimal principalPerMonth = amount.divide(BigDecimal.valueOf(termMonths), 2, RoundingMode.HALF_EVEN);
        BigDecimal remainingDebt = amount;

        for (int month = 1; month <= termMonths; month++) {
            BigDecimal interestPayment = remainingDebt.multiply(monthlyRate)
                    .setScale(2, RoundingMode.HALF_EVEN);
            BigDecimal totalPayment = principalPerMonth.add(interestPayment)
                    .setScale(2, RoundingMode.HALF_EVEN);
            remainingDebt = remainingDebt.subtract(principalPerMonth)
                    .setScale(2, RoundingMode.HALF_EVEN);

            if (remainingDebt.compareTo(BigDecimal.ZERO) < 0) {
                remainingDebt = BigDecimal.ZERO;
            }

            payments.add(new Payment(month, totalPayment, interestPayment, principalPerMonth, remainingDebt));
        }

        return payments;
    }
}
