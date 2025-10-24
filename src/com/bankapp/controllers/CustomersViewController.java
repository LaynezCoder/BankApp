// com/bankapp/controllers/CustomersViewController.java
package com.bankapp.controllers;

import com.bankapp.api.AccountsApi;
import com.bankapp.api.CustomersApi;
import com.bankapp.beans.Customer;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.GridPane;

import java.util.List;
import java.util.Map;
import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleStringProperty;

public class CustomersViewController {

    @FXML
    private TableView<Customer> table;

    @FXML
    private TableColumn<Customer, Number> colId;
    @FXML
    private TableColumn<Customer, String> colDpi;
    @FXML
    private TableColumn<Customer, String> colFirst;
    @FXML
    private TableColumn<Customer, String> colLast;
    @FXML
    private TableColumn<Customer, String> colGender;
    @FXML
    private TableColumn<Customer, String> colBirth;
    @FXML
    private TableColumn<Customer, String> colPhone;
    @FXML
    private TableColumn<Customer, String> colEmail;
    @FXML
    private TableColumn<Customer, String> colAddress;
    @FXML
    private TableColumn<Customer, String> colOccupation;
    @FXML
    private TableColumn<Customer, String> colIncome;
    @FXML
    private TableColumn<Customer, String> colMarital;
    @FXML
    private TableColumn<Customer, String> colCreated;

    @FXML
    private TextField txtSearch;

    private final ObservableList<Customer> data = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(c -> new SimpleLongProperty(c.getValue().getId()));
        colDpi.setCellValueFactory(c -> new SimpleStringProperty(nz(c.getValue().getDpi())));
        colFirst.setCellValueFactory(c -> new SimpleStringProperty(nz(c.getValue().getFirst_name())));
        colLast.setCellValueFactory(c -> new SimpleStringProperty(nz(c.getValue().getLast_name())));
        colGender.setCellValueFactory(c -> new SimpleStringProperty(nz(c.getValue().getGender())));
        colBirth.setCellValueFactory(c -> new SimpleStringProperty(nz(c.getValue().getBirth_date())));
        colPhone.setCellValueFactory(c -> new SimpleStringProperty(nz(c.getValue().getPhone())));
        colEmail.setCellValueFactory(c -> new SimpleStringProperty(nz(c.getValue().getEmail())));
        colAddress.setCellValueFactory(c -> new SimpleStringProperty(nz(c.getValue().getAddress())));
        colOccupation.setCellValueFactory(c -> new SimpleStringProperty(nz(c.getValue().getOccupation())));
        colIncome.setCellValueFactory(c -> {
            Double val = c.getValue().getIncome();
            return new SimpleStringProperty(val == null ? "" : String.format("Q %.2f", val));
        });
        colMarital.setCellValueFactory(c -> new SimpleStringProperty(nz(c.getValue().getMarital_status())));
        colCreated.setCellValueFactory(c -> new SimpleStringProperty(nz(c.getValue().getCreated_at())));
        table.setItems(data);

        // --- ContextMenu: construir UNA sola vez ---
        ContextMenu menu = new ContextMenu();

        MenuItem miEdit = new MenuItem("Editar");
        miEdit.setOnAction(e -> {
            Customer sel = table.getSelectionModel().getSelectedItem();
            if (sel != null) {
                showDialog(sel);
            }
        });

        MenuItem miDelete = new MenuItem("Eliminar");
        miDelete.setOnAction(e -> {
            Customer sel = table.getSelectionModel().getSelectedItem();
            if (sel != null) {
                onDelete(sel);
            }
        });

        MenuItem miNewAccount = new MenuItem("Nueva cuenta…");
        miNewAccount.setOnAction(e -> {
            Customer sel = table.getSelectionModel().getSelectedItem();
            if (sel != null) {
                onCreateAccountFor(sel);
            }
        });

        menu.getItems().setAll(miEdit, miDelete, new SeparatorMenuItem(), miNewAccount);

        // Mostrar el menú con click derecho
        table.setRowFactory(tv -> {
            TableRow<Customer> row = new TableRow<>();
            row.setOnMouseClicked(evt -> {
                if (!row.isEmpty() && evt.getButton() == MouseButton.SECONDARY) {
                    table.getSelectionModel().select(row.getItem());
                    menu.show(row, evt.getScreenX(), evt.getScreenY());
                } else {
                    menu.hide();
                }
            });
            return row;
        });

        load(null);
    }

    @FXML
    public void onSearch() {
        load(txtSearch.getText());
    }

    @FXML
    public void onRefresh() {
        txtSearch.clear();
        load(null);
    }

    @FXML
    public void onNewCustomer() {
        showDialog(null);
    }

    private void load(String q) {
        try {
            List<Customer> list = CustomersApi.list(q);
            data.setAll(list);
        } catch (Exception e) {
            error("Error al cargar: " + e.getMessage());
        }
    }

    private void showDialog(Customer editing) {
        Dialog<ButtonType> dlg = new Dialog<>();
        dlg.setTitle(editing == null ? "Nuevo cliente" : "Editar cliente");
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField dpi = new TextField();
        dpi.setPromptText("DPI*");
        TextField first = new TextField();
        first.setPromptText("Nombre*");
        TextField last = new TextField();
        last.setPromptText("Apellido*");
        ComboBox<String> gender = new ComboBox<>();
        gender.getItems().addAll("M", "F", "OTRO");
        TextField birth = new TextField();
        birth.setPromptText("YYYY-MM-DD");
        TextField phone = new TextField();
        phone.setPromptText("Teléfono");
        TextField email = new TextField();
        email.setPromptText("Email");
        TextField address = new TextField();
        address.setPromptText("Dirección");
        TextField occupation = new TextField();
        occupation.setPromptText("Ocupación");
        TextField income = new TextField();
        income.setPromptText("Ingreso (opcional)");
        ComboBox<String> marital = new ComboBox<>();
        marital.getItems().addAll("SOLTERO", "CASADO", "DIVORCIADO", "VIUDO");

        if (editing != null) {
            dpi.setText(editing.getDpi());
            first.setText(editing.getFirst_name());
            last.setText(editing.getLast_name());
            if (editing.getGender() != null) {
                gender.getSelectionModel().select(editing.getGender());
            }
            if (editing.getBirth_date() != null) {
                birth.setText(trimDateToYMD(editing.getBirth_date()));
            }
            phone.setText(nz(editing.getPhone()));
            email.setText(nz(editing.getEmail()));
            address.setText(nz(editing.getAddress()));
            occupation.setText(nz(editing.getOccupation()));
            if (editing.getIncome() != null) {
                income.setText(String.valueOf(editing.getIncome()));
            }
            if (editing.getMarital_status() != null) {
                marital.getSelectionModel().select(editing.getMarital_status());
            }
        }

        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(8);
        grid.setPadding(new Insets(10, 10, 10, 10));
        int r = 0;
        grid.addRow(r++, new Label("DPI*:"), dpi);
        grid.addRow(r++, new Label("Nombre*:"), first);
        grid.addRow(r++, new Label("Apellido*:"), last);
        grid.addRow(r++, new Label("Género:"), gender);
        grid.addRow(r++, new Label("Nacimiento:"), birth);
        grid.addRow(r++, new Label("Teléfono:"), phone);
        grid.addRow(r++, new Label("Email:"), email);
        grid.addRow(r++, new Label("Dirección:"), address);
        grid.addRow(r++, new Label("Ocupación:"), occupation);
        grid.addRow(r++, new Label("Ingreso:"), income);
        grid.addRow(r++, new Label("Estado civil:"), marital);

        dlg.getDialogPane().setContent(grid);

        dlg.setResultConverter(bt -> {
            if (bt == ButtonType.OK) {
                String sDpi = t(dpi.getText()), sFirst = t(first.getText()), sLast = t(last.getText());
                if (sDpi.isEmpty() || sFirst.isEmpty() || sLast.isEmpty()) {
                    error("DPI, Nombre y Apellido son obligatorios.");
                    return null;
                }

                String sGender = gender.getSelectionModel().getSelectedItem();

                String sBirth = t(birth.getText());
                sBirth = sBirth.isEmpty() ? null : trimDateToYMD(sBirth); // <-- único manejo

                String sPhone = n(t(phone.getText()));
                String sEmail = n(t(email.getText()));
                String sAddr = n(t(address.getText()));
                String sOcc = n(t(occupation.getText()));

                Double dIncome = null;
                try {
                    String i = t(income.getText());
                    if (!i.isEmpty()) {
                        dIncome = Double.parseDouble(i);
                    }
                } catch (Exception ignore) {
                }

                String sMarital = marital.getSelectionModel().getSelectedItem();

                Map<String, Object> payload = CustomersApi.data(
                        sDpi, sFirst, sLast, sGender, sBirth, sPhone, sEmail, sAddr, sOcc, dIncome, sMarital
                );

                try {
                    if (editing == null) {
                        CustomersApi.create(payload);
                    } else {
                        CustomersApi.update(editing.getId(), payload);
                    }

                    info(editing == null ? "Cliente creado." : "Cliente actualizado.");
                    load(txtSearch.getText());
                } catch (Exception ex) {
                    error("Error: " + ex.getMessage());
                }
            }
            return null;
        });

        dlg.showAndWait();
    }

    private void onDelete(Customer c) {
        if (!confirm("¿Eliminar cliente " + c.getFirst_name() + " " + c.getLast_name() + "?")) {
            return;
        }
        try {
            CustomersApi.delete(c.getId());
            info("Cliente eliminado.");
            load(txtSearch.getText());
        } catch (Exception e) {
            error("Error al eliminar: " + e.getMessage());
        }
    }

    /* utils */
    private String nz(String s) {
        return s == null ? "" : s;
    }

    private String t(String s) {
        return s == null ? "" : s.trim();
    }

    private String n(String s) {
        return (s == null || s.trim().isEmpty()) ? null : s.trim();
    }

    private void error(String m) {
        new Alert(Alert.AlertType.ERROR, m, ButtonType.OK).showAndWait();
    }

    private void info(String m) {
        new Alert(Alert.AlertType.INFORMATION, m, ButtonType.OK).showAndWait();
    }

    private boolean confirm(String m) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, m, ButtonType.OK, ButtonType.CANCEL);
        a.setHeaderText(null);
        return a.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    private String trimDateToYMD(String s) {
        if (s == null || s.trim().isEmpty()) {
            return null;
        }
        s = s.trim();
        int t = s.indexOf('T');
        if (t > 0) {
            return s.substring(0, t);
        }
        if (s.matches("\\d{4}-\\d{2}-\\d{2}")) {
            return s;
        }

        if (s.length() >= 10 && s.substring(0, 10).matches("\\d{4}-\\d{2}-\\d{2}")) {
            return s.substring(0, 10);
        }
        return null; // formato inválido
    }

    private void onCreateAccountFor(Customer c) {
        Dialog<ButtonType> dlg = new Dialog<>();
        dlg.setTitle("Nueva cuenta para " + c.getFirst_name() + " " + c.getLast_name());
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        ComboBox<String> cbTipo = new ComboBox<>();
        cbTipo.getItems().addAll("AHORRO", "CORRIENTE");
        cbTipo.getSelectionModel().selectFirst();

        ComboBox<String> cbMoneda = new ComboBox<>();
        cbMoneda.getItems().addAll("GTQ", "USD");
        cbMoneda.getSelectionModel().select("GTQ");

        TextField txtInicial = new TextField("0.00");
        txtInicial.setPromptText("Depósito inicial (opcional)");

        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(8);
        grid.setPadding(new Insets(10));
        int r = 0;
        grid.addRow(r++, new Label("Cliente:"), new Label(c.getFirst_name() + " " + c.getLast_name() + " (ID " + c.getId() + ")"));
        grid.addRow(r++, new Label("Tipo:"), cbTipo);
        grid.addRow(r++, new Label("Moneda:"), cbMoneda);
        grid.addRow(r++, new Label("Depósito inicial:"), txtInicial);

        dlg.getDialogPane().setContent(grid);

        dlg.setResultConverter(bt -> {
            if (bt == ButtonType.OK) {
                String tipo = cbTipo.getSelectionModel().getSelectedItem();
                String moneda = cbMoneda.getSelectionModel().getSelectedItem();

                Double inicial = null;
                String s = t(txtInicial.getText());
                if (!s.isEmpty()) {
                    try {
                        inicial = Double.parseDouble(s);
                        if (inicial < 0) {
                            error("El depósito inicial no puede ser negativo.");
                            return null;
                        }
                    } catch (NumberFormatException ex) {
                        error("Monto inválido.");
                        return null;
                    }
                }

                try {
                    Map<String, Object> payload = AccountsApi.data(c.getId(), tipo, moneda, inicial);
                    AccountsApi.create(payload); // deja que el backend asigne el número de cuenta
                    info("Cuenta creada correctamente.");
                } catch (Exception ex) {
                    error("Error al crear la cuenta: " + ex.getMessage());
                }
            }
            return null;
        });

        dlg.showAndWait();
    }

}
