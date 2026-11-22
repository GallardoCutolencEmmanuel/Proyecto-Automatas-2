package com.example;

import java.util.ArrayList;
import java.util.List;

public class AnalizadorSintactico {

    public interface Nodo {}
    public interface Expresion extends Nodo {}

    // Instrucciones de declaraciones
    public record Declaracion(TokenType tipo, String nombre, List<Campo> campos,
                              int linea, int columna) implements Nodo {}
    public record Campo(TokenType tipo, Object valor, int linea, int columna) implements Nodo {}

    public record ComandoControl(TokenType accion, String destino,
                                 int linea, int columna) implements Nodo {}
    public record ComandoEnlazar(TokenType accion, String dispositivo, String boton,
                                 int linea, int columna) implements Nodo {}
    public record ComandoPulsar(String boton, int linea, int columna) implements Nodo {}

    public record Consulta(String variable, int linea, int columna) implements Nodo {}
    public record Listado(TokenType categoria, int linea, int columna) implements Nodo {}
    public record Notificacion(String mensaje, int linea, int columna) implements Nodo {}
    public record EnvioCorreo(String destino, int linea, int columna) implements Nodo {}
    public record Asignacion(String variable, Expresion valor,
                             int linea, int columna) implements Nodo {}

    public record Condicional(Expresion condicion, List<Nodo> cuerpo,
                              int linea, int columna) implements Nodo {}
    public record Repeticion(int veces, List<Nodo> cuerpo,
                             int linea, int columna) implements Nodo {}

    // Expresiones
    public record Literal(Object valor, int linea, int columna) implements Expresion {}
    public record VariableRef(String nombre, int linea, int columna) implements Expresion {}
    public record Binaria(Expresion izq, TokenType op, Expresion der,
                          int linea, int columna) implements Expresion {}
    public record Unaria(TokenType op, Expresion expr,
                         int linea, int columna) implements Expresion {}


    //  Estado del parser
    private final List<Token> tokens;
    private final List<String> errores = new ArrayList<>();
    private int current = 0;

    public AnalizadorSintactico(List<Token> tokens) {
        this.tokens = (tokens != null) ? tokens : new ArrayList<>();
    }

    //  Punto de entrada
    public List<Nodo> parse() {
        List<Nodo> programa = new ArrayList<>();
        while (!isAtEnd()) {
            try {
                programa.add(instruccion());
            } catch (ParseError e) {
                sincronizar();
            }
        }
        return programa;
    }

    public List<String> getErrores() { return errores; }
    public boolean tieneErrores() { return !errores.isEmpty(); }

    //  Instrucciones
    private Nodo instruccion() {
        if (check(TokenType.SLASH))       return declaracion();
        if (check(TokenType.ENCENDER)  || check(TokenType.APAGAR)
         || check(TokenType.ACTIVAR)   || check(TokenType.DESACTIVAR))
            return comandoControl();
        if (check(TokenType.ENLAZAR)   || check(TokenType.DESENLAZAR))
            return comandoEnlazar();
        if (check(TokenType.PULSAR))      return comandoPulsar();
        if (check(TokenType.CONSULTAR))   return consulta();
        if (check(TokenType.LISTAR))      return listado();
        if (check(TokenType.NOTIFICAR))   return notificacion();
        if (check(TokenType.ENVIAR))      return envioCorreo();
        if (check(TokenType.ASIGNAR))     return asignacion();
        if (check(TokenType.SI))          return condicional();
        if (check(TokenType.REPETIR))     return repeticion();
        throw error(peek(), "Se esperaba el inicio de una instrucción");
    }

    //Declaración
    private Declaracion declaracion() {
        Token slash = consumir(TokenType.SLASH, "Se esperaba '/'");
        Token tipo  = consumirTipoDeclaracion();
        consumir(TokenType.COLON, "Se esperaba ':' después del tipo");
        Token nombre = consumir(TokenType.IDENTIFIER, "Se esperaba nombre de la declaración");

        List<Campo> campos = new ArrayList<>();
        while (match(TokenType.COMMA)) {
            if (esInicioCampo(peek().getType())) {
                campos.add(campo());
            } else {
                // esa coma era el terminador de la declaración
                return new Declaracion(tipo.getType(), nombre.getLexeme(), campos,
                                       slash.getLine(), slash.getColumn());
            }
        }
        throw error(peek(), "Se esperaba ',' al final de la declaración");
    }

    private Token consumirTipoDeclaracion() {
        if (match(TokenType.LED, TokenType.ALARMA, TokenType.VENTILADOR,
                  TokenType.BOTON, TokenType.VARIABLE,
                  TokenType.NOTIFICACION, TokenType.CORREO)) {
            return previous();
        }
        throw error(peek(),
            "Se esperaba LED, ALARMA, VENTILADOR, BOTON, VARIABLE, NOTIFICACION o CORREO");
    }

    private Campo campo() {
        Token nombre = advance(); // ya validamos que es un campo
        consumir(TokenType.COLON, "Se esperaba ':' después del nombre del campo");
        Token valor = valorDeCampo();
        Object literal = (valor.getLiteral() != null) ? valor.getLiteral() : valor.getLexeme();
        return new Campo(nombre.getType(), literal, nombre.getLine(), nombre.getColumn());
    }

    private Token valorDeCampo() {
        Token t = peek();
        switch (t.getType()) {
            case INT_NUMBER, DECIMAL_NUMBER, STRING, VERDADERO, FALSO,
                 ENCENDIDO, APAGADO, ACTIVADA, DESACTIVADA, ACTIVO, INACTIVO,
                 ENTERO, DECIMAL, TEXTO, BOOLEANO, IDENTIFIER:
                return advance();
            default:
                throw error(t, "Se esperaba un valor para el campo");
        }
    }

    private boolean esInicioCampo(TokenType t) {
        return t == TokenType.ESTADO || t == TokenType.TIPO
            || t == TokenType.VALOR  || t == TokenType.MENSAJE
            || t == TokenType.DESTINO;
    }

    // ---------- Comandos de control ----------

    private ComandoControl comandoControl() {
        Token accion = advance();
        Token id = consumir(TokenType.IDENTIFIER, "Se esperaba nombre del dispositivo");
        consumir(TokenType.COMMA, "Se esperaba ',' al final del comando");
        return new ComandoControl(accion.getType(), id.getLexeme(),
                                  accion.getLine(), accion.getColumn());
    }

    private ComandoEnlazar comandoEnlazar() {
        Token accion = advance();
        Token d1 = consumir(TokenType.IDENTIFIER, "Se esperaba nombre del dispositivo");
        consumir(TokenType.CON, "Se esperaba 'CON'");
        Token d2 = consumir(TokenType.IDENTIFIER, "Se esperaba nombre del botón");
        consumir(TokenType.COMMA, "Se esperaba ',' al final del comando");
        return new ComandoEnlazar(accion.getType(), d1.getLexeme(), d2.getLexeme(),
                                  accion.getLine(), accion.getColumn());
    }

    private ComandoPulsar comandoPulsar() {
        Token kw = consumir(TokenType.PULSAR, "Se esperaba PULSAR");
        Token id = consumir(TokenType.IDENTIFIER, "Se esperaba nombre del botón");
        consumir(TokenType.COMMA, "Se esperaba ',' al final del comando");
        return new ComandoPulsar(id.getLexeme(), kw.getLine(), kw.getColumn());
    }

    //Consultas
    private Consulta consulta() {
        Token kw = consumir(TokenType.CONSULTAR, "Se esperaba CONSULTAR");
        match(TokenType.ESTADO); // opcional
        Token id = consumir(TokenType.IDENTIFIER, "Se esperaba nombre del dispositivo");
        consumir(TokenType.COMMA, "Se esperaba ',' al final de la consulta");
        return new Consulta(id.getLexeme(), kw.getLine(), kw.getColumn());
    }

    private Listado listado() {
        Token kw = consumir(TokenType.LISTAR, "Se esperaba LISTAR");
        Token cat = peek();
        if (match(TokenType.DISPOSITIVOS, TokenType.VARIABLES,
                  TokenType.NOTIFICACIONES, TokenType.CORREOS)) {
            consumir(TokenType.COMMA, "Se esperaba ',' al final del listado");
            return new Listado(cat.getType(), kw.getLine(), kw.getColumn());
        }
        throw error(peek(), "Se esperaba DISPOSITIVOS, VARIABLES, NOTIFICACIONES o CORREOS");
    }

    //Notificación, correo
    private Notificacion notificacion() {
        Token kw  = consumir(TokenType.NOTIFICAR, "Se esperaba NOTIFICAR");
        Token msg = consumir(TokenType.STRING, "Se esperaba el mensaje entre comillas");
        consumir(TokenType.COMMA, "Se esperaba ',' al final de la notificación");
        return new Notificacion((String) msg.getLiteral(), kw.getLine(), kw.getColumn());
    }

    private EnvioCorreo envioCorreo() {
        Token kw = consumir(TokenType.ENVIAR, "Se esperaba ENVIAR");
        match(TokenType.CORREO); // opcional
        Token dest = peek();
        if (match(TokenType.STRING) || match(TokenType.IDENTIFIER)) {
            consumir(TokenType.COMMA, "Se esperaba ',' al final del envío");
            String valor = (dest.getLiteral() != null)
                    ? dest.getLiteral().toString()
                    : dest.getLexeme();
            return new EnvioCorreo(valor, kw.getLine(), kw.getColumn());
        }
        throw error(peek(), "Se esperaba destino del correo (cadena o identificador)");
    }

    //Asignación
    private Asignacion asignacion() {
        Token kw = consumir(TokenType.ASIGNAR, "Se esperaba ASIGNAR");
        Token id = consumir(TokenType.IDENTIFIER, "Se esperaba nombre de variable");
        consumir(TokenType.EQUAL, "Se esperaba '=' en la asignación");
        Expresion valor = expresion();
        consumir(TokenType.COMMA, "Se esperaba ',' al final de la asignación");
        return new Asignacion(id.getLexeme(), valor, kw.getLine(), kw.getColumn());
    }

    //Estructuras de control

    private Condicional condicional() {
        Token kw = consumir(TokenType.SI, "Se esperaba SI");
        Expresion cond = expresion();
        consumir(TokenType.ENTONCES, "Se esperaba ENTONCES");

        List<Nodo> cuerpo = new ArrayList<>();
        while (!check(TokenType.FIN) && !isAtEnd()) {
            try {
                cuerpo.add(instruccion());
            } catch (ParseError e) {
                sincronizarBloque();
            }
        }
        consumir(TokenType.FIN, "Se esperaba FIN para cerrar el bloque SI");
        match(TokenType.COMMA); // coma final opcional
        return new Condicional(cond, cuerpo, kw.getLine(), kw.getColumn());
    }

    private Repeticion repeticion() {
        Token kw = consumir(TokenType.REPETIR, "Se esperaba REPETIR");
        Token n  = consumir(TokenType.INT_NUMBER, "Se esperaba número entero de repeticiones");
        consumir(TokenType.VECES, "Se esperaba VECES");

        List<Nodo> cuerpo = new ArrayList<>();
        while (!check(TokenType.FIN) && !isAtEnd()) {
            try {
                cuerpo.add(instruccion());
            } catch (ParseError e) {
                sincronizarBloque();
            }
        }
        consumir(TokenType.FIN, "Se esperaba FIN para cerrar el bloque REPETIR");
        match(TokenType.COMMA);
        return new Repeticion((Integer) n.getLiteral(), cuerpo,
                              kw.getLine(), kw.getColumn());
    }

    //  Expresiones (precedencia: O < Y < NO < comparación < primario)
    private Expresion expresion() { return expresionO(); }

    private Expresion expresionO() {
        Expresion izq = expresionY();
        while (match(TokenType.O)) {
            Token op = previous();
            Expresion der = expresionY();
            izq = new Binaria(izq, op.getType(), der, op.getLine(), op.getColumn());
        }
        return izq;
    }

    private Expresion expresionY() {
        Expresion izq = expresionNo();
        while (match(TokenType.Y)) {
            Token op = previous();
            Expresion der = expresionNo();
            izq = new Binaria(izq, op.getType(), der, op.getLine(), op.getColumn());
        }
        return izq;
    }

    private Expresion expresionNo() {
        if (match(TokenType.NO)) {
            Token op = previous();
            Expresion e = expresionNo();
            return new Unaria(op.getType(), e, op.getLine(), op.getColumn());
        }
        return comparacion();
    }

    private Expresion comparacion() {
        Expresion izq = primario();
        if (match(TokenType.EQUAL_EQUAL, TokenType.BANG_EQUAL,
                  TokenType.LESS, TokenType.LESS_EQUAL,
                  TokenType.GREATER, TokenType.GREATER_EQUAL)) {
            Token op = previous();
            Expresion der = primario();
            return new Binaria(izq, op.getType(), der, op.getLine(), op.getColumn());
        }
        return izq;
    }

    private Expresion primario() {
        if (match(TokenType.INT_NUMBER, TokenType.DECIMAL_NUMBER,
                  TokenType.STRING, TokenType.VERDADERO, TokenType.FALSO)) {
            Token t = previous();
            return new Literal(t.getLiteral(), t.getLine(), t.getColumn());
        }
        if (match(TokenType.IDENTIFIER)) {
            Token t = previous();
            return new VariableRef(t.getLexeme(), t.getLine(), t.getColumn());
        }
        throw error(peek(), "Se esperaba una expresión (literal o identificador)");
    }

    //  Utilidades
    private Token peek() {
        if (current >= tokens.size()) return tokens.get(tokens.size() - 1);
        return tokens.get(current);
    }

    private Token previous() { return tokens.get(current - 1); }

    private boolean isAtEnd() { return peek().getType() == TokenType.EOF; }

    private boolean check(TokenType type) { return peek().getType() == type; }

    private Token advance() {
        if (!isAtEnd()) current++;
        return previous();
    }

    private boolean match(TokenType... types) {
        for (TokenType t : types) {
            if (check(t)) { advance(); return true; }
        }
        return false;
    }

    private Token consumir(TokenType type, String mensaje) {
        if (check(type)) return advance();
        throw error(peek(), mensaje);
    }

    private ParseError error(Token token, String mensaje) {
        String lex = (token.getLexeme() == null || token.getLexeme().isEmpty())
                ? "<EOF>" : "'" + token.getLexeme() + "'";
        String msg = "Error sintáctico [Línea " + token.getLine()
                + ", Columna " + token.getColumn() + "]: "
                + mensaje + " (se encontró " + lex + ")";
        errores.add(msg);
        return new ParseError();
    }

    /** Recuperación a nivel de instrucción. */
    private void sincronizar() {
        if (!isAtEnd()) advance();
        while (!isAtEnd()) {
            if (previous().getType() == TokenType.COMMA) return;
            switch (peek().getType()) {
                case SLASH, ENCENDER, APAGAR, ACTIVAR, DESACTIVAR,
                     ENLAZAR, DESENLAZAR, PULSAR, CONSULTAR, LISTAR,
                     NOTIFICAR, ENVIAR, ASIGNAR, SI, REPETIR:
                    return;
                default:
                    advance();
            }
        }
    }

    /** Recuperación dentro de un bloque SI/REPETIR (se detiene en FIN). */
    private void sincronizarBloque() {
        if (!isAtEnd()) advance();
        while (!isAtEnd() && !check(TokenType.FIN)) {
            switch (peek().getType()) {
                case SLASH, ENCENDER, APAGAR, ACTIVAR, DESACTIVAR,
                     ENLAZAR, DESENLAZAR, PULSAR, CONSULTAR, LISTAR,
                     NOTIFICAR, ENVIAR, ASIGNAR, SI, REPETIR:
                    return;
                default:
                    advance();
            }
        }
    }

    /** Excepción interna para el manejo de errores con recuperación. */
    private static final class ParseError extends RuntimeException {
        ParseError() { super(null, null, false, false); }
    }
}