package de.patri.ck.clipperdbx.common.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * Extension 2 – Offline-Modus
 * Einfacher key/value-Cache auf SQLite-Basis.
 * Speichert API-Antworten (JSON als String) mit zugehörigem Endpoint-Schlüssel
 * und Timestamp. Wird bei Netzwerkfehler als Fallback geladen.
 */
public class ClipperCache extends SQLiteOpenHelper {

  private static final String DB_NAME    = "clipper_cache.db";
  private static final int    DB_VERSION = 1;

  private static final String TABLE = "cache";
  private static final String COL_KEY       = "endpoint";
  private static final String COL_DATA      = "data";
  private static final String COL_TIMESTAMP = "ts";

  private static ClipperCache sInstance;

  public static synchronized ClipperCache getInstance(Context ctx) {
    if (sInstance == null) {
      sInstance = new ClipperCache(ctx.getApplicationContext());
    }
    return sInstance;
  }

  private ClipperCache(Context context) {
    super(context, DB_NAME, null, DB_VERSION);
  }

  @Override
  public void onCreate(SQLiteDatabase db) {
    db.execSQL(
      "CREATE TABLE " + TABLE + " (" +
        COL_KEY + " TEXT PRIMARY KEY, " +
        COL_DATA + " TEXT NOT NULL, " +
        COL_TIMESTAMP + " INTEGER NOT NULL" +
      ")"
    );
  }

  @Override
  public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
    db.execSQL("DROP TABLE IF EXISTS " + TABLE);
    onCreate(db);
  }

  /** Speichert oder ersetzt einen gecachten API-Response. */
  public void put(String endpoint, String json) {
    SQLiteDatabase db = getWritableDatabase();
    ContentValues cv = new ContentValues();
    cv.put(COL_KEY, endpoint);
    cv.put(COL_DATA, json);
    cv.put(COL_TIMESTAMP, System.currentTimeMillis());
    db.insertWithOnConflict(TABLE, null, cv, SQLiteDatabase.CONFLICT_REPLACE);
  }

  /**
   * Liest den gecachten Response für einen Endpoint.
   * @return JSON-String oder null wenn nicht vorhanden.
   */
  public String get(String endpoint) {
    SQLiteDatabase db = getReadableDatabase();
    Cursor c = db.query(
      TABLE,
      new String[]{COL_DATA},
      COL_KEY + " = ?",
      new String[]{endpoint},
      null, null, null
    );
    String result = null;
    if (c != null) {
      if (c.moveToFirst()) {
        result = c.getString(0);
      }
      c.close();
    }
    return result;
  }

  /** Prüft ob für einen Endpoint gecachte Daten vorhanden sind. */
  public boolean has(String endpoint) {
    return get(endpoint) != null;
  }

  /** Löscht alle gecachten Daten. */
  public void clearAll() {
    getWritableDatabase().delete(TABLE, null, null);
  }
}
