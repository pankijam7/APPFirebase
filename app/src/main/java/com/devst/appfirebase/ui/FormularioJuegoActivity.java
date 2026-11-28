package com.devst.appfirebase.ui;

import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.RatingBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.devst.appfirebase.R;
import com.devst.appfirebase.model.Videojuego;
import com.devst.appfirebase.viewmodel.MainViewModel;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

// Pantalla 3: Formulario completo para registrar o modificar videojuegos en Firestore
public class FormularioJuegoActivity extends AppCompatActivity {

    private TextView tvTituloForm;
    private EditText etFormId, etFormTitulo, etFormGenero;
    private Spinner spFormPlataforma;
    private RadioGroup rgFormEstado;
    private RadioButton rbNuevo, rbUsado;
    private RatingBar rbFormCalificacion;
    private CheckBox cbFormColeccionista;
    private Button btnFormGuardar, btnFormCancelar;

    private MainViewModel viewModel;
    private String uidActual;
    private boolean modoEdicion = false;

    private final String[] plataformas = {"PlayStation 5", "PlayStation 4", "Xbox Series X/S", "Nintendo Switch", "PC Steam"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_formulario_juego);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            finish();
            return;
        }
        uidActual = user.getUid();

        tvTituloForm = findViewById(R.id.tvTituloForm);
        etFormId = findViewById(R.id.etFormId);
        etFormTitulo = findViewById(R.id.etFormTitulo);
        spFormPlataforma = findViewById(R.id.spFormPlataforma);
        etFormGenero = findViewById(R.id.etFormGenero);
        rgFormEstado = findViewById(R.id.rgFormEstado);
        rbNuevo = findViewById(R.id.rbNuevo);
        rbUsado = findViewById(R.id.rbUsado);
        rbFormCalificacion = findViewById(R.id.rbFormCalificacion);
        cbFormColeccionista = findViewById(R.id.cbFormColeccionista);
        btnFormGuardar = findViewById(R.id.btnFormGuardar);
        btnFormCancelar = findViewById(R.id.btnFormCancelar);

        // Cargamos opciones en el Spinner
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, plataformas);
        spFormPlataforma.setAdapter(spinnerAdapter);

        // Revisamos si recibimos un juego para editar desde MainActivity
        Videojuego juegoEditar = (Videojuego) getIntent().getSerializableExtra("JUEGO_EDITAR");
        if (juegoEditar != null) {
            modoEdicion = true;
            tvTituloForm.setText("Editar Videojuego");
            etFormId.setText(juegoEditar.getId());
            etFormId.setEnabled(false); // Bloqueamos el ID porque es la clave del documento
            etFormTitulo.setText(juegoEditar.getTitulo());
            etFormGenero.setText(juegoEditar.getGenero());
            rbFormCalificacion.setRating(juegoEditar.getCalificacion());
            cbFormColeccionista.setChecked(juegoEditar.isColeccionista());

            if ("Digital".equalsIgnoreCase(juegoEditar.getEstado())) {
                rbUsado.setChecked(true);
            } else {
                rbNuevo.setChecked(true);
            }

            for (int i = 0; i < plataformas.length; i++) {
                if (plataformas[i].equalsIgnoreCase(juegoEditar.getPlataforma())) {
                    spFormPlataforma.setSelection(i);
                    break;
                }
            }
        }

        viewModel = new ViewModelProvider(this).get(MainViewModel.class);

        viewModel.getMensaje().observe(this, msg -> {
            if (msg != null) Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
        });

        viewModel.getOperacionExitosa().observe(this, exito -> {
            if (Boolean.TRUE.equals(exito)) {
                reproducirSonidoConfirmacion();
                finish(); // Vuelve automáticamente a MainActivity
            }
        });

        btnFormGuardar.setOnClickListener(v -> procesarGuardado());
        btnFormCancelar.setOnClickListener(v -> finish());
    }

    private void procesarGuardado() {
        String id = etFormId.getText().toString().trim();
        String titulo = etFormTitulo.getText().toString().trim();
        String plataforma = spFormPlataforma.getSelectedItem().toString();
        String genero = etFormGenero.getText().toString().trim();
        String estado = rbUsado.isChecked() ? "Digital" : "Físico";
        float calificacion = rbFormCalificacion.getRating();
        boolean coleccionista = cbFormColeccionista.isChecked();

        // Validaciones de seguridad y formato
        if (id.isEmpty() || titulo.isEmpty() || genero.isEmpty()) {
            Toast.makeText(this, "Completa ID, título y género", Toast.LENGTH_SHORT).show();
            return;
        }
        if (id.contains("/") || id.contains(" ")) {
            Toast.makeText(this, "El ID no debe tener espacios ni barras '/'", Toast.LENGTH_SHORT).show();
            return;
        }
        if (calificacion == 0f) {
            Toast.makeText(this, "Selecciona al menos 1 estrella", Toast.LENGTH_SHORT).show();
            return;
        }

        Videojuego juego = new Videojuego(id, titulo, plataforma, genero, estado, calificacion, coleccionista, uidActual);

        if (modoEdicion) {
            viewModel.actualizarJuego(juego);
        } else {
            viewModel.guardarJuego(juego);
        }
    }

    // Elemento multimedia (Audio): Tono corto al guardar correctamente
    private void reproducirSonidoConfirmacion() {
        try {
            ToneGenerator toneGen = new ToneGenerator(AudioManager.STREAM_NOTIFICATION, 80);
            toneGen.startTone(ToneGenerator.TONE_PROP_ACK, 200);
        } catch (Exception ignored) {
        }
    }
}