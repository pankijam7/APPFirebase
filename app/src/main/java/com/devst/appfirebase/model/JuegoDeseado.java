package com.devst.appfirebase.model;

// Modelo para los videojuegos que queremos comprar y guardamos localmente en SQLite (sin internet)
public class JuegoDeseado {
    private int id;                 // ID automático que genera SQLite
    private String titulo;          // Nombre del juego buscado
    private String plataforma;      // Consola deseada
    private int precioEstimado;     // Presupuesto en pesos

    public JuegoDeseado(int id, String titulo, String plataforma, int precioEstimado) {
        this.id = id;
        this.titulo = titulo;
        this.plataforma = plataforma;
        this.precioEstimado = precioEstimado;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getPlataforma() { return plataforma; }
    public void setPlataforma(String plataforma) { this.plataforma = plataforma; }

    public int getPrecioEstimado() { return precioEstimado; }
    public void setPrecioEstimado(int precioEstimado) { this.precioEstimado = precioEstimado; }
}