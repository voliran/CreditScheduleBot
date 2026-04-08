package org.example.db.dao;

import org.example.db.model.CreditRequest;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class CreditRequestDao {

    public void saveRequest(
            Connection conn,
            long telegramId,
            String username,
            String firstName,
            String lastName,
            BigDecimal amount,
            int termMonths,
            BigDecimal interestRate,
            String paymentType
    ) throws SQLException {
        int userId = getOrCreateUserId(conn, telegramId, username, firstName, lastName);
        CreditRequest request = new CreditRequest(userId, amount, termMonths, interestRate, paymentType);
        save(conn, request);
    }

    public List<CreditRequest> findHistoryByTelegramId(Connection conn, long telegramId) throws SQLException {
        Integer userId = findUserIdByTelegramId(conn, telegramId);
        if (userId == null) {
            return new ArrayList<>();
        }

        return findByUserId(conn, userId);
    }

    private void save(Connection conn, CreditRequest request) throws SQLException {
        String sql = "INSERT INTO bot.credit_requests (user_id, amount, term_months, interest_rate, payment_type) VALUES (?, ?, ?, ?, ?) RETURNING id";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, request.getUserId());
            stmt.setBigDecimal(2, request.getAmount());
            stmt.setInt(3, request.getTermMonths());
            stmt.setBigDecimal(4, request.getInterestRate());
            stmt.setString(5, request.getPaymentType());
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                request.setId(rs.getInt("id"));
                rs.getInt("id");
                return;
            }
        }
        throw new SQLException("Не удалось сохранить запрос");
    }

    private List<CreditRequest> findByUserId(Connection conn, int userId) throws SQLException {
        List<CreditRequest> requests = new ArrayList<>();
        String sql = "SELECT id, user_id, amount, term_months, interest_rate, payment_type, created_at FROM bot.credit_requests WHERE user_id = ? ORDER BY created_at DESC";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                CreditRequest req = new CreditRequest(
                        rs.getInt("user_id"),
                        rs.getBigDecimal("amount"),
                        rs.getInt("term_months"),
                        rs.getBigDecimal("interest_rate"),
                        rs.getString("payment_type")
                );
                req.setId(rs.getInt("id"));
                req.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                requests.add(req);
            }
        }
        return requests;
    }

    public List<CreditRequest> findAll(Connection conn) throws SQLException {
        List<CreditRequest> requests = new ArrayList<>();
        String sql = "SELECT id, user_id, amount, term_months, interest_rate, payment_type, created_at FROM bot.credit_requests ORDER BY created_at DESC";

        try (Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                CreditRequest req = new CreditRequest(
                        rs.getInt("user_id"),
                        rs.getBigDecimal("amount"),
                        rs.getInt("term_months"),
                        rs.getBigDecimal("interest_rate"),
                        rs.getString("payment_type")
                );
                req.setId(rs.getInt("id"));
                req.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                requests.add(req);
            }
        }
        return requests;
    }

    public List<CreditRequest> findAllWithFilters(Connection conn, Double minAmount, Double maxAmount, String paymentType) throws SQLException {
        List<CreditRequest> requests = new ArrayList<>();

        StringBuilder sql = new StringBuilder("SELECT id, user_id, amount, term_months, interest_rate, payment_type, created_at FROM bot.credit_requests WHERE 1=1");

        List<Object> params = new ArrayList<>();

        if (minAmount != null) {
            sql.append(" AND amount >= ?");
            params.add(minAmount);
        }
        if (maxAmount != null) {
            sql.append(" AND amount <= ?");
            params.add(maxAmount);
        }
        if (paymentType != null && !paymentType.equals("all")) {
            sql.append(" AND payment_type = ?");
            params.add(paymentType);
        }
        sql.append(" ORDER BY created_at DESC");

        try (PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                CreditRequest req = new CreditRequest(
                        rs.getInt("user_id"),
                        rs.getBigDecimal("amount"),
                        rs.getInt("term_months"),
                        rs.getBigDecimal("interest_rate"),
                        rs.getString("payment_type")
                );
                req.setId(rs.getInt("id"));
                req.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                requests.add(req);
            }
        }
        return requests;
    }

    private Integer findUserIdByTelegramId(Connection conn, long telegramId) throws SQLException {
        String sql = "SELECT id FROM bot.users WHERE telegram_id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, telegramId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("id");
            }
        }

        return null;
    }

    private int getOrCreateUserId(
            Connection conn,
            long telegramId,
            String username,
            String firstName,
            String lastName
    ) throws SQLException {
        Integer userId = findUserIdByTelegramId(conn, telegramId);
        if (userId != null) {
            updateUser(conn, telegramId, username, firstName, lastName);
            return userId;
        }

        String sql = "INSERT INTO bot.users (telegram_id, username, first_name, last_name) VALUES (?, ?, ?, ?) RETURNING id";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, telegramId);
            stmt.setString(2, username);
            stmt.setString(3, firstName);
            stmt.setString(4, lastName);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("id");
            }
        }

        throw new SQLException("Не удалось создать пользователя");
    }

    private void updateUser(
            Connection conn,
            long telegramId,
            String username,
            String firstName,
            String lastName
    ) throws SQLException {
        String sql = "UPDATE bot.users SET username = ?, first_name = ?, last_name = ? WHERE telegram_id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setString(2, firstName);
            stmt.setString(3, lastName);
            stmt.setLong(4, telegramId);
            stmt.executeUpdate();
        }
    }
}
