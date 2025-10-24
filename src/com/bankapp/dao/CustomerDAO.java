/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.bankapp.dao;

import com.bankapp.beans.Customer;
import com.bankapp.database.DatabaseConnection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 *
 * @author Laynecito
 */
public class CustomerDAO {

    public static ArrayList getCustomers() throws SQLException {
        ArrayList<Customer> list = new ArrayList();

        String sql = "SELECT * FROM customers;";
        PreparedStatement preparedStatement = DatabaseConnection.getInstance().getConnection().prepareStatement(sql);

        ResultSet resultSet = preparedStatement.executeQuery();

        while (resultSet.next()) {
//            Customer customer = new Customer();
//            customer.setId(resultSet.getLong("id"));
//            customer.setDpi(resultSet.getString("dpi"));
//            customer.setFirstName(resultSet.getString("first_name"));
//            list.add(customer);
        }

        for (Customer customer : list) {
//            System.out.println(customer.getFirstName());
        }

        return list;
    }
}
