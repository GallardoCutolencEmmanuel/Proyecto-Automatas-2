package com.example;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AnalizadorLexico {

    private final String source;
    private final List<Token> tokens = new ArrayList<>();
    private final List<String> errores = new ArrayList<>();

    private int start = 0;
    private int current = 0;
    private int line = 1;
    private int column = 1;
    private int tokenStartColumn = 1;

    private static final Map<String, TokenType> KEYWORDS = new HashMap<>();

    static {
        // Literales booleanos
        KEYWORDS.put("VERDADERO", TokenType.VERDADERO);
        KEYWORDS.put("FALSO", TokenType.FALSO);

        // Declaraciones
        KEYWORDS.put("LED", TokenType.LED);
        KEYWORDS.put("ALARMA", TokenType.ALARMA);
        KEYWORDS.put("VENTILADOR", TokenType.VENTILADOR);
        KEYWORDS.put("BOTON", TokenType.BOTON);
        KEYWORDS.put("VARIABLE", TokenType.VARIABLE);
        KEYWORDS.put("NOTIFICACION", TokenType.NOTIFICACION);
        KEYWORDS.put("CORREO", TokenType.CORREO);

        // Campos de declaración
        KEYWORDS.put("ESTADO", TokenType.ESTADO);
        KEYWORDS.put("TIPO", TokenType.TIPO);
        KEYWORDS.put("VALOR", TokenType.VALOR);
        KEYWORDS.put("MENSAJE", TokenType.MENSAJE);
        KEYWORDS.put("DESTINO", TokenType.DESTINO);

        // Estados de dispositivos
        KEYWORDS.put("ENCENDIDO", TokenType.ENCENDIDO);
        KEYWORDS.put("APAGADO", TokenType.APAGADO);
        KEYWORDS.put("ACTIVADA", TokenType.ACTIVADA);
        KEYWORDS.put("DESACTIVADA", TokenType.DESACTIVADA);
        KEYWORDS.put("ACTIVO", TokenType.ACTIVO);
        KEYWORDS.put("INACTIVO", TokenType.INACTIVO);

        // Tipos de variable
        KEYWORDS.put("ENTERO", TokenType.ENTERO);
        KEYWORDS.put("DECIMAL", TokenType.DECIMAL);
        KEYWORDS.put("TEXTO", TokenType.TEXTO);
        KEYWORDS.put("BOOLEANO", TokenType.BOOLEANO);

        // Comandos de control individual
        KEYWORDS.put("ENCENDER", TokenType.ENCENDER);
        KEYWORDS.put("APAGAR", TokenType.APAGAR);
        KEYWORDS.put("ACTIVAR", TokenType.ACTIVAR);
        KEYWORDS.put("DESACTIVAR", TokenType.DESACTIVAR);

        // Comandos del BOTON
        KEYWORDS.put("ENLAZAR", TokenType.ENLAZAR);
        KEYWORDS.put("DESENLAZAR", TokenType.DESENLAZAR);
        KEYWORDS.put("PULSAR", TokenType.PULSAR);
        KEYWORDS.put("CON", TokenType.CON);

        // Consultas
        KEYWORDS.put("CONSULTAR", TokenType.CONSULTAR);
        KEYWORDS.put("LISTAR", TokenType.LISTAR);
        KEYWORDS.put("DISPOSITIVOS", TokenType.DISPOSITIVOS);
        KEYWORDS.put("VARIABLES", TokenType.VARIABLES);
        KEYWORDS.put("NOTIFICACIONES", TokenType.NOTIFICACIONES);
        KEYWORDS.put("CORREOS", TokenType.CORREOS);

        // Notificación y correo
        KEYWORDS.put("NOTIFICAR", TokenType.NOTIFICAR);
        KEYWORDS.put("ENVIAR", TokenType.ENVIAR);

        // Asignación
        KEYWORDS.put("ASIGNAR", TokenType.ASIGNAR);

        // Estructuras de control y operadores lógicos
        KEYWORDS.put("SI", TokenType.SI);
        KEYWORDS.put("ENTONCES", TokenType.ENTONCES);
        KEYWORDS.put("NO", TokenType.NO);
        KEYWORDS.put("FIN", TokenType.FIN);
        KEYWORDS.put("REPETIR", TokenType.REPETIR);
        KEYWORDS.put("VECES", TokenType.VECES);
        KEYWORDS.put("Y", TokenType.Y);
        KEYWORDS.put("O", TokenType.O);
    }

    public AnalizadorLexico(String source) {
        this.source = (source != null) ? source : "";
    }

    public List<Token> scanTokens() {
        while (!isAtEnd()) {
            start = current;
            tokenStartColumn = column;
            scanToken();
        }

        tokens.add(Token.simple(TokenType.EOF, "", line, column, current));
        return tokens;
    }

    public List<String> getErrores() {
        return errores;
    }

    public boolean tieneErrores() {
        return !errores.isEmpty();
    }

    private void scanToken() {
        char c = advance();

        switch (c) {
            // Símbolos simples
            case '/':
                addSimpleToken(TokenType.SLASH);
                break;
            case ':':
                addSimpleToken(TokenType.COLON);
                break;
            case ',':
                addSimpleToken(TokenType.COMMA);
                break;

            // Operadores de 1 o 2 caracteres
            case '=':
                if (match('=')) {
                    addSimpleToken(TokenType.EQUAL_EQUAL);
                } else {
                    addSimpleToken(TokenType.EQUAL);
                }
                break;
            case '!':
                if (match('=')) {
                    addSimpleToken(TokenType.BANG_EQUAL);
                } else {
                    reportError("Carácter inesperado '!' (¿quisiste decir '!='?)");
                }
                break;
            case '<':
                if (match('=')) {
                    addSimpleToken(TokenType.LESS_EQUAL);
                } else {
                    addSimpleToken(TokenType.LESS);
                }
                break;
            case '>':
                if (match('=')) {
                    addSimpleToken(TokenType.GREATER_EQUAL);
                } else {
                    addSimpleToken(TokenType.GREATER);
                }
                break;

            // Comentarios (; hasta fin de línea)
            case ';':
                while (peek() != '\n' && !isAtEnd()) {
                    advance();
                }
                break;

            // Espacios en blanco
            case ' ':
            case '\r':
            case '\t':
                break;

            case '\n':
                line++;
                column = 1;
                break;

            // Cadenas de texto
            case '"':
                string();
                break;

            default:
                if (isDigit(c)) {
                    number();
                } else if (isAlpha(c)) {
                    identifier();
                } else {
                    reportError("Carácter no válido '" + c + "'");
                }
                break;
        }
    }

    private void string() {
        int startLine = line;
        int startCol = tokenStartColumn;

        while (peek() != '"' && !isAtEnd()) {
            if (peek() == '\n') {
                reportErrorAt("Cadena de texto sin cerrar antes del salto de línea", startLine, startCol);
                return;
            }
            advance();
        }

        if (isAtEnd()) {
            reportErrorAt("Cadena de texto sin cerrar al final del archivo", startLine, startCol);
            return;
        }

        advance();

        String fullLexeme = source.substring(start, current);
        String value = source.substring(start + 1, current - 1);
        tokens.add(new Token(TokenType.STRING, fullLexeme, value, startLine, startCol, start));
    }

    private void number() {
        while (isDigit(peek())) {
            advance();
        }

        boolean isDecimal = false;

        if (peek() == '.' && isDigit(peekNext())) {
            isDecimal = true;
            advance();
            while (isDigit(peek())) {
                advance();
            }
        }

        if (isAlpha(peek())) {
            while (isAlphaNumeric(peek())) {
                advance();
            }
            String invalidLexeme = source.substring(start, current);
            reportError("Identificador o número inválido '" + invalidLexeme + "'");
            return;
        }

        String text = source.substring(start, current);
        if (isDecimal) {
            tokens.add(new Token(TokenType.DECIMAL_NUMBER, text, Double.parseDouble(text), line, tokenStartColumn, start));
        } else {
            tokens.add(new Token(TokenType.INT_NUMBER, text, Integer.parseInt(text), line, tokenStartColumn, start));
        }
    }

    private void identifier() {
        while (isAlphaNumeric(peek())) {
            advance();
        }

        String text = source.substring(start, current);
        TokenType type = KEYWORDS.get(text.toUpperCase());

        if (type == null) {
            type = TokenType.IDENTIFIER;
            addSimpleToken(type);
        } else if (type == TokenType.VERDADERO) {
            tokens.add(new Token(TokenType.VERDADERO, text, Boolean.TRUE, line, tokenStartColumn, start));
        } else if (type == TokenType.FALSO) {
            tokens.add(new Token(TokenType.FALSO, text, Boolean.FALSE, line, tokenStartColumn, start));
        } else {
            addSimpleToken(type);
        }
    }

    // --- Métodos auxiliares ---

    private boolean isAtEnd() {
        return current >= source.length();
    }

    private char advance() {
        char c = source.charAt(current++);
        column++;
        return c;
    }

    private boolean match(char expected) {
        if (isAtEnd()) return false;
        if (source.charAt(current) != expected) return false;
        current++;
        column++;
        return true;
    }

    private char peek() {
        if (isAtEnd()) return '\0';
        return source.charAt(current);
    }

    private char peekNext() {
        if (current + 1 >= source.length()) return '\0';
        return source.charAt(current + 1);
    }

    private boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }

    private boolean isAlpha(char c) {
        return (c >= 'a' && c <= 'z') ||
               (c >= 'A' && c <= 'Z') ||
               c == '_';
    }

private boolean isAlphaNumeric(char c) {
return isAlpha(c) || isDigit(c);
}
private void addSimpleToken(TokenType type) {
String text = source.substring(start, current);
tokens.add(Token.simple(type, text, line, tokenStartColumn, start));
}
private void reportError(String message) {
reportErrorAt(message, line, tokenStartColumn);
}
private void reportErrorAt(String message, int errLine, int errCol) {
String badLexeme = source.substring(start, current);
String errorMsg = "Error léxico [Línea " + errLine + ", Columna " + errCol + "]: " + message;
errores.add(errorMsg);
tokens.add(new Token(TokenType.ERROR, badLexeme, message, errLine, errCol, start));
}
}
