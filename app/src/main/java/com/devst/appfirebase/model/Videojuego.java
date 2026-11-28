package com.devst.appfirebase.model;

import java.io.Serializable;

// Implementamos Serializable para poder mandar un objeto Videojuego completo entre pantallas con Intent
public class Videojuego implements Serializable {
    private String id;
    private String titulo;
    private String plataforma;
    private String genero;
    private String estado;          // "Físico" o "Digital" (viene de RadioButton)
    private float calificacion;     // Puntaje de 1 a 5 estrellas (viene de RatingBar)
    private boolean coleccionista;  // true si es edición especial (viene de CheckBox)
    private String uidUsuario;      // ID del usuario dueño del juego en Firebase

    // Constructor vacío obligatorio para que Firestore pueda reconstruir el objeto al leerlo
    public Videojuego() {
    }

    // Constructor completo usado al guardar o editar un juego desde el formulario
    public Videojuego(String id, String titulo, String plataforma, String genero,
                      String estado, float calificacion, boolean coleccionista, String uidUsuario) {
        this.id = id;
        this.titulo = titulo;
        this.plataforma = plataforma;
        this.genero = genero;
        this.estado = estado;
        this.calificacion = calificacion;
        this.coleccionista = coleccionista;
        this.uidUsuario = uidUsuario;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getPlataforma() { return plataforma; }
    public void setPlataforma(String plataforma) { this.plataforma = plataforma; }

    public String getGenero() { return genero; }
    public void setGenero(String genero) { this.genero = genero; }

    public String getEstado() { return estado != null ? estado : "Físico"; }
    public void setEstado(String estado) { this.estado = estado; }

    public float getCalificacion() { return calificacion; }
    public void setCalificacion(float calificacion) { this.calificacion = calificacion; }

    public boolean isColeccionista() { return coleccionista; }
    public void setColeccionista(boolean coleccionista) { this.coleccionista = coleccionista; }

    public String getUidUsuario() { return uidUsuario; }
    public void setUidUsuario(String uidUsuario) { this.uidUsuario = uidUsuario; }
}