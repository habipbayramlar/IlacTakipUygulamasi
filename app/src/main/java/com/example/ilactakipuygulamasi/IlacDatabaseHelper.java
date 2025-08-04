package com.example.ilactakipuygulamasi;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class IlacDatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "ilaclar.db";
    private static final int DATABASE_VERSION = 2;

    public static final String TABLE_ILACLAR = "ilaclar";

    public static final String COLUMN_ID = "_id";
    public static final String COLUMN_ILAC_ADI = "ilac_adi";
    public static final String COLUMN_TEKRAR_SAYISI = "tekrar_sayisi";
    public static final String COLUMN_SAATLER = "saatler";
    public static final String COLUMN_BASLANGIC = "baslangic_tarihi";
    public static final String COLUMN_BITIS = "bitis_tarihi";
    public static final String COLUMN_SURESIZ = "suresiz";

    private static final String TABLE_CREATE =
            "CREATE TABLE " + TABLE_ILACLAR + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_ILAC_ADI + " TEXT, " +
                    COLUMN_TEKRAR_SAYISI + " INTEGER, " +
                    COLUMN_SAATLER + " TEXT, " +
                    COLUMN_BASLANGIC + " TEXT, " +
                    COLUMN_BITIS + " TEXT, " +
                    COLUMN_SURESIZ + " INTEGER" +
                    ");";

    public IlacDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(TABLE_CREATE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ILACLAR);
        onCreate(db);
    }
}
