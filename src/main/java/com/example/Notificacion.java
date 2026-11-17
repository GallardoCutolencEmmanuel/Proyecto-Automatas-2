package com.example;

public class Notificacion {
    private String id;
    private String mensaje;

    public Notificacion(String id, String mensaje) {
        this.id = id;
        this.mensaje = mensaje;
    }

    public Notificacion(String mensaje) {
        this.id = "DIRECTO";
        this.mensaje = mensaje;
    }

    public String notificar() {
        String salida = "[NOTIFICACIÓN - " + this.id + "]: " + this.mensaje;
        System.out.println(salida);
        return salida;
    }

    public static String notificarDirecto(String mensajeDirecto) {
        String salida = "[NOTIFICACIÓN]: " + mensajeDirecto;
        System.out.println(salida);
        return salida;
    }

    public String getId() {
        return id;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    @Override
    public String toString() {
        return "ID: " + id + " | Mensaje: \"" + mensaje + "\"";
    }
}
