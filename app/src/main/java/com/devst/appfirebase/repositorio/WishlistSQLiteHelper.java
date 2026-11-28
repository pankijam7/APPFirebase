package com.devst.appfirebase.repositorio;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.devst.appfirebase.model.JuegoDeseado;

import java.util.ArrayList;
import java.util.List;

// Administra la base de datos local SQLite dentro del celular para funcionar sin internet
public class WishlistSQLiteHelper extends SQLiteOpenHelper {

    private static final String NOMBRE_BD = "gamevault_wishlist.db";
    private static final int VERSION_BD = 1;
    private static final String TABLA = "wishlist";

    public WishlistSQLiteHelper(Context context) {
        super(context, NOMBRE_BD, null, VERSION_BD);
    }

    // Crea la tabla la primera vez que el usuario abre esta sección
    @Override
    public void onCreate(SQLiteDatabase db) {
        String sql = "CREATE TABLE " + TABLA + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "titulo TEXT NOT NULL, " +
                "plataforma TEXT NOT NULL, " +
                "precio INTEGER NOT NULL)";
        db.execSQL(sql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLA);
        onCreate(db);
    }

    // CREAR: Inserta un juego nuevo en SQLite
    public boolean insertar(String titulo, String plataforma, int precio) {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            ContentValues cv = new ContentValues();
            cv.put("titulo", titulo);
            cv.put("plataforma", plataforma);
            cv.put("precio", precio);
            return db.insert(TABLA, null, cv) != -1;
        } finally {
            db.close();
        }
    }

    // CONSULTAR: Lee todos los registros guardados en el dispositivo
    public List<JuegoDeseado> listarTodos() {
        List<JuegoDeseado> lista = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.rawQuery("SELECT * FROM " + TABLA + " ORDER BY id DESC", null);
            if (cursor.moveToFirst()) {
                do {
                    lista.add(new JuegoDeseado(
                            cursor.getInt(0),
                            cursor.getString(1),
                            cursor.getString(2),
                            cursor.getInt(3)
                    ));
                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null) cursor.close();
            db.close();
        }
        return lista;
    }

    // ACTUALIZAR: Modifica un juego existente buscando por su ID
    public boolean actualizar(int id, String titulo, String plataforma, int precio) {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            ContentValues cv = new ContentValues();
            cv.put("titulo", titulo);
            cv.put("plataforma", plataforma);
            cv.put("precio", precio);
            return db.update(TABLA, cv, "id = ?", new String[]{String.valueOf(id)}) > 0;
        } finally {
            db.close();
        }
    }

    // ELIMINAR: Borra un registro de SQLite por su ID
    public boolean eliminar(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            return db.delete(TABLA, "id = ?", new String[]{String.valueOf(id)}) > 0;
        } finally {
            db.close();
        }
    }

    // Valida que no se repita el mismo juego para la misma plataforma
    public boolean existeDuplicado(String titulo, String plataforma) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.rawQuery(
                    "SELECT id FROM " + TABLA + " WHERE LOWER(titulo) = LOWER(?) AND plataforma = ?",
                    new String[]{titulo.trim(), plataforma}
            );
            return cursor.getCount() > 0;
        } finally {
            if (cursor != null) cursor.close();
            db.close();
        }
    }
}