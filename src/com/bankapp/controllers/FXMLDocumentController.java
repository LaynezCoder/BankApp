package com.bankapp.controllers;

/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
import com.bankapp.beans.Customer;
import com.bankapp.dao.CustomerDAO;
import java.net.URL;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

/**
 *
 * @author Laynecito
 */
public class FXMLDocumentController implements Initializable {

    @FXML
    private TableColumn<Customer, String> colDPI;

    @FXML
    private TableColumn<Customer, Long> colId;

    @FXML
    private TableColumn<Customer, String> colNombre;

    @FXML
    private TableView<Customer> tablaCLientes;

    private ObservableList<Customer> listCistomer;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        loadTable();
    }

    @FXML
    private void cargarColumnas() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colDPI.setCellValueFactory(new PropertyValueFactory<>("dpi"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("firstName"));
    }

    private void loadTable() {
        cargarColumnas();

        ArrayList<Customer> list = null;

        try {
            list = CustomerDAO.getCustomers();
        } catch (SQLException ex) {
            Logger.getLogger(FXMLDocumentController.class.getName()).log(Level.SEVERE, null, ex);
        }

        listCistomer = FXCollections.observableArrayList(list);
        tablaCLientes.setItems(listCistomer);

    }
}
