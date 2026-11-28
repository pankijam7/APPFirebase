package com.devst.appfirebase.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.devst.appfirebase.model.Videojuego;
import com.devst.appfirebase.repositorio.VideojuegoRepositorio;

import java.util.List;

// Intermediario entre las pantallas (UI) y Firestore para mantener los datos limpios
public class MainViewModel extends ViewModel {

    private final VideojuegoRepositorio repositorio = new VideojuegoRepositorio();

    private final MutableLiveData<String> mensaje = new MutableLiveData<>();
    private final MutableLiveData<Boolean> operacionExitosa = new MutableLiveData<>();
    private final MutableLiveData<List<Videojuego>> listaJuegos = new MutableLiveData<>();

    public LiveData<String> getMensaje() { return mensaje; }
    public LiveData<Boolean> getOperacionExitosa() { return operacionExitosa; }
    public LiveData<List<Videojuego>> getListaJuegos() { return listaJuegos; }

    public void guardarJuego(Videojuego nuevo) {
        repositorio.guardar(nuevo, new VideojuegoRepositorio.OnOperationCallback() {
            @Override
            public void onSuccess(String msg) {
                mensaje.setValue(msg);
                operacionExitosa.setValue(true);
            }

            @Override
            public void onError(String err) {
                mensaje.setValue(err);
                operacionExitosa.setValue(false);
            }
        });
    }

    public void actualizarJuego(Videojuego actualizado) {
        repositorio.actualizar(actualizado, new VideojuegoRepositorio.OnOperationCallback() {
            @Override
            public void onSuccess(String msg) {
                mensaje.setValue(msg);
                operacionExitosa.setValue(true);
            }

            @Override
            public void onError(String err) {
                mensaje.setValue(err);
                operacionExitosa.setValue(false);
            }
        });
    }

    public void eliminarJuego(String id, String uid) {
        repositorio.eliminar(id, new VideojuegoRepositorio.OnOperationCallback() {
            @Override
            public void onSuccess(String msg) {
                mensaje.setValue(msg);
                cargarMisJuegos(uid);
            }

            @Override
            public void onError(String err) {
                mensaje.setValue(err);
            }
        });
    }

    public void cargarMisJuegos(String uid) {
        repositorio.listarPorUsuario(uid, new VideojuegoRepositorio.OnListarCallback() {
            @Override
            public void onLoaded(List<Videojuego> lista) {
                listaJuegos.setValue(lista);
            }

            @Override
            public void onError(String err) {
                mensaje.setValue(err);
            }
        });
    }
}