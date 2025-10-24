package com.bankapp.controllers;

import com.bankapp.dao.AuthSession;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.layout.StackPane;
import com.bankapp.helpers.ViewNavigator;
import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class MainController implements Initializable {

    @FXML
    private StackPane mainContainer;

    @FXML
    private Label lblUsername;

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        ViewNavigator.setMainContainer(mainContainer);

        if (AuthSession.isLoggedIn()) {
            lblUsername.setText(AuthSession.getUsername().toUpperCase());
        }

        try {
            ViewNavigator.loadIntoMain("/com/bankapp/views/AccountsView.fxml");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void onOpenUsers() {
        try {
            ViewNavigator.loadIntoMain("/com/bankapp/views/UsersView.fxml");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void onOpenAccounts() {
        try {
            ViewNavigator.loadIntoMain("/com/bankapp/views/AccountsView.fxml");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void onOpenCustomers() {
        try {
            ViewNavigator.loadIntoMain("/com/bankapp/views/CustomersView.fxml");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void onLogout() {
        try {

            AuthSession.clear();

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/bankapp/views/LoginView.fxml"));
            Scene loginScene = new Scene(loader.load());

            Stage stage = (Stage) mainContainer.getScene().getWindow();
            stage.setScene(loginScene);
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
