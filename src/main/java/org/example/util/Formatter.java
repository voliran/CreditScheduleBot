package org.example.util;

import org.example.db.model.CreditRequest;
import org.example.db.model.Payment;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.List;
import java.util.Locale;

public class Formatter {

    private static final DecimalFormat decimalFormat = new DecimalFormat("#,##0.00",
            DecimalFormatSymbols.getInstance(Locale.of("ru", "RU")));

    public static String formatMoney(BigDecimal amount) {
        return decimalFormat.format(amount) + " ₽";
    }

    public static String formatPaymentSchedule(List<Payment> payments) {
        StringBuilder sb = new StringBuilder();
        sb.append("График платежей:\n\n");

        int total = payments.size();
        int showFirst = Math.min(10, total);

        for (int i = 0; i < showFirst; i++) {
            Payment p = payments.get(i);
            sb.append(String.format("Месяц %d:\n", p.getMonthNumber()));
            sb.append(String.format("Платёж: %s\n", formatMoney(p.getTotalPayment())));
            sb.append(String.format("Процентный платеж: %s\n", formatMoney(p.getInterestPayment())));
            sb.append(String.format("Платеж по основному долгу: %s\n", formatMoney(p.getPrincipalPayment())));
            sb.append(String.format("Остаток долга: %s\n\n", formatMoney(p.getRemainingDebt())));
        }

        if (total > 12) {
            sb.append("...\n\n");
            for (int i = total - 3; i < total; i++) {
                Payment p = payments.get(i);
                sb.append(String.format("Месяц %d: %s\n", p.getMonthNumber(), formatMoney(p.getTotalPayment())));
            }
        }

        Payment last = payments.get(total - 1);
        BigDecimal totalSum = last.getTotalPayment().multiply(BigDecimal.valueOf(total));
        sb.append(String.format("\nИтого: %s\n", formatMoney(totalSum)));

        return sb.toString();
    }

    public static String formatHistory(List<CreditRequest> history) {
        if (history.isEmpty()) {
            return "У вас пока нет сохранённых расчётов.\n\nИспользуйте /calculate для нового расчёта.";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Ваши последние расчёты:\n\n");

        for (int i = 0; i < Math.min(10, history.size()); i++) {
            CreditRequest req = history.get(i);
            String type = req.getPaymentType().equals("annuity") ? "Аннуитетный" : "Дифференцированный";
            sb.append(String.format("%d. %s • %d мес • %.1f%% • %s\n",
                    i + 1,
                    formatMoney(req.getAmount()),
                    req.getTermMonths(),
                    req.getInterestRate(),
                    type
            ));
        }

        return sb.toString();
    }

    public static String formatAnalytics(List<CreditRequest> requests) {
        if (requests.isEmpty()) {
            return "Нет данных для анализа";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Аналитика по запросам\n\n");
        sb.append("Всего: ").append(requests.size()).append("\n\n");

        long annuityCount = requests.stream().filter(r -> r.getPaymentType().equals("annuity")).count();
        long diffCount = requests.stream().filter(r -> r.getPaymentType().equals("differentiated")).count();

        sb.append("По типам платежей:\n");
        sb.append("Аннуитетный: ").append(annuityCount).append(" (")
                .append(annuityCount * 100 / requests.size()).append("%)\n");
        sb.append("Дифференцированный: ").append(diffCount).append(" (")
                .append(diffCount * 100 / requests.size()).append("%)\n\n");

        double avgAmount = requests.stream()
                .mapToDouble(r -> r.getAmount().doubleValue())
                .average().orElse(0);
        double avgTerm = requests.stream()
                .mapToInt(CreditRequest::getTermMonths)
                .average().orElse(0);
        double avgRate = requests.stream()
                .mapToDouble(r -> r.getInterestRate().doubleValue())
                .average().orElse(0);

        sb.append("Средние параметры:\n");
        sb.append("Сумма: ").append(formatMoney(BigDecimal.valueOf(avgAmount))).append("\n");
        sb.append("Срок: ").append(String.format("%.1f", avgTerm)).append(" мес.\n");
        sb.append("Ставка: ").append(String.format("%.2f", avgRate)).append("%\n");

        return sb.toString();
    }
}