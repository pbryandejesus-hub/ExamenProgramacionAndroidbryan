package com.example.examenprogramacionbryan.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "logs_app")
public class LogApp {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String fechaHora;
    public String descripcion;
    public String claseOrigen;
    public String operationId;

    public LogApp(String fechaHora, String descripcion, String claseOrigen, String operationId) {
        this.fechaHora = fechaHora;
        this.descripcion = descripcion;
        this.claseOrigen = claseOrigen;
        this.operationId = operationId;
    }

    // Getters
    public String getFechaHora() {
        return fechaHora;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getClaseOrigen() {
        return claseOrigen;
    }

    public String getOperationId() {
        return operationId;
    }
}
