package org.example.calculator;

import org.example.db.model.Payment;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public class AnnuityCalculator implements PaymentCalculator {

    @Override
    public List<Payment> calculate(BigDecimal amount, int termMonths, BigDecimal annualInterestRate) {
        List<Payment> payments = new ArrayList<>();

        BigDecimal monthlyRate = annualInterestRate
                .divide(BigDecimal.valueOf(100), 10, RoundingMode.HALF_EVEN)
                .divide(BigDecimal.valueOf(12), 10, RoundingMode.HALF_EVEN);

        BigDecimal onePlusRate = BigDecimal.ONE.add(monthlyRate);
        BigDecimal pow = onePlusRate.pow(termMonths);
        BigDecimal annuityFactor = monthlyRate.multiply(pow)
                .divide(pow.subtract(BigDecimal.ONE), 10, RoundingMode.HALF_EVEN);

        BigDecimal monthlyPayment = amount.multiply(annuityFactor)
                .setScale(2, RoundingMode.HALF_EVEN);

        BigDecimal remainingDebt = amount;

        for (int month = 1; month <= termMonths; month++) {
            BigDecimal interestPayment = remainingDebt.multiply(monthlyRate)
                    .setScale(2, RoundingMode.HALF_EVEN);
            BigDecimal principalPayment = monthlyPayment.subtract(interestPayment)
                    .setScale(2, RoundingMode.HALF_EVEN);
            remainingDebt = remainingDebt.subtract(principalPayment)
                    .setScale(2, RoundingMode.HALF_EVEN);

            if (remainingDebt.compareTo(BigDecimal.ZERO) < 0) {
                remainingDebt = BigDecimal.ZERO;
            }

            payments.add(new Payment(month, monthlyPayment, interestPayment, principalPayment, remainingDebt));
        }

        return payments;
    }
}
