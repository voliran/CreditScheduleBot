package org.example.calculator;

public class CalculatorFactory {

    public static PaymentCalculator getCalculator(String type) {
        if (type.equalsIgnoreCase("annuity")) {
            return new AnnuityCalculator();
        } else if (type.equalsIgnoreCase("differentiated")) {
            return new DifferentiatedCalculator();
        }
        throw new IllegalArgumentException("Неизвестный тип платежа: " + type);
    }
}
