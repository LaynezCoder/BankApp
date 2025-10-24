// com/bankapp/api/CustomersApi.java
package com.bankapp.api;

import com.bankapp.beans.Customer;
import com.bankapp.beans.Customer;
import com.bankapp.dao.AuthSession;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

public class CustomersApi {

    private static final String BASE_URL = "http://localhost:3000";
    private static final Gson GSON = new Gson();

    public static List<Customer> list(String q) throws IOException {
        String path = "/customers" + (q != null && !q.trim().isEmpty() ? "?q=" + urlEncode(q.trim()) : "");
        HttpURLConnection c = conn("GET", path, null);
        String body = readAll(getStream(c));
        check(c, body);
        Type t = new TypeToken<List<Customer>>() {
        }.getType();
        return GSON.fromJson(body, t);
    }

    public static Customer get(long id) throws IOException {
        String path = "/customers/" + id;
        HttpURLConnection c = conn("GET", path, null);
        String body = readAll(getStream(c));
        check(c, body);
        return GSON.fromJson(body, Customer.class);
    }

    public static void create(Map<String, Object> data) throws IOException {
        HttpURLConnection c = conn("POST", "/customers", GSON.toJson(data));
        String body = readAll(getStream(c));
        check(c, body);
    }

    public static void update(long id, Map<String, Object> data) throws IOException {
        HttpURLConnection c = conn("PUT", "/customers/" + id, GSON.toJson(data));
        String body = readAll(getStream(c));
        check(c, body);
    }

    public static void delete(long id) throws IOException {
        HttpURLConnection c = conn("DELETE", "/customers/" + id, null);
        String body = readAll(getStream(c));
        check(c, body);
    }

    /* helpers */
    private static HttpURLConnection conn(String method, String path, String jsonBody) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(BASE_URL + path).openConnection();
        c.setRequestMethod(method);
        c.setRequestProperty("Accept", "application/json");
        c.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
        String t = AuthSession.getToken();
        if (t != null && !t.isEmpty()) {
            c.setRequestProperty("Authorization", "Bearer " + t);
        }
        c.setConnectTimeout(10000);
        c.setReadTimeout(10000);
        if (jsonBody != null) {
            c.setDoOutput(true);
            try (OutputStream os = c.getOutputStream()) {
                os.write(jsonBody.getBytes(StandardCharsets.UTF_8));
            }
        }
        return c;
    }

    private static InputStream getStream(HttpURLConnection c) throws IOException {
        int s = c.getResponseCode();
        return (s >= 200 && s < 300) ? c.getInputStream() : c.getErrorStream();
    }

    private static void check(HttpURLConnection c, String body) throws IOException {
        int s = c.getResponseCode();
        if (s < 200 || s >= 300) {
            throw new IOException("HTTP " + s + ": " + body);
        }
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

    private static String urlEncode(String s) {
        try {
            return java.net.URLEncoder.encode(s, "UTF-8");
        } catch (Exception e) {
            return s;
        }
    }

    /* Builder simple para maps */
    public static Map<String, Object> data(
            String dpi, String first, String last, String gender, String birthDate,
            String phone, String email, String address, String occupation, Double income, String marital
    ) {
        Map<String, Object> m = new HashMap<>();
        if (dpi != null) {
            m.put("dpi", dpi);
        }
        if (first != null) {
            m.put("first_name", first);
        }
        if (last != null) {
            m.put("last_name", last);
        }
        m.put("gender", gender);
        m.put("birth_date", birthDate);
        m.put("phone", phone);
        m.put("email", email);
        m.put("address", address);
        m.put("occupation", occupation);
        m.put("income", income);
        m.put("marital_status", marital);
        return m;
    }
}
