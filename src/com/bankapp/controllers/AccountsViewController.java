package com.bankapp.controllers;

import com.bankapp.api.AccountsApi;
import com.bankapp.beans.Account;
import com.bankapp.helpers.ViewNavigator;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;
import java.util.Optional;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class AccountsViewController {

    @FXML
    private TextField txtCustomerId;
    @FXML
    private Label lblStatus;

    @FXML
    private TableView<Account> tblAccounts;
    @FXML
    private TableColumn<Account, Long> colId;
    @FXML
    private TableColumn<Account, String> colNumber;
    @FXML
    private TableColumn<Account, String> colType;
    @FXML
    private TableColumn<Account, Double> colBalance;
    @FXML
    private TableColumn<Account, String> colStatus;
    @FXML
    private TableColumn<Account, String> colCreatedAt;

    @FXML
    private Button btnMovs, btnDep, btnRet, btnTrf;

    private final ObservableList<Account> data = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        lblStatus.setText("");

        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNumber.setCellValueFactory(new PropertyValueFactory<>("account_number"));
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colBalance.setCellValueFactory(new PropertyValueFactory<>("balance"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colCreatedAt.setCellValueFactory(new PropertyValueFactory<>("created_at"));

        tblAccounts.setItems(data);

        tblAccounts.getSelectionModel().selectedItemProperty().addListener((obs, a, b) -> {
            boolean has = b != null;
            btnMovs.setDisable(!has);
            btnDep.setDisable(!has);
            btnRet.setDisable(!has);
            btnTrf.setDisable(!has);
        });
    }

    public void onBuscarClienteActual(long customerId) {
        if (customerId <= 0) {
            return;
        }
        txtCustomerId.setText(String.valueOf(customerId));
        cargarCuentas(customerId);   // ya tienes este método
    }

    @FXML
    private void onBuscar() {
        lblStatus.setText("");
        String txt = txtCustomerId.getText() == null ? "" : txtCustomerId.getText().trim();
        if (txt.isEmpty()) {
            lblStatus.setText("Ingresa Customer ID.");
            return;
        }

        long customerId;
        try {
            customerId = Long.parseLong(txt);
        } catch (NumberFormatException e) {
            lblStatus.setText("Customer ID inválido.");
            return;
        }

        cargarCuentas(customerId);
    }

    @FXML
    private void onRefrescar() {
        onBuscar();
    }

    private void cargarCuentas(long customerId) {
        lblStatus.setText("Cargando...");
        data.clear();
        Task<List<Account>> task = new Task<List<Account>>() {
            @Override
            protected List<Account> call() throws Exception {
                return AccountsApi.getAccountsByCustomerId(customerId);
            }

            @Override
            protected void succeeded() {
                data.addAll(getValue());
                lblStatus.setText("Listo: " + data.size() + " cuentas");
            }

            @Override
            protected void failed() {
                lblStatus.setText(getException() != null ? getException().getMessage() : "Error");
            }
        };
        new Thread(task, "fetch-accounts").start();
    }

    @FXML
    private void onVerMovimientos() {
        Account a = tblAccounts.getSelectionModel().getSelectedItem();
        if (a == null) {
            return;
        }

        // Tomar el customerId que estás usando en esta vista
        long customerIdActual;
        try {
            customerIdActual = Long.parseLong(
                    txtCustomerId.getText() == null ? "" : txtCustomerId.getText().trim()
            );
        } catch (NumberFormatException ex) {
            new Alert(Alert.AlertType.WARNING, "Customer ID inválido.").showAndWait();
            return;
        }

        try {
            // Cargar TransactionsView en el mismo contenedor
            com.bankapp.controllers.TransactionsViewController c = ViewNavigator.loadIntoMain("/com/bankapp/views/TransactionsView.fxml");

            // Pasar datos necesarios
            c.setCustomerContext(customerIdActual);              // <<<<<< clave para poder volver
            c.loadForAccount(a.getId(), a.getAccount_number());  // ya lo tenías

        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR, "No se pudo abrir movimientos:\n" + ex.getMessage()).showAndWait();
        }
    }

    @FXML
    private void onDepositar() {
        Account a = tblAccounts.getSelectionModel().getSelectedItem();
        if (a == null) {
            return;
        }

        TextInputDialog d1 = new TextInputDialog();
        d1.setHeaderText("Depósito a la cuenta " + a.getAccount_number());
        d1.setContentText("Monto:");
        Optional<String> res = d1.showAndWait();
        if (!res.isPresent()) {
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(res.get());
        } catch (Exception e) {
            new Alert(Alert.AlertType.WARNING, "Monto inválido").showAndWait();
            return;
        }
        String desc = "Depósito";

        ejecutarAsync("Depositando...", () -> {
            double newBal = AccountsApi.deposit(a.getId(), amount, desc);
            a.setBalance(newBal);               // tu bean tiene setter
            tblAccounts.refresh();
            return "Nuevo saldo: " + String.format("%.2f", newBal);
        });
    }

    @FXML
    private void onRetirar() {
        Account a = tblAccounts.getSelectionModel().getSelectedItem();
        if (a == null) {
            return;
        }

        TextInputDialog d1 = new TextInputDialog();
        d1.setHeaderText("Retiro de la cuenta " + a.getAccount_number());
        d1.setContentText("Monto:");
        Optional<String> res = d1.showAndWait();
        if (!res.isPresent()) {
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(res.get());
        } catch (Exception e) {
            new Alert(Alert.AlertType.WARNING, "Monto inválido").showAndWait();
            return;
        }
        String desc = "Retiro";

        ejecutarAsync("Retirando...", () -> {
            double newBal = AccountsApi.withdraw(a.getId(), amount, desc);
            a.setBalance(newBal);
            tblAccounts.refresh();
            return "Nuevo saldo: " + String.format("%.2f", newBal);
        });
    }

    @FXML
    private void onTransferir() {
        Account from = tblAccounts.getSelectionModel().getSelectedItem();
        if (from == null) {
            return;
        }

        TextInputDialog dAcc = new TextInputDialog();
        dAcc.setHeaderText("Transferencia desde " + from.getAccount_number());
        dAcc.setContentText("ID de cuenta destino:");
        Optional<String> oAcc = dAcc.showAndWait();
        if (!oAcc.isPresent()) {
            return;
        }

        long toId;
        try {
            toId = Long.parseLong(oAcc.get());
        } catch (Exception e) {
            new Alert(Alert.AlertType.WARNING, "ID de cuenta destino inválido").showAndWait();
            return;
        }

        TextInputDialog dAmt = new TextInputDialog();
        dAmt.setHeaderText("Transferencia a " + toId);
        dAmt.setContentText("Monto:");
        Optional<String> oAmt = dAmt.showAndWait();
        if (!oAmt.isPresent()) {
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(oAmt.get());
        } catch (Exception e) {
            new Alert(Alert.AlertType.WARNING, "Monto inválido").showAndWait();
            return;
        }

        ejecutarAsync("Transfiriendo...", () -> {
            AccountsApi.FromTo r = AccountsApi.transfer(from.getId(), toId, amount, "Transferencia desde JavaFX");
            from.setBalance(r.fromBalance);
            tblAccounts.refresh();
            return "Hecho. Saldo origen: " + String.format("%.2f", r.fromBalance);
        });
    }

    /**
     * Pequeño helper para ejecutar en background y mostrar un Alert con el
     * resultado.
     */
    private void ejecutarAsync(String title, java.util.concurrent.Callable<String> job) {
        lblStatus.setText(title);
        javafx.concurrent.Task<String> t = new javafx.concurrent.Task<String>() {
            @Override
            protected String call() throws Exception {
                return job.call();
            }

            @Override
            protected void succeeded() {
                lblStatus.setText(getValue());
                new Alert(Alert.AlertType.INFORMATION, getValue()).showAndWait();
            }

            @Override
            protected void failed() {
                lblStatus.setText("Error");
                new Alert(Alert.AlertType.ERROR, (getException() != null ? getException().getMessage() : "Error")).showAndWait();
            }
        };
        new Thread(t, "job").start();
    }

}
