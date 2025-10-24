package com.bankapp.dao;

import com.google.gson.Gson;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class AuthApi {

    // Cambia por tu backend. En producción: HTTPS.
    private static final String BASE_URL = "http://localhost:3000";
    private static final String STAFF_LOGIN = "/auth/staff/login";

    private static final Gson GSON = new Gson();

    // DTOs súper simples:
    static class LoginRequest {

        String username, password;

        LoginRequest(String u, String p) {
            this.username = u;
            this.password = p;
        }
    }

    static class UserDto {

        Long id;
        String username;
        String role;
    }

    static class LoginResponse {

        String token;
        UserDto user;
    }

    /**
     * Devuelve true si inició sesión y guarda la sesión en AuthSession
     */
    public static boolean loginStaff(String username, String password) throws IOException {
        // 1) Preparar JSON
        String jsonReq = GSON.toJson(new LoginRequest(username, password));

        // 2) Llamar HTTP POST
        String endpoint = BASE_URL + STAFF_LOGIN;
        HttpURLConnection conn = (HttpURLConnection) new URL(endpoint).openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
        conn.setConnectTimeout(10_000);
        conn.setReadTimeout(10_000);
        conn.setDoOutput(true);

        try (OutputStream os = conn.getOutputStream()) {
            os.write(jsonReq.getBytes(StandardCharsets.UTF_8));
        }

        // 3) Leer respuesta
        int status = conn.getResponseCode();
        String body = readAll(status >= 200 && status < 300 ? conn.getInputStream() : conn.getErrorStream());

        if (status == 401) {
            throw new IOException("Credenciales inválidas.");
        }
        if (status < 200 || status >= 300) {
            throw new IOException("Error del servidor (" + status + "): " + body);
        }

        // 4) Mapear JSON → objeto
        LoginResponse res = GSON.fromJson(body, LoginResponse.class);
        if (res == null || res.token == null || res.user == null) {
            throw new IOException("Respuesta inválida del servidor.");
        }

        // 5) Guardar sesión en memoria
        AuthSession.set(res.token, res.user.id, res.user.username, res.user.role);
        return true;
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
}
