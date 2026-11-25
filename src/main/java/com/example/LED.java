package com.example;

public class LED {

    private String id;
    private String estado;

    // Constructor con ID y estado inicial
    public LED(String id, String estado) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Error semántico: El LED debe tener un identificador.");
        }

        this.id = id;
        setEstado(estado);
    }

    // Constructor con estado inicial APAGADO por defecto
    public LED(String id) {
        this(id, "APAGADO");
    }

    // Encender el LED
    public String encender() {
        this.estado = "ENCENDIDO";
        String salida = "[LED ENCENDIDO] " + this.id;
        System.out.println(salida);
        return salida;
    }

    // Apagar el LED
    public String apagar() {
        this.estado = "APAGADO";
        String salida = "[LED APAGADO] " + this.id;
        System.out.println(salida);
        return salida;
    }

    // Consultar el estado actual
    public String consultarEstado() {
        return "LED: " + this.id + " | Estado: " + this.estado;
    }

    // Validar y modificar el estado
    public void setEstado(String estado) {
        if (estado == null ||
            (!estado.equalsIgnoreCase("ENCENDIDO") &&
             !estado.equalsIgnoreCase("APAGADO"))) {

            throw new IllegalArgumentException(
                "Error semántico: El LED '" + id +
                "' solo puede tener los estados ENCENDIDO o APAGADO."
            );
        }

        this.estado = estado.toUpperCase();
    }

    public String getId() {
        return id;
    }

    public String getEstado() {
        return estado;
    }

    @Override
    public String toString() {
        return "ID: " + id + " | Estado: " + estado;
    }
}