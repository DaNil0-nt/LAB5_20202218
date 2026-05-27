package com.example.lab4_20202218;

import java.io.Serializable;
public class Evento implements Serializable {
    private String id;
    private String nombre;
    private long fechaMilisegundos;
    private String hora;
    private boolean esAnual;
    private int diasAvisoPrevio;

    public Evento(String id, String nombre, long fechaMilisegundos, String hora, boolean esAnual, int diasAvisoPrevio) {
        this.id = id;
        this.nombre = nombre;
        this.fechaMilisegundos = fechaMilisegundos;
        this.hora = hora;
        this.esAnual = esAnual;
        this.diasAvisoPrevio = diasAvisoPrevio;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public long getFechaMilisegundos() {
        return fechaMilisegundos;
    }

    public void setFechaMilisegundos(long fechaMilisegundos) {
        this.fechaMilisegundos = fechaMilisegundos;
    }

    public String getHora() {
        return hora;
    }

    public void setHora(String hora) {
        this.hora = hora;
    }

    public boolean isEsAnual() {
        return esAnual;
    }

    public void setEsAnual(boolean esAnual) {
        this.esAnual = esAnual;
    }

    public int getDiasAvisoPrevio() {
        return diasAvisoPrevio;
    }

    public void setDiasAvisoPrevio(int diasAvisoPrevio) {
        this.diasAvisoPrevio = diasAvisoPrevio;
    }
}