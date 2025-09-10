package com.example.compress.client;

import java.net.*;
import java.io.*;

public class BenchmarkClient {
    public static void main(String[] args) throws Exception {
        URL url = new URL("http://localhost:8080/benchmark");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }
        }
    }
}
