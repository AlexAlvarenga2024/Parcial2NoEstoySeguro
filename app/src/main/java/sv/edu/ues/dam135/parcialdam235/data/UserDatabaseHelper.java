package sv.edu.ues.dam135.parcialdam235.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class UserDatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "usuarios.db";
    private static final int DATABASE_VERSION = 2; //

    public static final String TABLE_USUARIOS = "usuarios";
    public static final String COL_ID = "id";
    public static final String COL_NOMBRE = "nombre";
    public static final String COL_CORREO = "correo";
    public static final String COL_PASSWORD = "password";
    public static final String COL_ESTADO = "estado"; // Nuevo campo

    public UserDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String sql = "CREATE TABLE " + TABLE_USUARIOS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_NOMBRE + " TEXT, " +
                COL_CORREO + " TEXT, " +
                COL_PASSWORD + " TEXT, " +
                COL_ESTADO + " TEXT DEFAULT 'sincronizado')";
        db.execSQL(sql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Si la base ya existía, agregamos la columna estado si no existe
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE " + TABLE_USUARIOS + " ADD COLUMN " + COL_ESTADO + " TEXT DEFAULT 'sincronizado'");
        }
    }


    public void insertarUsuario(String nombre, String correo, String password, String estado) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put(COL_NOMBRE, nombre);
        valores.put(COL_CORREO, correo);
        valores.put(COL_PASSWORD, password);
        valores.put(COL_ESTADO, estado);
        db.insert(TABLE_USUARIOS, null, valores);
        db.close();
    }


    public void insertarUsuario(String nombre, String correo, String password) {
        insertarUsuario(nombre, correo, password, "sincronizado");
    }

    // ACTUALIZANDO ESTADO Y SINCRONIZACION
    public void actualizarEstado(String correo, String nuevoEstado) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_ESTADO, nuevoEstado);
        db.update(TABLE_USUARIOS, values, COL_CORREO + "=?", new String[]{correo});
        db.close();
    }

    // OBTENIENDO USUARIOS PENDIENTES SIN CONEXION
    public Cursor obtenerPendientes() {
        SQLiteDatabase db = getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_USUARIOS + " WHERE " + COL_ESTADO + "='pendiente'", null);
    }

    // VALIDACION LOCAL DE LOGIN
    public boolean validarUsuarioLocal(String correo, String password) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_USUARIOS,
                new String[]{COL_ID},
                COL_CORREO + "=? AND " + COL_PASSWORD + "=?",
                new String[]{correo, password},
                null, null, null
        );

        boolean existe = cursor.moveToFirst();
        cursor.close();
        db.close();
        return existe;
    }
}
