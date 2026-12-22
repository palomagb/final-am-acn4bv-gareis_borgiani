package com.palomagb.petcaretracker.model;

public class ActividadMascota {
    private String hora;
    private String descripcion;
    private long timestamp;

    public ActividadMascota() {} // obligatorio para Firestore

    public ActividadMascota(String hora, String descripcion, long timestamp) {
        this.hora = hora;
        this.descripcion = descripcion;
        this.timestamp = timestamp;
    }

    public String getHora() { return hora; }
    public String getDescripcion() { return descripcion; }
    public long getTimestamp() { return timestamp; }
}