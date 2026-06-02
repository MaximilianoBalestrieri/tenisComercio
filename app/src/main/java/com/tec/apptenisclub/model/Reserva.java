package com.tec.apptenisclub.model;


public class Reserva {
    public String cancha;
    public String fecha;
    public String hora;
    private boolean pasada;

    // Constructor: El "molde" para crear la reserva
    public Reserva(String cancha, String fecha, String hora, boolean pasada) {
        this.cancha = cancha;
        this.fecha = fecha;
        this.hora = hora;
        this.pasada = pasada;
    }

    // Getters: Para que el Adapter pueda leer los datos
    public String getNombreCancha() { return cancha; }
    public String getFecha() { return fecha; }
    public String getHora() { return hora; }
    public boolean isPasada() { return pasada; }
}