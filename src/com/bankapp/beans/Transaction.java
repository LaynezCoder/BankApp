// com/bankapp/beans/Transaction.java
package com.bankapp.beans;

public class Transaction {

    private Long id;
    private String ttype;             // DEPOSITO | RETIRO | TRANSFER_IN | TRANSFER_OUT
    private Double amount;
    private Double balance_after;
    private Long related_account_id;  // puede ser null
    private String description;
    private String created_at;

    public Long getId() {
        return id;
    }

    public String getTtype() {
        return ttype;
    }

    public Double getAmount() {
        return amount;
    }

    public Double getBalance_after() {
        return balance_after;
    }

    public Long getRelated_account_id() {
        return related_account_id;
    }

    public String getDescription() {
        return description;
    }

    public String getCreated_at() {
        return created_at;
    }
}
