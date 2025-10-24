package com.bankapp.controllers;

import com.bankapp.api.UsersApi;
import com.bankapp.beans.User;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.GridPane;
import javafx.geometry.Insets;

import java.util.List;

public class UsersViewController {

    @FXML
    private TableView<User> tableUsers;
    @FXML
    private TableColumn<User, Number> colId;
    @FXML
    private TableColumn<User, String> colUsername;
    @FXML
    private TableColumn<User, String> colRole;
    @FXML
    private TableColumn<User, String> colCreated;

    @FXML
    private TextField txtSearch;

    private final ObservableList<User> users = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // columnas
        colId.setCellValueFactory(c -> new javafx.beans.property.SimpleLongProperty(c.getValue().getId()));
        colUsername.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getUsername()));
        colRole.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getRole()));
        colCreated.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getCreated_at()));

        tableUsers.setItems(users);

        // ContextMenu en tabla (clic derecho)
        ContextMenu menu = new ContextMenu();
        MenuItem miEdit = new MenuItem("Editar");
        MenuItem miChangePass = new MenuItem("Cambiar password");
        MenuItem miDelete = new MenuItem("Eliminar");

        miEdit.setOnAction(e -> {
            User sel = tableUsers.getSelectionModel().getSelectedItem();
            if (sel == null) {
                error("Selecciona un usuario.");
                return;
            }
            showUserDialog(DialogMode.EDIT, sel);
        });

        miChangePass.setOnAction(e -> {
            User sel = tableUsers.getSelectionModel().getSelectedItem();
            if (sel == null) {
                error("Selecciona un usuario.");
                return;
            }
            showChangePasswordDialog(sel);
        });

        miDelete.setOnAction(e -> {
            User sel = tableUsers.getSelectionModel().getSelectedItem();
            if (sel == null) {
                error("Selecciona un usuario.");
                return;
            }
            onDelete(sel);
        });

        menu.getItems().addAll(miEdit, miChangePass, miDelete);

        tableUsers.setRowFactory(tv -> {
            TableRow<User> row = new TableRow<>();
            row.setOnMouseClicked(evt -> {
                if (!row.isEmpty() && evt.getButton() == MouseButton.SECONDARY) {
                    tableUsers.getSelectionModel().select(row.getItem());
                    menu.show(row, evt.getScreenX(), evt.getScreenY());
                } else {
                    menu.hide();
                }
            });
            return row;
        });

        load(null);
    }

    /* ===== Acciones de la barra superior ===== */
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
    public void onNewUser() {
        showUserDialog(DialogMode.CREATE, null);
    }

    /* ===== Diálogos ===== */
    private enum DialogMode {
        CREATE, EDIT
    }

    private void showUserDialog(DialogMode mode, User user) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(mode == DialogMode.CREATE ? "Nuevo usuario" : "Editar usuario");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        // Formulario simple
        TextField txtUsername = new TextField();
        txtUsername.setPromptText("Username");

        PasswordField txtPassword = new PasswordField();
        txtPassword.setPromptText(mode == DialogMode.CREATE ? "Password (requerido)" : "Password (opcional)");

        ComboBox<String> cbRole = new ComboBox<>();
        cbRole.getItems().addAll("CAJERO", "ADMIN");
        cbRole.getSelectionModel().select("CAJERO");

        if (mode == DialogMode.EDIT && user != null) {
            txtUsername.setText(user.getUsername());
            cbRole.getSelectionModel().select(user.getRole());
        }

        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(8);
        grid.setPadding(new Insets(10, 10, 10, 10));
        grid.addRow(0, new Label("Username:"), txtUsername);
        grid.addRow(1, new Label("Password:"), txtPassword);
        grid.addRow(2, new Label("Rol:"), cbRole);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(bt -> {
            if (bt == ButtonType.OK) {
                try {
                    String username = val(txtUsername.getText());
                    String role = val(cbRole.getSelectionModel().getSelectedItem());
                    String pass = txtPassword.getText() == null ? "" : txtPassword.getText().trim();

                    if (mode == DialogMode.CREATE) {
                        if (username.isEmpty() || pass.isEmpty()) {
                            error("Username y Password son requeridos.");
                            return null;
                        }
                        UsersApi.create(username, pass, role);
                        info("Usuario creado.");
                    } else {
                       
                        if (username.isEmpty()) {
                            error("Username requerido.");
                            return null;
                        }
                        UsersApi.update(user.getId(), username, role);
                        if (!pass.isEmpty()) {
                            UsersApi.changePassword(user.getId(), pass);
                        }
                        info("Usuario actualizado.");
                    }
                    load(txtSearch.getText());
                } catch (Exception ex) {
                    error("Error: " + ex.getMessage());
                }
            }
            return null;
        });

        dialog.showAndWait();
    }

    private void showChangePasswordDialog(User user) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Cambiar password");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        PasswordField pf = new PasswordField();
        pf.setPromptText("Nuevo password");

        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(8);
        grid.setPadding(new Insets(10, 10, 10, 10));
        grid.addRow(0, new Label("Usuario:"), new Label(user.getUsername()));
        grid.addRow(1, new Label("Nuevo password:"), pf);
        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(bt -> {
            if (bt == ButtonType.OK) {
                String np = pf.getText() == null ? "" : pf.getText().trim();
                if (np.isEmpty()) {
                    error("Escribe el nuevo password.");
                    return null;
                }
                try {
                    UsersApi.changePassword(user.getId(), np);
                    info("Password actualizado.");
                } catch (Exception e) {
                    error("Error: " + e.getMessage());
                }
            }
            return null;
        });

        dialog.showAndWait();
    }

    /* ===== Eliminar ===== */
    private void onDelete(User sel) {
        if (!confirm("¿Eliminar usuario \"" + sel.getUsername() + "\"?")) {
            return;
        }
        try {
            UsersApi.delete(sel.getId());
            info("Usuario eliminado.");
            load(txtSearch.getText());
        } catch (Exception e) {
            error("Error al eliminar:\n" + e.getMessage());
        }
    }

    /* ===== Util ===== */
    private void load(String q) {
        try {
            List<User> data = UsersApi.list(q);
            users.setAll(data);
        } catch (Exception e) {
            error("Error al cargar usuarios:\n" + e.getMessage());
        }
    }

    private String val(String s) {
        return s == null ? "" : s.trim();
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
}
