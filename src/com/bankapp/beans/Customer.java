// com/bankapp/beans/Customer.java
package com.bankapp.beans;

public class Customer {

    private long id;
    private String dpi;
    private String first_name;
    private String last_name;
    private String gender;         // 'M','F','OTRO' o null
    private String birth_date;     // "YYYY-MM-DD" o null
    private String phone;
    private String email;
    private String address;
    private String occupation;
    private Double income;         // puede ser null
    private String marital_status; // 'SOLTERO','CASADO','DIVORCIADO','VIUDO' o null
    private String created_at;

    public long getId() {
        return id;
    }

    public String getDpi() {
        return dpi;
    }

    public String getFirst_name() {
        return first_name;
    }

    public String getLast_name() {
        return last_name;
    }

    public String getGender() {
        return gender;
    }

    public String getBirth_date() {
        return birth_date;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    public String getAddress() {
        return address;
    }

    public String getOccupation() {
        return occupation;
    }

    public Double getIncome() {
        return income;
    }

    public String getMarital_status() {
        return marital_status;
    }

    public String getCreated_at() {
        return created_at;
    }
}
