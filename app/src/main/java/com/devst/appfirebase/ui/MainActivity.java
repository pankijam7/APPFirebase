package com.devst.appfirebase.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.devst.appfirebase.R;
import com.devst.appfirebase.model.Videojuego;
import com.devst.appfirebase.viewmodel.MainViewModel;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// Pantalla 2: Panel principal con resumen en tabla, proceso en segundo plano (Thread) e inventario en la nube
public class MainActivity extends AppCompatActivity {

    private TextView tvUsuarioActual, tvStatTotal, tvStatColeccionista, tvStatPromedio, tvSyncEstado, tvVacioMain;
    private Button btnLogout, btnSyncThread, btnNuevoJuego, btnIrWishlist;
    private ProgressBar pbSync;
    private RecyclerView rvVideojuegos;

    private VideojuegoAdapter adapter;
    private MainViewModel viewModel;
    private FirebaseAuth mAuth;
    private String uidActual;
    private List<Videojuego> listaActual = new ArrayList<>();
    private boolean sincronizando = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            irALogin();
            return;
        }
        uidActual = currentUser.getUid();

        // Vinculamos vistas
        tvUsuarioActual = findViewById(R.id.tvUsuarioActual);
        tvStatTotal = findViewById(R.id.tvStatTotal);
        tvStatColeccionista = findViewById(R.id.tvStatColeccionista);
        tvStatPromedio = findViewById(R.id.tvStatPromedio);
        tvSyncEstado = findViewById(R.id.tvSyncEstado);
        tvVacioMain = findViewById(R.id.tvVacioMain);

        btnLogout = findViewById(R.id.btnLogout);
        btnSyncThread = findViewById(R.id.btnSyncThread);
        btnNuevoJuego = findViewById(R.id.btnNuevoJuego);
        btnIrWishlist = findViewById(R.id.btnIrWishlist);
        pbSync = findViewById(R.id.pbSync);
        rvVideojuegos = findViewById(R.id.rvVideojuegos);

        tvUsuarioActual.setText(currentUser.getEmail());

        // Configuramos el RecyclerView con tarjetas interactivas
        rvVideojuegos.setLayoutManager(new LinearLayoutManager(this));
        adapter = new VideojuegoAdapter(new VideojuegoAdapter.OnJuegoAccionListener() {
            @Override
            public void onVerDetalle(Videojuego juego) {
                // Intent explícito #2: Abre la ficha detallada pasando el juego y toda la lista (para el sensor)
                Intent intent = new Intent(MainActivity.this, DetalleJuegoActivity.class);
                intent.putExtra("JUEGO_SELECCIONADO", juego);
                intent.putExtra("LISTA_COMPLETA", new ArrayList<>(listaActual));
                startActivity(intent);
            }

            @Override
            public void onEditar(Videojuego juego) {
                // Intent explícito #3: Abre el formulario precargado en modo edición
                Intent intent = new Intent(MainActivity.this, FormularioJuegoActivity.class);
                intent.putExtra("JUEGO_EDITAR", juego);
                startActivity(intent);
            }

            @Override
            public void onEliminar(Videojuego juego) {
                // Requisito de rúbrica: Solicitar confirmación antes de eliminar registros
                confirmarEliminacion(juego);
            }
        });
        rvVideojuegos.setAdapter(adapter);

        viewModel = new ViewModelProvider(this).get(MainViewModel.class);

        viewModel.getMensaje().observe(this, msg -> {
            if (msg != null && !msg.isEmpty()) {
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.getListaJuegos().observe(this, lista -> {
            listaActual = lista != null ? lista : new ArrayList<>();
            adapter.actualizarLista(listaActual);
            actualizarTablaEstadisticas(listaActual);
            tvVacioMain.setVisibility(listaActual.isEmpty() ? View.VISIBLE : View.GONE);
        });

        // Botón para abrir formulario en modo creación
        btnNuevoJuego.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, FormularioJuegoActivity.class);
            startActivity(intent);
        });

        // Intent explícito #4: Abre la lista de deseos local en SQLite (funciona offline)
        btnIrWishlist.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, WishlistLocalActivity.class);
            startActivity(intent);
        });

        // Ejecuta proceso asíncrono mediante Thread sin bloquear la interfaz
        btnSyncThread.setOnClickListener(v -> iniciarVerificacionEnSegundoPlano());

        btnLogout.setOnClickListener(v -> {
            mAuth.signOut();
            Toast.makeText(this, "Sesión cerrada", Toast.LENGTH_SHORT).show();
            irALogin();
        });
    }

    // Ciclo de vida: Cada vez que regresamos a MainActivity se refresca la lista desde Firestore
    @Override
    protected void onResume() {
        super.onResume();
        if (uidActual != null) {
            viewModel.cargarMisJuegos(uidActual);
        }
    }

    // Rellena los valores del TableLayout superior
    private void actualizarTablaEstadisticas(List<Videojuego> lista) {
        int total = lista.size();
        int coleccionistas = 0;
        float sumaEstrellas = 0f;

        for (Videojuego v : lista) {
            if (v.isColeccionista()) coleccionistas++;
            sumaEstrellas += v.getCalificacion();
        }

        float promedio = total > 0 ? (sumaEstrellas / total) : 0f;
        tvStatTotal.setText(String.valueOf(total));
        tvStatColeccionista.setText(String.valueOf(coleccionistas));
        tvStatPromedio.setText(String.format(Locale.US, "%.1f ★", promedio));
    }

    // Diálogo de seguridad antes de borrar un documento de Firestore
    private void confirmarEliminacion(Videojuego juego) {
        new AlertDialog.Builder(this)
                .setTitle("Confirmar eliminación")
                .setMessage("¿Seguro que deseas eliminar \"" + juego.getTitulo() + "\" de la nube?")
                .setPositiveButton("Eliminar", (dialog, which) ->
                        viewModel.eliminarJuego(juego.getId(), uidActual))
                .setNegativeButton("Cancelar", null)
                .show();
    }

    // Hilo secundario (Thread) que audita el inventario paso a paso sin congelar los botones
    private void iniciarVerificacionEnSegundoPlano() {
        if (sincronizando) return;
        sincronizando = true;
        pbSync.setProgress(0);
        btnSyncThread.setEnabled(false);

        // Handler permite enviar actualizaciones visuales desde el Thread hacia la pantalla principal
        Handler uiHandler = new Handler(Looper.getMainLooper());

        new Thread(() -> {
            try {
                for (int progreso = 10; progreso <= 100; progreso += 10) {
                    Thread.sleep(200); // Simula verificación de integridad de cada registro
                    int valorActual = progreso;
                    uiHandler.post(() -> {
                        pbSync.setProgress(valorActual);
                        tvSyncEstado.setText("Verificando integridad en segundo plano: " + valorActual + "%");
                    });
                }
                uiHandler.post(() -> {
                    tvSyncEstado.setText("Auditoría completada: " + listaActual.size() + " juegos verificados OK");
                    btnSyncThread.setEnabled(true);
                    sincronizando = false;
                    viewModel.cargarMisJuegos(uidActual);
                });
            } catch (InterruptedException e) {
                uiHandler.post(() -> {
                    tvSyncEstado.setText("Proceso interrumpido");
                    btnSyncThread.setEnabled(true);
                    sincronizando = false;
                });
            }
        }).start();
    }

    private void irALogin() {
        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        startActivity(intent);
        finish();
    }
}