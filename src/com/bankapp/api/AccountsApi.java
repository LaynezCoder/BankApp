// com/bankapp/api/AccountsApi.java
package com.bankapp.api;

import com.bankapp.dao.AuthSession;
import com.bankapp.beans.Account;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class AccountsApi {

    private static final String BASE_URL = "http://localhost:3000";
    private static final Gson GSON = new Gson();

    // Ajusta el prefijo /accounts si tu app.js usa app.use("/accounts", ...)
    private static String prefix(String path) {
        return "/accounts" + path;
    }

    public static List<Account> getAccountsByCustomerId(long customerId) throws IOException {
        String json = getJson("/customers/" + customerId + "/accounts");
        Type listType = new TypeToken<List<Account>>() {
        }.getType();
        return GSON.fromJson(json, listType);
    }

    public static double deposit(long accountId, double amount, String description) throws IOException {
        String body = "{\"amount\":" + amount + ",\"description\":\"" + esc(description) + "\"}";
        String json = postJson("/accounts/" + accountId + "/deposit", body); // ← SIN prefix
        return GSON.fromJson(json, RespBalance.class).balance;
    }

    public static double withdraw(long accountId, double amount, String description) throws IOException {
        String body = "{\"amount\":" + amount + ",\"description\":\"" + esc(description) + "\"}";
        String json = postJson("/accounts/" + accountId + "/withdraw", body); // ← SIN prefix
        return GSON.fromJson(json, RespBalance.class).balance;
    }

    public static FromTo transfer(long fromAccountId, long toAccountId, double amount, String description) throws IOException {
        String body = "{\"fromAccountId\":" + fromAccountId + ",\"toAccountId\":" + toAccountId
                + ",\"amount\":" + amount + ",\"description\":\"" + esc(description) + "\"}";
        String json = postJson("/accounts/transfer", body); // ← SIN prefix
        return GSON.fromJson(json, FromTo.class);
    }

    public static Account create(java.util.Map<String, Object> payload) throws IOException {
        String json = GSON.toJson(payload); // Gson no envía nulls por defecto
        String resp = postJson("/accounts", json);
        return GSON.fromJson(resp, Account.class);
    }

    public static java.util.Map<String, Object> data(long customerId, String type, String currency, Double initialDeposit) {
        java.util.Map<String, Object> map = new java.util.HashMap<>();
        map.put("customer_id", customerId);
        map.put("type", type);
        map.put("currency", currency);
        if (initialDeposit != null) {
            map.put("initial_deposit", initialDeposit);
        }
        return map;
    }

    // ======= helpers =======
    private static String getJson(String path) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(BASE_URL + path).openConnection();
        c.setRequestMethod("GET");
        c.setRequestProperty("Accept", "application/json");
        addAuth(c);
        c.setConnectTimeout(10000);
        c.setReadTimeout(10000);
        return readOrThrow(c);
    }

    private static String postJson(String path, String body) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(BASE_URL + path).openConnection();
        c.setRequestMethod("POST");
        c.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
        addAuth(c);
        c.setDoOutput(true);
        try (OutputStream os = c.getOutputStream()) {
            os.write(body.getBytes(StandardCharsets.UTF_8));
        }
        return readOrThrow(c);
    }

    private static void addAuth(HttpURLConnection c) {
        String t = AuthSession.getToken();
        if (t != null && !t.isEmpty()) {
            c.setRequestProperty("Authorization", "Bearer " + t);
        }
    }

    private static String readOrThrow(HttpURLConnection c) throws IOException {
        int status = c.getResponseCode();
        InputStream is = (status >= 200 && status < 300) ? c.getInputStream() : c.getErrorStream();
        String body = readAll(is);
        if (status >= 200 && status < 300) {
            return body;
        }
        throw new IOException("HTTP " + status + ": " + body);
    }

    private static String readAll(InputStream is) throws IOException {
        if (is == null) {
            return "";
        }
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line);
            }
            return sb.toString();
        }
    }

    private static String esc(String s) {
        return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    // DTOs para respuestas simples
    static class RespBalance {

        boolean ok;
        double balance;
    }

    public static class FromTo {

        public boolean ok;
        public double fromBalance;
        public double toBalance;
    }
}
