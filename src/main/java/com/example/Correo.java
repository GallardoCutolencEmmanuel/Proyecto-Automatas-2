package com.example;

public class Correo {
    private String id;
    private String destino;

    public Correo(String id, String destino) {
        this.id = id;
        this.destino = destino;
    }

    public Correo(String destino) {
        this.id = "SIN_ID";
        this.destino = destino;
    }

    public boolean esCorreoValido() {
        return destino != null && destino.contains("@") && destino.contains(".");
    }

    public String enviar(String mensaje) {
        if (!esCorreoValido()) {
            throw new IllegalArgumentException("Error semántico: La dirección '" + destino + "' no es válida.");
        }
        String salida = "[CORREO ENVIADO] Para: " + this.destino + " (" + this.id + ") | Mensaje: \"" + mensaje + "\"";
        System.out.println(salida);
        return salida;
    }

    public String getId() {
        return id;
    }

    public String getDestino() {
        return destino;
    }

    public void setDestino(String destino) {
        this.destino = destino;
    }

    @Override
    public String toString() {
        return "ID: " + id + " | Destino: " + destino;
    }
}
