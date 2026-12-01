package de.patri.ck.clipperdbx.common.provider;

import android.content.ContentProvider;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Context;
import android.content.UriMatcher;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.database.sqlite.SQLiteQueryBuilder;
import android.net.Uri;
import android.text.TextUtils;
import android.util.Log;
import java.util.HashMap;

public class ClipperProvider extends ContentProvider {

  static final String PROVIDER_NAME = "de.patri.ck.clipperdbx.common.provider.ClipperProvider";
  static final String URL           = "content://" + PROVIDER_NAME + "/clipper";
  static final Uri    CONTENT_URI   = Uri.parse(URL);

  static final String ID    = "_id";
  static final String IMAGE = "image";

  static final int CLIPPER    = 1;
  static final int CLIPPER_ID = 2;

  DBHelper dbHelper;
  private static HashMap<String, String> ClipperMap;

  static final UriMatcher uriMatcher;
  static {
    uriMatcher = new UriMatcher(UriMatcher.NO_MATCH);
    uriMatcher.addURI(PROVIDER_NAME, "clipper",   CLIPPER);
    uriMatcher.addURI(PROVIDER_NAME, "clipper/#", CLIPPER_ID);
  }

  private SQLiteDatabase database;

  static final String DB_NAME    = "ClipperReminder";
  static final String TABLE_NAME = "clipperTable";
  static final int    DB_VERSION = 1;
  static final String CREATE_TABLE =
    "CREATE TABLE " + TABLE_NAME + "(" +
      "_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
      "name TEXT NOT NULL, image TEXT NOT NULL, own INTEGER NOT NULL, " +
      "tags TEXT NULL, datum DATE);";

  private static class DBHelper extends SQLiteOpenHelper {
    public DBHelper(Context context) { super(context, DB_NAME, null, DB_VERSION); }
    @Override public void onCreate(SQLiteDatabase db) { db.execSQL(CREATE_TABLE); }
    @Override public void onUpgrade(SQLiteDatabase db, int o, int n) {
      Log.w(DBHelper.class.getName(), "DB-Upgrade " + o + " to " + n);
      db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
      onCreate(db);
    }
  }

  @Override
  public boolean onCreate() {
    dbHelper = new DBHelper(getContext());
    database = dbHelper.getWritableDatabase();
    return database != null;
  }

  @Override
  public Cursor query(Uri uri, String[] projection, String selection,
                      String[] selectionArgs, String sortOrder) {
    SQLiteQueryBuilder qb = new SQLiteQueryBuilder();
    qb.setTables(TABLE_NAME);
    switch (uriMatcher.match(uri)) {
      case CLIPPER:    qb.setProjectionMap(ClipperMap); break;
      case CLIPPER_ID:
        // Bug-Fix: parametrisiert, kein SQL-Injection-Risiko
        qb.appendWhere(ID + "=?");
        selectionArgs = appendToArray(selectionArgs, uri.getLastPathSegment());
        break;
      default: throw new IllegalArgumentException("Unbekannte URI: " + uri);
    }
    if (TextUtils.isEmpty(sortOrder)) sortOrder = IMAGE;  // Bug-Fix: isEmpty() statt ==
    Cursor cursor = qb.query(database, projection, selection, selectionArgs, null, null, sortOrder);
    cursor.setNotificationUri(getContext().getContentResolver(), uri);
    return cursor;
  }

  @Override
  public Uri insert(Uri uri, ContentValues values) {
    long row = database.insert(TABLE_NAME, "", values);
    if (row > 0) {
      Uri newUri = ContentUris.withAppendedId(CONTENT_URI, row);
      getContext().getContentResolver().notifyChange(newUri, null);
      return newUri;
    }
    throw new SQLException("Einfügen fehlgeschlagen: " + uri);
  }

  @Override
  public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) {
    int count;
    switch (uriMatcher.match(uri)) {
      case CLIPPER:
        count = database.update(TABLE_NAME, values, selection, selectionArgs);
        break;
      case CLIPPER_ID:
        String selUpd = ID + "=?" + (!TextUtils.isEmpty(selection) ? " AND (" + selection + ")" : "");
        count = database.update(TABLE_NAME, values, selUpd, appendToArray(selectionArgs, uri.getLastPathSegment()));
        break;
      default: throw new IllegalArgumentException("Nicht unterstützte URI: " + uri);
    }
    getContext().getContentResolver().notifyChange(uri, null);
    return count;
  }

  @Override
  public int delete(Uri uri, String selection, String[] selectionArgs) {
    int count;
    switch (uriMatcher.match(uri)) {
      case CLIPPER:
        count = database.delete(TABLE_NAME, selection, selectionArgs);
        break;
      case CLIPPER_ID:
        String selDel = ID + "=?" + (!TextUtils.isEmpty(selection) ? " AND (" + selection + ")" : "");
        count = database.delete(TABLE_NAME, selDel, appendToArray(selectionArgs, uri.getLastPathSegment()));
        break;
      default: throw new IllegalArgumentException("Nicht unterstützte URI: " + uri);
    }
    getContext().getContentResolver().notifyChange(uri, null);
    return count;
  }

  @Override
  public String getType(Uri uri) {
    switch (uriMatcher.match(uri)) {
      case CLIPPER:    return "vnd.android.cursor.dir/vnd.clipper.set";
      case CLIPPER_ID: return "vnd.android.cursor.item/vnd.clipper.item";
      default: throw new IllegalArgumentException("Nicht unterstützte URI: " + uri);
    }
  }

  private static String[] appendToArray(String[] arr, String value) {
    if (arr == null || arr.length == 0) return new String[]{value};
    String[] result = new String[arr.length + 1];
    System.arraycopy(arr, 0, result, 0, arr.length);
    result[arr.length] = value;
    return result;
  }
}
