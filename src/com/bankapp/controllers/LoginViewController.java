package com.bankapp.controllers;

import com.bankapp.dao.AuthApi;
import com.bankapp.dao.AuthSession;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class LoginViewController {

    @FXML
    private TextField txtUsername;
    @FXML
    private PasswordField txtPassword;
    @FXML
    private Button btnLogin;
    @FXML
    private Label lblError;

    @FXML
    public void initialize() {
        if (lblError != null) {
            lblError.setText("");
        }
    }

    @FXML
    private void onLogin(ActionEvent e) {
        lblError.setText("");
        String u = txtUsername.getText() == null ? "" : txtUsername.getText().trim();
        String p = txtPassword.getText() == null ? "" : txtPassword.getText();

        if (u.isEmpty() || p.isEmpty()) {
            lblError.setText("Usuario y contraseña son obligatorios.");
            return;
        }

        btnLogin.setDisable(true);

        Task<Boolean> task = new Task<Boolean>() {
            @Override
            protected Boolean call() throws Exception {
                return AuthApi.loginStaff(u, p);
            }

            @Override
            protected void succeeded() {
                try {
                    btnLogin.setDisable(false);
                    System.out.println("LOG!");

                    Parent root = FXMLLoader.load(getClass().getResource("/com/bankapp/views/MainView.fxml"));

                    Scene scene = new Scene(root);

                    Stage stage = new Stage();
                    stage.setScene(scene);
                    stage.show();

                    Stage currentStage = (Stage) ((Node) e.getSource()).getScene().getWindow();
                    currentStage.close();
                } catch (IOException ex) {
                    Logger.getLogger(LoginViewController.class.getName()).log(Level.SEVERE, null, ex);
                }
            }

            @Override
            protected void failed() {
                btnLogin.setDisable(false);
                AuthSession.clear();
                Throwable ex = getException();
                lblError.setText(ex != null ? ex.getMessage() : "Error al iniciar sesión.");
            }
        };
        new Thread(task, "login-thread").start();
    }
}
