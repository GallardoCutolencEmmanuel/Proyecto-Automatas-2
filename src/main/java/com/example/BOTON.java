package com.example;

import java.util.ArrayList;
import java.util.List;

public class BOTON {

    private String id;
    private String estado;
    private List<LED> dispositivos;

    // Constructor con ID y estado inicial
    public BOTON(String id, String estado) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Error semántico: El botón debe tener un identificador."
            );
        }

        this.id = id;
        this.dispositivos = new ArrayList<>();
        setEstado(estado);
    }

    // Constructor con estado INACTIVO por defecto
    public BOTON(String id) {
        this(id, "INACTIVO");
    }

    // Enlazar un LED al botón
    public String enlazar(LED led) {
        if (led == null) {
            throw new IllegalArgumentException(
                "Error semántico: No se puede enlazar un dispositivo nulo."
            );
        }

        if (dispositivos.contains(led)) {
            throw new IllegalArgumentException(
                "Error semántico: El LED '" + led.getId() +
                "' ya está enlazado al botón '" + id + "'."
            );
        }

        dispositivos.add(led);

        String salida = "[ENLACE] El botón " + id +
                        " controla al LED " + led.getId();

        System.out.println(salida);
        return salida;
    }

    // Desenlazar un LED del botón
    public String desenlazar(LED led) {
        if (led == null || !dispositivos.contains(led)) {
            throw new IllegalArgumentException(
                "Error semántico: El dispositivo no está enlazado al botón '" + id + "'."
            );
        }

        dispositivos.remove(led);

        String salida = "[DESENLACE] El LED " + led.getId() +
                        " dejó de estar controlado por el botón " + id;

        System.out.println(salida);
        return salida;
    }

    // Pulsar el botón y cambiar individualmente el estado de cada LED
    public String pulsar() {
        if (dispositivos.isEmpty()) {
            throw new IllegalArgumentException(
                "Error semántico: El botón '" + id + "' no tiene dispositivos enlazados."
            );
        }

        estado = "ACTIVO";

        StringBuilder salida = new StringBuilder(
            "[BOTÓN PULSADO] " + id + "\n"
        );

        for (LED led : dispositivos) {
            if (led.getEstado().equals("ENCENDIDO")) {
                salida.append(led.apagar()).append("\n");
            } else {
                salida.append(led.encender()).append("\n");
            }
        }

        estado = "INACTIVO";

        String resultado = salida.toString();
        System.out.println(resultado);
        return resultado;
    }

    // Consultar información del botón y sus dispositivos
    public String consultar() {
        StringBuilder salida = new StringBuilder();

        salida.append("BOTÓN: ").append(id);
        salida.append(" | Estado: ").append(estado);
        salida.append("\nDispositivos enlazados:\n");

        if (dispositivos.isEmpty()) {
            salida.append("Ninguno");
        } else {
            for (LED led : dispositivos) {
                salida.append("- ").append(led.consultarEstado()).append("\n");
            }
        }

        return salida.toString();
    }

    // Validar estado del botón
    public void setEstado(String estado) {
        if (estado == null ||
            (!estado.equalsIgnoreCase("ACTIVO") &&
             !estado.equalsIgnoreCase("INACTIVO"))) {

            throw new IllegalArgumentException(
                "Error semántico: El botón '" + id +
                "' solo puede tener los estados ACTIVO o INACTIVO."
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

    public List<LED> getDispositivos() {
        return new ArrayList<>(dispositivos);
    }

    @Override
    public String toString() {
        return "ID: " + id +
               " | Estado: " + estado +
               " | Dispositivos enlazados: " + dispositivos.size();
    }
}