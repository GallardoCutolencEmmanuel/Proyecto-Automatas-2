package com.example;
public class Ventilador {
  private String id;
    private boolean encendido;

    public Ventilador(String id, boolean encendido) {
        this.id = id;
        this.encendido = encendido;
    }

    public void encender() {
        encendido = true;
    }

    public void apagar() {
        encendido = false;
    }

    public void invertirEstado() {
        encendido = !encendido;
    }

    public String consultarEstado() {
        if (encendido) {
            return "ENCENDIDO";
        } else {
            return "APAGADO";
        }
    }

    public String getId() {
        return id;
    }

    public boolean isEncendido() {
        return encendido;
    }  
}
