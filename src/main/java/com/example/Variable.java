package com.example;

public class Variable{

    private int entero;
    private double decimal;
    private String texto;
    private Boolean booleano;
    private String cadena;

    public Variable(String cadena, String tipo){
        setVariable(cadena,tipo);
    }


    public void setVariable(String cadena, String tipo){
        if(tipo.equals("ENTERO")){
            entero=Integer.parseInt(cadena);
        }else if(tipo.equals("DECIMAL")){
            decimal=Double.parseDouble(cadena);
        }else if(tipo.equals("BOOLEANO")){
            booleano=Boolean.parseBoolean(cadena);
        }else{
            texto=cadena;
        }
    }

    public int getEntero(){
        return entero;
    }
    public double getDecimal(){
        return decimal;
    }
    public Boolean getBooleano(){
        return booleano;
    }
    public String getTexto(){
        return texto;
    }

    public double sumar(double n1, double n2){
        return (n1+n2);
    }

    public String concatenar(String n1, String n2){
        return (n1+n2);
    }
}