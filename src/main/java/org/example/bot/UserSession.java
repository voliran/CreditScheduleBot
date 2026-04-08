package org.example.bot;

import java.math.BigDecimal;

public class UserSession {
    private BotState state = BotState.NONE;
    private BigDecimal amount;
    private Integer term;
    private BigDecimal rate;
    private Double filterMinAmount;
    private Double filterMaxAmount;

    public BotState getState() {
        return state;
    }

    public void setState(BotState state) {
        this.state = state;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public Integer getTerm() {
        return term;
    }

    public void setTerm(Integer term) {
        this.term = term;
    }

    public BigDecimal getRate() {
        return rate;
    }

    public void setRate(BigDecimal rate) {
        this.rate = rate;
    }

    public Double getFilterMinAmount() {
        return filterMinAmount;
    }

    public void setFilterMinAmount(Double filterMinAmount) {
        this.filterMinAmount = filterMinAmount;
    }

    public Double getFilterMaxAmount() {
        return filterMaxAmount;
    }

    public void setFilterMaxAmount(Double filterMaxAmount) {
        this.filterMaxAmount = filterMaxAmount;
    }

    public void clear() {
        state = BotState.NONE;
        amount = null;
        term = null;
        rate = null;
        filterMinAmount = null;
        filterMaxAmount = null;
    }
}
