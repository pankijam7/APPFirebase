# GameVault — Gestor Híbrido de Colección de Videojuegos

Aplicación móvil nativa desarrollada en **Android Studio (Java)** que permite administrar una colección personal de videojuegos sincronizada en la nube mediante **Firebase (Authentication y Cloud Firestore)**, complementada con una lista de deseos local en **SQLite** para consultas sin conexión a Internet.

---

## Requisitos de Ejecución y Versiones del Proyecto

* **Lenguaje:** Java 11
* **Android Gradle Plugin (AGP):** `9.0.1`
* **Compile SDK / Target SDK:** Android 16 (`API 36`)
* **Min SDK:** Android 12 (`API 31`)
* **Servicios externos:** Firebase Authentication, Cloud Firestore, OpenStreetMap (`osmdroid 6.1.18`) y Google Play Services Location (`21.3.0`).
* **Entorno de prueba:** Dispositivo físico Android o emulador AVD con Google Play Services, conexión a Internet para Firebase y permisos de ubicación GPS activados.

---

## Listado de Intents Implementados

### Intents Explícitos (Navegación interna entre Activities)
1. `LoginActivity` -> `MainActivity`: Acceso al inventario principal tras validar credenciales en Firebase Auth.
2. `MainActivity` -> `DetalleJuegoActivity`: Apertura de la ficha técnica enviando el objeto `Videojuego` y la lista completa mediante `Serializable`.
3. `MainActivity` -> `FormularioJuegoActivity`: Apertura del formulario precargado con los datos de un videojuego existente para edición.
4. `MainActivity` -> `WishlistLocalActivity`: Navegación hacia el módulo de lista de deseos almacenado en SQLite sin conexión.

### Intents Implícitos (Interacción con aplicaciones del sistema)
1. **Compartir ficha (`Intent.ACTION_SEND`):** Envía el título, plataforma y calificación del videojuego por WhatsApp u otras redes.
2. **Buscar tráiler (`Intent.ACTION_VIEW` + `https://`):** Abre YouTube o el navegador buscando automáticamente el gameplay oficial del juego.
3. **Tiendas cercanas (`Intent.ACTION_VIEW` + `geo:`):** Abre Google Maps centrado en las coordenadas GPS actuales buscando tiendas de videojuegos.
4. **Llamar a tienda (`Intent.ACTION_DIAL` + `tel:`):** Abre el marcador telefónico del dispositivo con el número de contacto de soporte gamer.
5. **Respaldo por correo (`Intent.ACTION_SENDTO` + `mailto:`):** Redacta un correo electrónico con los datos técnicos del videojuego seleccionado.

---

## Pasos de Prueba

1. **Autenticación:** Abrir la app, registrar un usuario nuevo con correo y contraseña (mínimo 6 caracteres) o iniciar sesión con una cuenta existente.
2. **CRUD en la Nube (Firestore):** Presionar **+ Nuevo Juego**, completar ID único, título, plataforma (`Spinner`), género, formato (`RadioButton`), estrellas (`RatingBar`) y edición coleccionista (`CheckBox`). Verificar que aparezca en el listado principal, editarlo y probar el botón **Borrar** confirmando el diálogo de seguridad.
3. **Hilo en Segundo Plano (Thread):** Presionar **Auditar (Thread)** en la pantalla principal y comprobar que la `ProgressBar` avanza sin bloquear la navegación ni los botones.
4. **CRUD Local sin Internet (SQLite):** Activar el modo avión o desconectar Internet, entrar a **Wishlist Offline**, agregar un juego con presupuesto estimado, editarlo y eliminarlo. Cerrar y volver a abrir la app para verificar persistencia local.
5. **Sensor, GPS, Mapa y Multimedia:** Entrar a **Ficha / GPS** de cualquier juego, aceptar permisos de ubicación para visualizar coordenadas y marcador en el mapa, agitar el dispositivo (o mover el acelerómetro en el emulador) para sortear un juego aleatorio con sonido y animación, y probar los 5 botones de Intents implícitos.

---

## Capturas de Pantalla

| Inicio de Sesión y Panel Principal | Formulario y Lista Offline (SQLite) |
| :---: | :---: |
| ![Login y Main](capturas/01_panel_principal.png) | ![Wishlist SQLite](capturas/02_wishlist_sqlite.png) |

| Ficha Técnica, Sensor y Mapa GPS | Reglas y Colección en Firebase |
| :---: | :---: |
| ![Detalle y Mapa](capturas/03_ficha_mapa_gps.png) | ![Firestore](capturas/04_firebase_console.png) |
