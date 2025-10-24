// com/bankapp/api/TransactionsApi.java
package com.bankapp.api;

import com.bankapp.dao.AuthSession;
import com.bankapp.beans.Transaction;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class TransactionsApi {

    private static final String BASE_URL = "http://localhost:3000";
    private static final Gson GSON = new Gson();

    private static String prefix(String path) {
        return "/accounts" + path;
    }

    public static List<Transaction> getByAccountId(long accountId) throws IOException {
        String path = "/accounts/" + accountId + "/transactions";
        HttpURLConnection c = (HttpURLConnection) new URL(BASE_URL + path).openConnection();
        c.setRequestMethod("GET");
        c.setRequestProperty("Accept", "application/json");
        String t = AuthSession.getToken();
        if (t != null && !t.isEmpty()) {
            c.setRequestProperty("Authorization", "Bearer " + t);
        }
        c.setConnectTimeout(10000);
        c.setReadTimeout(10000);

        int status = c.getResponseCode();
        InputStream is = (status >= 200 && status < 300) ? c.getInputStream() : c.getErrorStream();
        String body = readAll(is);
        if (status < 200 || status >= 300) {
            throw new IOException("HTTP " + status + ": " + body);
        }

        Type listType = new TypeToken<List<Transaction>>() {
        }.getType();
        return GSON.fromJson(body, listType);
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
