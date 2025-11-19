package com.horseracing.domain;

import java.math.BigDecimal;

public class User {
    private final String name;
    private BigDecimal balance;

    public User(String name, BigDecimal balance) {
        this.name = name;
        this.balance = balance;
    }

    public String getName() { return name; }
    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }

    public void credit(BigDecimal amount) { this.balance = this.balance.add(amount); }
    public void debit(BigDecimal amount) { this.balance = this.balance.subtract(amount); }
}