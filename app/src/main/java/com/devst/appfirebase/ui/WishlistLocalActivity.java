package com.devst.appfirebase.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.devst.appfirebase.R;
import com.devst.appfirebase.model.JuegoDeseado;
import com.devst.appfirebase.repositorio.WishlistSQLiteHelper;

import java.util.List;

// Pantalla 5: Lista de deseos local en SQLite (funciona 100% sin internet)
public class WishlistLocalActivity extends AppCompatActivity {

    private EditText etWishTitulo, etWishPrecio;
    private Spinner spWishPlataforma;
    private Button btnWishGuardar, btnWishCancelarEdicion, btnWishVolver;
    private RecyclerView rvWishlist;
    private TextView tvWishVacio;

    private WishlistSQLiteHelper sqliteHelper;
    private WishlistAdapter adapter;
    private Integer idEnEdicion = null;

    private final String[] plataformas = {"PlayStation 5", "PlayStation 4", "Xbox Series X/S", "Nintendo Switch", "PC Steam"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wishlist_local);

        sqliteHelper = new WishlistSQLiteHelper(this);

        etWishTitulo = findViewById(R.id.etWishTitulo);
        spWishPlataforma = findViewById(R.id.spWishPlataforma);
        etWishPrecio = findViewById(R.id.etWishPrecio);
        btnWishGuardar = findViewById(R.id.btnWishGuardar);
        btnWishCancelarEdicion = findViewById(R.id.btnWishCancelarEdicion);
        btnWishVolver = findViewById(R.id.btnWishVolver);
        rvWishlist = findViewById(R.id.rvWishlist);
        tvWishVacio = findViewById(R.id.tvWishVacio);

        ArrayAdapter<String> spAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, plataformas);
        spWishPlataforma.setAdapter(spAdapter);

        rvWishlist.setLayoutManager(new LinearLayoutManager(this));
        adapter = new WishlistAdapter(new WishlistAdapter.OnWishListener() {
            @Override
            public void onEditar(JuegoDeseado item) {
                idEnEdicion = item.getId();
                etWishTitulo.setText(item.getTitulo());
                etWishPrecio.setText(String.valueOf(item.getPrecioEstimado()));
                btnWishGuardar.setText("Actualizar");
                btnWishCancelarEdicion.setVisibility(View.VISIBLE);

                for (int i = 0; i < plataformas.length; i++) {
                    if (plataformas[i].equalsIgnoreCase(item.getPlataforma())) {
                        spWishPlataforma.setSelection(i);
                        break;
                    }
                }
            }

            @Override
            public void onEliminar(JuegoDeseado item) {
                new AlertDialog.Builder(WishlistLocalActivity.this)
                        .setTitle("Eliminar de Wishlist")
                        .setMessage("¿Borrar \"" + item.getTitulo() + "\" de la base de datos local?")
                        .setPositiveButton("Eliminar", (d, w) -> {
                            sqliteHelper.eliminar(item.getId());
                            cargarListaLocal();
                            Toast.makeText(WishlistLocalActivity.this, "Eliminado de SQLite", Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("Cancelar", null)
                        .show();
            }
        });
        rvWishlist.setAdapter(adapter);

        btnWishGuardar.setOnClickListener(v -> guardarOActualizar());
        btnWishCancelarEdicion.setOnClickListener(v -> limpiarFormulario());
        btnWishVolver.setOnClickListener(v -> finish());

        cargarListaLocal();
    }

    private void guardarOActualizar() {
        String titulo = etWishTitulo.getText().toString().trim();
        String plataforma = spWishPlataforma.getSelectedItem().toString();
        String precioStr = etWishPrecio.getText().toString().trim();

        if (titulo.isEmpty() || precioStr.isEmpty()) {
            Toast.makeText(this, "Ingresa título y precio estimado", Toast.LENGTH_SHORT).show();
            return;
        }

        int precio;
        try {
            precio = Integer.parseInt(precioStr);
            if (precio <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Ingresa un precio numérico válido mayor a 0", Toast.LENGTH_SHORT).show();
            return;
        }

        if (idEnEdicion == null) {
            if (sqliteHelper.existeDuplicado(titulo, plataforma)) {
                Toast.makeText(this, "Ese juego ya está en tu lista para " + plataforma, Toast.LENGTH_SHORT).show();
                return;
            }
            if (sqliteHelper.insertar(titulo, plataforma, precio)) {
                Toast.makeText(this, "Guardado en SQLite (sin conexión)", Toast.LENGTH_SHORT).show();
            }
        } else {
            if (sqliteHelper.actualizar(idEnEdicion, titulo, plataforma, precio)) {
                Toast.makeText(this, "Actualizado en SQLite", Toast.LENGTH_SHORT).show();
            }
        }

        limpiarFormulario();
        cargarListaLocal();
    }

    private void cargarListaLocal() {
        List<JuegoDeseado> lista = sqliteHelper.listarTodos();
        adapter.actualizar(lista);
        tvWishVacio.setVisibility(lista.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void limpiarFormulario() {
        idEnEdicion = null;
        etWishTitulo.setText("");
        etWishPrecio.setText("");
        btnWishGuardar.setText("Guardar Local");
        btnWishCancelarEdicion.setVisibility(View.GONE);
    }
}