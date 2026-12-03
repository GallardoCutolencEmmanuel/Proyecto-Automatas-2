package com.example;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class ServidorWeb {

    public static void main(String[] args) throws IOException {
        int puerto = 8080;
        HttpServer server = HttpServer.create(new InetSocketAddress(puerto), 0);

        server.createContext("/ejecutar", ServidorWeb::manejarEjecucion);
        server.setExecutor(null);
        server.start();

        System.out.println("🚀 Servidor CommandFlow activo en http://localhost:" + puerto + "/ejecutar");
        System.out.println("👉 Ahora abre el frontend en http://localhost:5173 y presiona 'Ejecutar Servidor'.");
    }

    private static void manejarEjecucion(HttpExchange exchange) throws IOException {
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "POST, OPTIONS");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");

        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(204, -1);
            return;
        }

        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(405, -1);
            return;
        }

        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        String codigo = extraerCodigoDeJson(body);

        String respuestaJson = procesarCodigoCommandFlow(codigo);

        byte[] bytes = respuestaJson.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static String procesarCodigoCommandFlow(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            return "{\"figuras\":[],\"mensaje\":\"No hay código para ejecutar.\"}";
        }

        try {
            // 1. Léxico
            AnalizadorLexico lexer = new AnalizadorLexico(codigo);
            List<Token> tokens = lexer.scanTokens();
            if (lexer.tieneErrores()) {
                String err = String.join(" | ", lexer.getErrores());
                return "{\"figuras\":[],\"mensaje\":\"Error Léxico: " + escaparJson(err) + "\"}";
            }

            // 2. Sintáctico
            AnalizadorSintactico parser = new AnalizadorSintactico(tokens);
            List<AnalizadorSintactico.Nodo> programa = parser.parse();
            if (parser.tieneErrores()) {
                String err = String.join(" | ", parser.getErrores());
                return "{\"figuras\":[],\"mensaje\":\"Error Sintáctico: " + escaparJson(err) + "\"}";
            }

            // 3. Semántico
            AnalizadorSemantico semantico = new AnalizadorSemantico();
            semantico.analizar(programa);
            if (semantico.tieneErrores()) {
                String err = String.join(" | ", semantico.getErrores());
                return "{\"figuras\":[],\"mensaje\":\"Error Semántico: " + escaparJson(err) + "\"}";
            }

            // 4. Ejecución
            Interprete interprete = new Interprete();
            interprete.ejecutar(programa);

            String figurasJson = interprete.generarFigurasJson();
            String consola = interprete.getSalidaConsola().trim();
            if (consola.isEmpty()) {
                consola = "Ejecución completada correctamente.";
            }

            return "{\"figuras\":" + figurasJson + ",\"mensaje\":\"" + escaparJson(consola) + "\"}";

        } catch (Exception e) {
            return "{\"figuras\":[],\"mensaje\":\"Error: " + escaparJson(e.getMessage()) + "\"}";
        }
    }

    private static String extraerCodigoDeJson(String json) {
        int idx = json.indexOf("\"codigo\"");
        if (idx == -1) return "";
        int startQuote = json.indexOf("\"", json.indexOf(":", idx) + 1);
        if (startQuote == -1) return "";

        StringBuilder sb = new StringBuilder();
        boolean escape = false;
        for (int i = startQuote + 1; i < json.length(); i++) {
            char c = json.charAt(i);
            if (escape) {
                if (c == 'n') sb.append('\n');
                else if (c == 'r') sb.append('\r');
                else if (c == 't') sb.append('\t');
                else sb.append(c);
                escape = false;
            } else if (c == '\\') {
                escape = true;
            } else if (c == '"') {
                break;
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static String escaparJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", " | ")
                .replace("\r", "");
    }
}
