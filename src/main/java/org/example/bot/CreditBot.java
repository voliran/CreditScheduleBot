package org.example.bot;

import io.github.cdimascio.dotenv.Dotenv;
import org.example.calculator.CalculatorFactory;
import org.example.calculator.PaymentCalculator;
import org.example.db.DatabaseConnection;
import org.example.db.dao.CreditRequestDao;
import org.example.db.model.CreditRequest;
import org.example.db.model.Payment;
import org.example.util.Formatter;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.math.BigDecimal;
import java.sql.Connection;
import java.util.*;

public class CreditBot extends TelegramLongPollingBot {

    private static final String MANAGER_LOGIN = "admin";
    private static final String MANAGER_PASSWORD = "admin";

    private final CreditRequestDao requestDao = new CreditRequestDao();

    private final Map<Long, UserSession> sessions = new HashMap<>();
    private final Set<Long> managers = new HashSet<>();

    private final String botUsername;
    private final String botToken;

    public CreditBot() {
        Dotenv dotenv = Dotenv.load();
        this.botUsername = dotenv.get("BOT_USERNAME");
        this.botToken = dotenv.get("BOT_TOKEN");

        if (botUsername == null || botToken == null) {
            throw new IllegalStateException("BOT_USERNAME и BOT_TOKEN должны быть указаны в .env файле");
        }
    }

    @Override
    public String getBotUsername() {
        return botUsername;
    }

    @Override
    public String getBotToken() {
        return botToken;
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (!update.hasMessage() || !update.getMessage().hasText()) {
            return;
        }

        long chatId = update.getMessage().getChatId();
        String text = update.getMessage().getText();
        TelegramUserData userData = new TelegramUserData(
                update.getMessage().getFrom().getUserName(),
                update.getMessage().getFrom().getFirstName(),
                update.getMessage().getFrom().getLastName()
        );

        try {
            processMessage(chatId, text, userData);
        } catch (Exception e) {
            sendMessage(chatId, "Ошибка: " + e.getMessage());
            sessions.remove(chatId);
            e.printStackTrace();
        }
    }

    private void processMessage(long chatId, String text, TelegramUserData userData) throws Exception {
        switch (text) {
            case "/start" -> handleStart(chatId, userData);
            case "/calculate" -> startCalculation(chatId);
            case "/history" -> showHistory(chatId, userData);
            case "/manager" -> startManagerLogin(chatId);
            case "/analytics" -> showAnalyticsIfAllowed(chatId);
            default -> handleSessionInput(chatId, text, userData);
        }
    }

    private void handleStart(long chatId, TelegramUserData telegramUserData) {
        String firstName = telegramUserData.firstName();
        String message = "Добро пожаловать в Credit Bot, "
                + (firstName != null ? firstName : "")
                + "!\n\n"
                + "Я помогу рассчитать график платежей по кредиту.\n\n"
                + "Команды:\n"
                + "/calculate - Рассчитать кредит\n"
                + "/history - История расчётов\n"
                + "/manager - Вход для менеджеров\n\n";

        sendMessage(chatId, message);
        sessions.remove(chatId);
    }

    private void startCalculation(long chatId) {
        UserSession session = getSession(chatId);
        session.clear();
        session.setState(BotState.AWAITING_AMOUNT);
        sendMessage(chatId, "Введите сумму кредита в рублях:\n");
    }

    private void showHistory(long chatId, TelegramUserData telegramUserData) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            List<CreditRequest> history = requestDao.findHistoryByTelegramId(conn, chatId);
            sendMessage(chatId, Formatter.formatHistory(history));
        } catch (Exception e) {
            sendMessage(chatId, "Ошибка: " + e.getMessage());
        }
    }

    private void startManagerLogin(long chatId) {
        UserSession session = getSession(chatId);
        session.clear();
        session.setState(BotState.MANAGER_LOGIN);
        sendMessage(chatId, "Вход для менеджеров\n\nВведите логин:");
    }

    private void showAnalyticsIfAllowed(long chatId) {
        if (!managers.contains(chatId)) {
            sendMessage(chatId, "Команда доступна только менеджеру. Используйте /manager");
            return;
        }

        showAnalytics(chatId);
    }

    private void showAnalytics(long chatId) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            List<CreditRequest> allRequests = requestDao.findAll(conn);
            sendMessage(chatId, Formatter.formatAnalytics(allRequests));
        } catch (Exception e) {
            sendMessage(chatId, "Ошибка: " + e.getMessage());
        }
    }

    private void handleSessionInput(long chatId, String text, TelegramUserData telegramUserData) throws Exception {
        UserSession session = sessions.get(chatId);
        if (session == null || session.getState() == BotState.NONE) {
            sendMessage(chatId, "Неизвестная команда. Используйте /start");
            return;
        }

        switch (session.getState()) {
            case AWAITING_AMOUNT -> handleAmountInput(chatId, text, session);
            case AWAITING_TERM -> handleTermInput(chatId, text, session);
            case AWAITING_RATE -> handleRateInput(chatId, text, session);
            case AWAITING_TYPE -> handleTypeInput(chatId, text, telegramUserData, session);
            case MANAGER_LOGIN -> handleManagerLoginInput(chatId, text, session);
            case MANAGER_PASSWORD -> handleManagerPasswordInput(chatId, text, session);
            case MANAGER_FILTER_MIN -> handleFilterMinInput(chatId, text, session);
            case MANAGER_FILTER_MAX -> handleFilterMaxInput(chatId, text, session);
            case MANAGER_FILTER_TYPE -> handleFilterTypeInput(chatId, text, session);
            case NONE -> sendMessage(chatId, "Используйте /start");
        }
    }

    private void handleAmountInput(long chatId, String text, UserSession session) {
        try {
            BigDecimal amount = new BigDecimal(text.replaceAll("\\s", ""));
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException();
            }

            session.setAmount(amount);
            session.setState(BotState.AWAITING_TERM);
            sendMessage(chatId, "Введите срок кредита в месяцах:\n");
        } catch (Exception e) {
            sendMessage(chatId, "Введите корректную сумму (число больше 0)");
        }
    }

    private void handleTermInput(long chatId, String text, UserSession session) {
        try {
            int term = Integer.parseInt(text);
            if (term <= 0 || term > 600) {
                throw new IllegalArgumentException();
            }

            session.setTerm(term);
            session.setState(BotState.AWAITING_RATE);
            sendMessage(chatId, "Введите годовую процентную ставку:\n");
        } catch (Exception e) {
            sendMessage(chatId, "Введите корректный срок (1-600 месяцев)");
        }
    }

    private void handleRateInput(long chatId, String text, UserSession session) {
        try {
            BigDecimal rate = new BigDecimal(text.replace(",", "."));
            if (rate.compareTo(BigDecimal.ZERO) <= 0 || rate.compareTo(BigDecimal.valueOf(100)) > 0) {
                throw new IllegalArgumentException();
            }

            session.setRate(rate);
            session.setState(BotState.AWAITING_TYPE);
            sendMessage(chatId, "Выберите тип платежа:\n1 - Аннуитетный\n2 - Дифференцированный");
        } catch (Exception e) {
            sendMessage(chatId, "Введите корректную ставку ");
        }
    }

    private void handleTypeInput(long chatId, String text, TelegramUserData telegramUserData, UserSession session) throws Exception {
        String paymentType = parsePaymentType(text);
        if (paymentType == null) {
            sendMessage(chatId, "Введите 1 или 2");
            return;
        }

        PaymentCalculator calculator = CalculatorFactory.getCalculator(paymentType);
        List<Payment> payments = calculator.calculate(session.getAmount(), session.getTerm(), session.getRate());

        try (Connection conn = DatabaseConnection.getConnection()) {
            requestDao.saveRequest(
                    conn,
                    chatId,
                    telegramUserData.username(),
                    telegramUserData.firstName(),
                    telegramUserData.lastName(),
                    session.getAmount(),
                    session.getTerm(),
                    session.getRate(),
                    paymentType
            );

            sendMessage(chatId, buildCalculationResult(session, paymentType, payments));
        }

        sessions.remove(chatId);
    }

    private void handleManagerLoginInput(long chatId, String text, UserSession session) {
        if (!MANAGER_LOGIN.equals(text)) {
            sendMessage(chatId, "Неверный логин. Попробуйте ещё раз или введите /start");
            sessions.remove(chatId);
            return;
        }

        session.setState(BotState.MANAGER_PASSWORD);
        sendMessage(chatId, "Введите пароль:");
    }

    private void handleManagerPasswordInput(long chatId, String text, UserSession session) {
        if (!MANAGER_PASSWORD.equals(text)) {
            sendMessage(chatId, "Неверный пароль. Введите /start для выхода");
            sessions.remove(chatId);
            return;
        }

        managers.add(chatId);
        session.setState(BotState.MANAGER_FILTER_MIN);
        sendMessage(chatId, "Добро пожаловать, менеджер!\n\nДоступные команды:\n/analytics - Общая статистика\n\n Хотите отфильтровать данные?\nВведите сумму от или '-' чтобы пропустить:");
    }

    private void handleFilterMinInput(long chatId, String text, UserSession session) {
        session.setFilterMinAmount(parseOptionalNumber(chatId, text));
        session.setState(BotState.MANAGER_FILTER_MAX);
        sendMessage(chatId, "Введите сумму до или '-' чтобы пропустить:");
    }

    private void handleFilterMaxInput(long chatId, String text, UserSession session) {
        session.setFilterMaxAmount(parseOptionalNumber(chatId, text));
        session.setState(BotState.MANAGER_FILTER_TYPE);
        sendMessage(chatId, "Выберите тип платежа:\n1 - Аннуитетный\n2 - Дифференцированный\n0 - Все");
    }

    private void handleFilterTypeInput(long chatId, String text, UserSession session) throws Exception {
        String filterType;
        if ("0".equals(text)) {
            filterType = null;
        } else {
            filterType = parsePaymentType(text);
        }

        if ("0".equals(text) || filterType != null) {
            try (Connection conn = DatabaseConnection.getConnection()) {
                List<CreditRequest> filtered = requestDao.findAllWithFilters(
                        conn,
                        session.getFilterMinAmount(),
                        session.getFilterMaxAmount(),
                        filterType
                );
                sendMessage(chatId, Formatter.formatAnalytics(filtered));
            }

            sessions.remove(chatId);
            return;
        }

        sendMessage(chatId, "Введите 0, 1 или 2");
    }

    private UserSession getSession(long chatId) {
        return sessions.computeIfAbsent(chatId, id -> new UserSession());
    }

    private Double parseOptionalNumber(long chatId, String text) {
        if ("-".equals(text)) {
            return null;
        }

        try {
            return Double.parseDouble(text.replaceAll("\\s", ""));
        } catch (Exception e) {
            sendMessage(chatId, "Неверная сумма, пропускаем фильтр");
            return null;
        }
    }

    private String parsePaymentType(String text) {
        return switch (text) {
            case "1" -> "annuity";
            case "2" -> "differentiated";
            default -> null;
        };
    }

    private String buildCalculationResult(UserSession session, String paymentType, List<Payment> payments) {
        return "Результат расчёта:\n\n"
                + "Сумма: " + Formatter.formatMoney(session.getAmount()) + "\n"
                + "Срок: " + session.getTerm() + " мес.\n"
                + "Ставка: " + session.getRate() + "%\n"
                + "Тип: " + ("annuity".equals(paymentType) ? "Аннуитетный" : "Дифференцированный") + "\n\n"
                + Formatter.formatPaymentSchedule(payments);
    }

    private void sendMessage(long chatId, String text) {
        try {
            SendMessage message = new SendMessage();
            message.setChatId(String.valueOf(chatId));
            message.setText(text);
            execute(message);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static final class TelegramUserData {
        private final String username;
        private final String firstName;
        private final String lastName;

        private TelegramUserData(String username, String firstName, String lastName) {
            this.username = username;
            this.firstName = firstName;
            this.lastName = lastName;
        }

        public String username() {
            return username;
        }

        public String firstName() {
            return firstName;
        }

        public String lastName() {
            return lastName;
        }
    }
}
