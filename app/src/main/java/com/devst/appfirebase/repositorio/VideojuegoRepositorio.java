package com.devst.appfirebase.repositorio;

import com.devst.appfirebase.model.Videojuego;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

// Clase encargada de hablar con la base de datos en la nube (Cloud Firestore)
public class VideojuegoRepositorio {

    private static final String COLLECTION_NAME = "videojuegos";
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    public interface OnOperationCallback {
        void onSuccess(String message);
        void onError(String error);
    }

    public interface OnListarCallback {
        void onLoaded(List<Videojuego> lista);
        void onError(String error);
    }

    // Guarda un juego nuevo validando primero que no exista otro con el mismo ID en la nube
    public void guardar(Videojuego juego, OnOperationCallback callback) {
        db.collection(COLLECTION_NAME)
                .document(juego.getId())
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        callback.onError("Ya existe un registro con el ID: " + juego.getId());
                    } else {
                        db.collection(COLLECTION_NAME)
                                .document(juego.getId())
                                .set(juego)
                                .addOnSuccessListener(aVoid -> callback.onSuccess("Videojuego guardado en la nube"))
                                .addOnFailureListener(e -> callback.onError("Error al guardar: " + e.getMessage()));
                    }
                })
                .addOnFailureListener(e -> callback.onError("Error de conexión: " + e.getMessage()));
    }

    // Actualiza un juego existente verificando que pertenezca al usuario conectado
    public void actualizar(Videojuego juego, OnOperationCallback callback) {
        db.collection(COLLECTION_NAME)
                .document(juego.getId())
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        db.collection(COLLECTION_NAME)
                                .document(juego.getId())
                                .set(juego)
                                .addOnSuccessListener(aVoid -> callback.onSuccess("Videojuego actualizado con éxito"))
                                .addOnFailureListener(e -> callback.onError("Error al actualizar: " + e.getMessage()));
                    } else {
                        callback.onError("El ID no existe en la base de datos");
                    }
                })
                .addOnFailureListener(e -> callback.onError("Error al verificar ID: " + e.getMessage()));
    }

    // Elimina el registro en Firestore
    public void eliminar(String id, OnOperationCallback callback) {
        db.collection(COLLECTION_NAME)
                .document(id)
                .delete()
                .addOnSuccessListener(aVoid -> callback.onSuccess("Videojuego eliminado de la nube"))
                .addOnFailureListener(e -> callback.onError("Error al eliminar: " + e.getMessage()));
    }

    // Lista únicamente los videojuegos que pertenecen al usuario autenticado (uidUsuario)
    public void listarPorUsuario(String uidUsuario, OnListarCallback callback) {
        db.collection(COLLECTION_NAME)
                .whereEqualTo("uidUsuario", uidUsuario)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Videojuego> lista = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Videojuego v = doc.toObject(Videojuego.class);
                        lista.add(v);
                    }
                    callback.onLoaded(lista);
                })
                .addOnFailureListener(e -> callback.onError("Error al cargar lista: " + e.getMessage()));
    }
}