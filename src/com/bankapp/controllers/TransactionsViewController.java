// com/bankapp/controllers/TransactionsViewController.java
package com.bankapp.controllers;

import com.bankapp.api.TransactionsApi;
import com.bankapp.beans.Transaction;
import com.bankapp.helpers.ViewNavigator;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;

public class TransactionsViewController {

    @FXML
    private Label lblHeader, lblStatus;
    @FXML
    private TableView<Transaction> tbl;
    @FXML
    private TableColumn<Transaction, Long> colId;
    @FXML
    private TableColumn<Transaction, String> colType;
    @FXML
    private TableColumn<Transaction, Double> colAmount;
    @FXML
    private TableColumn<Transaction, Double> colBalance;
    @FXML
    private TableColumn<Transaction, Long> colRelated;
    @FXML
    private TableColumn<Transaction, String> colDesc;
    @FXML
    private TableColumn<Transaction, String> colCreated;

    private final ObservableList<Transaction> data = FXCollections.observableArrayList();
    private long accountId;
    private String accountNumber;

    @FXML
    public void initialize() {
        lblStatus.setText("");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colType.setCellValueFactory(new PropertyValueFactory<>("ttype"));
        colAmount.setCellValueFactory(new PropertyValueFactory<>("amount"));
        colBalance.setCellValueFactory(new PropertyValueFactory<>("balance_after"));
        colRelated.setCellValueFactory(new PropertyValueFactory<>("related_account_id"));
        colDesc.setCellValueFactory(new PropertyValueFactory<>("description"));
        colCreated.setCellValueFactory(new PropertyValueFactory<>("created_at"));
        tbl.setItems(data);
    }

    public void loadForAccount(long accountId, String accountNumber) {
        this.accountId = accountId;
        this.accountNumber = accountNumber;
        lblHeader.setText("Movimientos de la cuenta " + accountNumber + " (ID " + accountId + ")");
        onRefrescar();
    }

    @FXML
    public void onRefrescar() {
        lblStatus.setText("Cargando...");
        data.clear();
        Task<List<Transaction>> t = new Task<List<Transaction>>() {
            @Override
            protected List<Transaction> call() throws Exception {
                return TransactionsApi.getByAccountId(accountId);
            }

            @Override
            protected void succeeded() {
                data.addAll(getValue());
                lblStatus.setText("Total: " + data.size());
            }

            @Override
            protected void failed() {
                lblStatus.setText(getException() != null ? getException().getMessage() : "Error");
            }
        };
        new Thread(t, "tx-load").start();
    }

    @FXML
    private void onVolver() {
        try {
            com.bankapp.controllers.AccountsViewController c = ViewNavigator.loadIntoMain("/com/bankapp/views/AccountsView.fxml");
            c.onBuscarClienteActual(customerId);
        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "No se pudo volver a AccountsView:\n" + e.getMessage()).showAndWait();
        }
    }

    private long customerId;

    public void setCustomerContext(long customerId) {
        this.customerId = customerId;
    }

}
