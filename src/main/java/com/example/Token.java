package com.example;

import java.util.Objects;

public final class Token {

    private final TokenType type;   // tipo de token
    private final String lexeme;    // texto original (ej. "ENCENDER", "led1", "==")
    private final Object literal;   // valor interpretado (ver arriba)
    private final int line;         // línea donde inicia (1-based)
    private final int column;       // columna donde inicia (1-based)
    private final int start;        // offset absoluto en el código fuente

    public Token(TokenType type, String lexeme, Object literal, int line, int column, int start) {
        this.type    = Objects.requireNonNull(type, "type no puede ser null");
        this.lexeme  = lexeme;
        this.literal = literal;
        this.line    = line;
        this.column  = column;
        this.start   = start;
    }

    public static Token simple(TokenType type, String lexeme, int line, int column, int start) {
        return new Token(type, lexeme, null, line, column, start);
    }

    public TokenType getType(){
        return type;
    }
    public String getLexeme(){
        return lexeme;
    }
    
    public Object getLiteral(){
        return literal;
    }

    public int getLine(){
        return line;

    }

    public int getColumn(){
        return column;
    }

    public int getStart(){
        return start;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(type.name());
        if (lexeme != null && !lexeme.isEmpty()) {
            sb.append("('").append(lexeme).append("')");
        }
        if (literal != null) {
            sb.append(" -> ").append(literal);
        }
        sb.append(" @").append(line).append(':').append(column);
        return sb.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Token)) return false;
        Token t = (Token) o;
        return line == t.line
            && column == t.column
            && start == t.start
            && type == t.type
            && Objects.equals(lexeme, t.lexeme)
            && Objects.equals(literal, t.literal);
    }

    @Override
    public int hashCode() {
        return Objects.hash(type, lexeme, literal, line, column, start);
    }
}