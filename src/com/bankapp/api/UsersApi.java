// com/bankapp/api/UsersApi.java
package com.bankapp.api;

import com.bankapp.dao.AuthSession;
import com.bankapp.beans.User;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class UsersApi {

    private static final String BASE_URL = "http://localhost:3000";
    private static final Gson GSON = new Gson();

    public static List<User> list(String q) throws IOException {
        String path = "/users";
        if (q != null && !q.trim().isEmpty()) {
            path += "?q=" + urlEncode(q.trim());
        }
        HttpURLConnection c = conn("GET", path, null);
        String body = readAll(getStream(c));
        check(c, body);
        Type listType = new TypeToken<List<User>>() {
        }.getType();
        return GSON.fromJson(body, listType);
    }

    public static void create(String username, String password, String role) throws IOException {
        String path = "/users";
        String json = GSON.toJson(new CreateUser(username, password, role));
        HttpURLConnection c = conn("POST", path, json);
        String body = readAll(getStream(c));
        check(c, body);
    }

    public static void update(long id, String username, String role) throws IOException {
        String path = "/users/" + id;
        String json = GSON.toJson(new UpdateUser(username, role));
        HttpURLConnection c = conn("PUT", path, json);
        String body = readAll(getStream(c));
        check(c, body);
    }

    public static void changePassword(long id, String newPassword) throws IOException {
        String path = "/users/" + id + "/password";
        String json = GSON.toJson(new ChangePass(newPassword));
        HttpURLConnection c = conn("POST", path, json); // usamos X-HTTP-Method-Override
        c.setRequestProperty("X-HTTP-Method-Override", "PATCH");
        String body = readAll(getStream(c));
        check(c, body);
    }

    public static void delete(long id) throws IOException {
        String path = "/users/" + id;
        HttpURLConnection c = conn("DELETE", path, null);
        String body = readAll(getStream(c));
        check(c, body);
    }

    /* ==== helpers ==== */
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
                byte[] input = jsonBody.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }
        }
        return c;
    }

    private static InputStream getStream(HttpURLConnection c) throws IOException {
        int status = c.getResponseCode();
        return (status >= 200 && status < 300) ? c.getInputStream() : c.getErrorStream();
    }

    private static void check(HttpURLConnection c, String body) throws IOException {
        int status = c.getResponseCode();
        if (status < 200 || status >= 300) {
            throw new IOException("HTTP " + status + ": " + body);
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

    /* ==== payloads simples ==== */
    private static class CreateUser {

        String username;
        String password;
        String role;

        CreateUser(String u, String p, String r) {
            this.username = u;
            this.password = p;
            this.role = r;
        }
    }

    private static class UpdateUser {

        String username;
        String role;

        UpdateUser(String u, String r) {
            this.username = u;
            this.role = r;
        }
    }

    private static class ChangePass {

        String password;

        ChangePass(String p) {
            this.password = p;
        }
    }
}
