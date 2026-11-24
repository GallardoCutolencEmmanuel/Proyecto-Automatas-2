package com.example;

import java.util.HashMap;
import java.util.Map;

public class TablaSimbolos {

    public static class Simbolo {
        public final TokenType tipoDeclaracion;
        public final String nombre;
        public final Map<TokenType, Object> campos;
        public final int linea, columna;

        public Simbolo(TokenType tipoDeclaracion, String nombre, Map<TokenType, Object> campos, int linea, int columna) {
            this.tipoDeclaracion = tipoDeclaracion;
            this.nombre = nombre;
            this.campos = campos;
            this.linea = linea;
            this.columna = columna;
        }

        public Object getCampo(TokenType campo) {
            return campos.get(campo);
        }
    }

    private final Map<String, Simbolo> simbolos = new HashMap<>();

    public void declarar(Simbolo simbolo) throws Exception {
        if (simbolos.containsKey(simbolo.nombre)) {
            Simbolo existente = simbolos.get(simbolo.nombre);
            throw new Exception("Error Semántico [Línea " + simbolo.linea + ", Columna " + simbolo.columna + "]: " +
                    "El identificador '" + simbolo.nombre + "' ya fue declarado previamente en la línea " + existente.linea + ".");
        }
        simbolos.put(simbolo.nombre, simbolo);
    }

    public Simbolo obtener(String nombre, int linea, int columna) throws Exception {
        if (!simbolos.containsKey(nombre)) {
            throw new Exception("Error Semántico [Línea " + linea + ", Columna " + columna + "]: " +
                    "El identificador '" + nombre + "' no ha sido declarado.");
        }
        return simbolos.get(nombre);
    }

    public boolean existe(String nombre) {
        return simbolos.containsKey(nombre);
    }

    public Map<String, Simbolo> getSimbolos() {
        return simbolos;
    }

    public void imprimir() {
        System.out.println("--- TABLA DE SÍMBOLOS ---");
        for (Map.Entry<String, Simbolo> e : simbolos.entrySet()) {
            Simbolo s = e.getValue();
            System.out.println("  " + s.nombre + " → " + s.tipoDeclaracion + " | campos: " + s.campos);
        }
        System.out.println("-------------------------");
    }
}