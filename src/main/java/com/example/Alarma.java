package com.example;
public class Alarma {
   private String id;
    private boolean activada;

    public Alarma(String id, boolean activada) {
        this.id = id;
        this.activada = activada;
    }

    public void activar() {
        activada = true;
    }

    public void desactivar() {
        activada = false;
    }

    public void invertirEstado() {
        activada = !activada;
    }

    public String consultarEstado() {
        if (activada) {
            return "ACTIVADA";
        } else {
            return "DESACTIVADA";
        }
    }

    public String getId() {
        return id;
    }

    public boolean isActivada() {
        return activada;
    }  
}
