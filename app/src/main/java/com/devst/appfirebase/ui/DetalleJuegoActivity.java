package com.devst.appfirebase.ui;

import android.Manifest;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;

import com.devst.appfirebase.R;
import com.devst.appfirebase.model.Videojuego;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import org.osmdroid.config.Configuration;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

import java.util.ArrayList;
import java.util.Locale;
import java.util.Random;

// Pantalla 4: Ficha del juego + Sensor Acelerómetro + GPS/Mapa + Multimedia + 5 Intents implícitos
public class DetalleJuegoActivity extends AppCompatActivity implements SensorEventListener {

    private static final int CODIGO_PERMISO_GPS = 101;

    private TextView tvDetTitulo, tvDetInfo, tvDetSensor, tvDetCoordenadas;
    private RatingBar rbDetEstrellas;
    private CardView cardSensorResultado;
    private MapView mapViewTienda;
    private Button btnDetCompartir, btnDetYoutube, btnDetMapa, btnDetLlamar, btnDetCorreo, btnDetVolver;

    private Videojuego juegoActual;
    private ArrayList<Videojuego> listaCompleta;

    // Variables del sensor acelerómetro
    private SensorManager sensorManager;
    private Sensor acelerometro;
    private long ultimaAgitacion = 0;

    // Variables de GPS
    private FusedLocationProviderClient fusedLocationClient;
    private double latitudActual = -33.6117;   // Coordenada base (Puente Alto / Santiago) si el emulador no tiene GPS activo
    private double longitudActual = -70.5758;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Requerido por osmdroid para cargar los cuadros del mapa correctamente
        Configuration.getInstance().setUserAgentValue(getPackageName());
        setContentView(R.layout.activity_detalle_juego);

        tvDetTitulo = findViewById(R.id.tvDetTitulo);
        tvDetInfo = findViewById(R.id.tvDetInfo);
        rbDetEstrellas = findViewById(R.id.rbDetEstrellas);
        cardSensorResultado = findViewById(R.id.cardSensorResultado);
        tvDetSensor = findViewById(R.id.tvDetSensor);
        tvDetCoordenadas = findViewById(R.id.tvDetCoordenadas);
        mapViewTienda = findViewById(R.id.mapViewTienda);

        btnDetCompartir = findViewById(R.id.btnDetCompartir);
        btnDetYoutube = findViewById(R.id.btnDetYoutube);
        btnDetMapa = findViewById(R.id.btnDetMapa);
        btnDetLlamar = findViewById(R.id.btnDetLlamar);
        btnDetCorreo = findViewById(R.id.btnDetCorreo);
        btnDetVolver = findViewById(R.id.btnDetVolver);

        // Recibimos los datos enviados desde MainActivity
        juegoActual = (Videojuego) getIntent().getSerializableExtra("JUEGO_SELECCIONADO");
        listaCompleta = (ArrayList<Videojuego>) getIntent().getSerializableExtra("LISTA_COMPLETA");
        if (listaCompleta == null) listaCompleta = new ArrayList<>();

        if (juegoActual != null) {
            mostrarDatosJuego(juegoActual);
        }

        // Inicializamos el sensor acelerómetro
        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        if (sensorManager != null) {
            acelerometro = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        }

        // Inicializamos el mapa interactivo y pedimos ubicación GPS
        mapViewTienda.setMultiTouchControls(true);
        mapViewTienda.getController().setZoom(15.0);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        obtenerUbicacionGPS();

        // --- LOS 5 INTENTS IMPLÍCITOS EXIGIDOS POR LA RÚBRICA ---

        // 1. Intent implícito: Compartir ficha del juego en WhatsApp/Redes (ACTION_SEND)
        btnDetCompartir.setOnClickListener(v -> {
            String texto = "Mira mi juego en GameVault: " + juegoActual.getTitulo() +
                    " (" + juegoActual.getPlataforma() + ") - " + juegoActual.getCalificacion() + " estrellas.";
            Intent sendIntent = new Intent(Intent.ACTION_SEND);
            sendIntent.setType("text/plain");
            sendIntent.putExtra(Intent.EXTRA_TEXT, texto);
            startActivity(Intent.createChooser(sendIntent, "Compartir videojuego"));
        });

        // 2. Intent implícito: Buscar gameplay o tráiler en YouTube/Navegador (ACTION_VIEW)
        btnDetYoutube.setOnClickListener(v -> {
            String query = Uri.encode(juegoActual.getTitulo() + " trailer gameplay");
            Intent webIntent = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://www.youtube.com/results?search_query=" + query));
            startActivity(webIntent);
        });

        // 3. Intent implícito: Abrir tiendas de videojuegos cercanas en Google Maps (geo:)
        btnDetMapa.setOnClickListener(v -> {
            Uri gmmIntentUri = Uri.parse("geo:" + latitudActual + "," + longitudActual + "?q=tienda+videojuegos");
            Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
            startActivity(mapIntent);
        });

        // 4. Intent implícito: Marcar teléfono de soporte/tienda gamer (ACTION_DIAL)
        btnDetLlamar.setOnClickListener(v -> {
            Intent dialIntent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:+56225550199"));
            startActivity(dialIntent);
        });

        // 5. Intent implícito: Enviar respaldo de la ficha por correo electrónico (ACTION_SENDTO)
        btnDetCorreo.setOnClickListener(v -> {
            Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
            emailIntent.setData(Uri.parse("mailto:"));
            emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Ficha GameVault: " + juegoActual.getTitulo());
            emailIntent.putExtra(Intent.EXTRA_TEXT, "ID: " + juegoActual.getId() +
                    "\nTítulo: " + juegoActual.getTitulo() +
                    "\nPlataforma: " + juegoActual.getPlataforma() +
                    "\nFormato: " + juegoActual.getEstado());
            startActivity(emailIntent);
        });

        btnDetVolver.setOnClickListener(v -> finish());
    }

    private void mostrarDatosJuego(Videojuego v) {
        tvDetTitulo.setText(v.getTitulo());
        String extra = v.isColeccionista() ? " • Edición Coleccionista" : "";
        tvDetInfo.setText("ID: " + v.getId() + " | " + v.getPlataforma() + " | " + v.getGenero() + " (" + v.getEstado() + ")" + extra);
        rbDetEstrellas.setRating(v.getCalificacion());
    }

    // Solicita permisos en tiempo de ejecución y obtiene Latitud y Longitud reales
    private void obtenerUbicacionGPS() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION},
                    CODIGO_PERMISO_GPS);
            actualizarMapa(latitudActual, longitudActual, "Ubicación referencial (sin permiso GPS)");
            return;
        }

        fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
            if (location != null) {
                latitudActual = location.getLatitude();
                longitudActual = location.getLongitude();
                actualizarMapa(latitudActual, longitudActual, "Tu ubicación GPS (Punto de intercambio)");
            } else {
                actualizarMapa(latitudActual, longitudActual, "Zona de intercambio gamer (GPS por defecto)");
            }
        });
    }

    // Dibuja el marcador en el mapa osmdroid y muestra las coordenadas
    private void actualizarMapa(double lat, double lon, String tituloPin) {
        tvDetCoordenadas.setText(String.format(Locale.US, "Latitud: %.5f  |  Longitud: %.5f", lat, lon));
        GeoPoint punto = new GeoPoint(lat, lon);
        mapViewTienda.getController().setCenter(punto);
        mapViewTienda.getOverlays().clear();

        Marker marcador = new Marker(mapViewTienda);
        marcador.setPosition(punto);
        marcador.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        marcador.setTitle(tituloPin);
        mapViewTienda.getOverlays().add(marcador);
        mapViewTienda.invalidate();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CODIGO_PERMISO_GPS && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            obtenerUbicacionGPS();
        }
    }

    // Detecta cuando el usuario agita el teléfono para sortear qué juego jugar
    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            float x = event.values[0];
            float y = event.values[1];
            float z = event.values[2];

            double aceleracion = Math.sqrt(x * x + y * y + z * z) - SensorManager.GRAVITY_EARTH;
            long ahora = System.currentTimeMillis();

            // Si la sacudida supera el umbral y pasó más de 1.5 segundos desde la última
            if (aceleracion > 11.0 && (ahora - ultimaAgitacion) > 1500) {
                ultimaAgitacion = ahora;
                sortearJuegoAleatorio();
            }
        }
    }

    // Elige un juego al azar, reproduce sonido y anima la tarjeta (Multimedia)
    private void sortearJuegoAleatorio() {
        if (listaCompleta.isEmpty()) return;

        Videojuego elegido = listaCompleta.get(new Random().nextInt(listaCompleta.size()));
        juegoActual = elegido;
        mostrarDatosJuego(elegido);
        tvDetSensor.setText("¡Ruleta activada! Hoy toca jugar: " + elegido.getTitulo());

        // 1. Audio de logro
        try {
            ToneGenerator toneGen = new ToneGenerator(AudioManager.STREAM_NOTIFICATION, 90);
            toneGen.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 250);
        } catch (Exception ignored) {
        }

        // 2. Animación de rebote en la tarjeta
        ObjectAnimator anim = ObjectAnimator.ofFloat(cardSensorResultado, "scaleX", 0.92f, 1.05f, 1.0f);
        anim.setDuration(400);
        anim.start();
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }

    // Gestión del ciclo de vida para el sensor y el mapa
    @Override
    protected void onResume() {
        super.onResume();
        mapViewTienda.onResume();
        if (acelerometro != null) {
            sensorManager.registerListener(this, acelerometro, SensorManager.SENSOR_DELAY_UI);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        mapViewTienda.onPause();
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
    }
}