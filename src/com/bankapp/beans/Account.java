package com.bankapp.beans;

public class Account {

    private Long id;
    private String account_number;
    private String type;
    private Double balance;
    private String status;
    private String created_at;

    // Getters
    public Long getId() {
        return id;
    }

    public String getAccount_number() {
        return account_number;
    }

    public String getType() {
        return type;
    }

    public Double getBalance() {
        return balance;
    }

    public String getStatus() {
        return status;
    }

    public String getCreated_at() {
        return created_at;
    }

    // Setters
    public void setId(Long id) {
        this.id = id;
    }

    public void setAccount_number(String account_number) {
        this.account_number = account_number;
    }

    public void setType(String type) {
        this.type = type;
    }

    public void setBalance(Double balance) {
        this.balance = balance;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setCreated_at(String created_at) {
        this.created_at = created_at;
    }
}
