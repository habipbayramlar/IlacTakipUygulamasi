package com.example.ilactakipuygulamasi;

import android.content.DialogInterface;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class IlacDetayActivity extends AppCompatActivity {

    private TextView txtIlacAdi, txtSaatler, txtTarihAraligi, txtSureliMi;
    private Button btnSil;

    private IlacDatabaseHelper dbHelper;
    private long ilacId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ilac_detay);

        txtIlacAdi = findViewById(R.id.txtIlacAdi);
        txtSaatler = findViewById(R.id.txtSaatler);
        txtTarihAraligi = findViewById(R.id.txtTarihAraligi);
        txtSureliMi = findViewById(R.id.txtSureliMi);
        btnSil = findViewById(R.id.btnSil);

        dbHelper = new IlacDatabaseHelper(this);

        ilacId = getIntent().getLongExtra("ilac_id", -1);
        if (ilacId != -1) {
            ilaciYukle(ilacId);
        }

        btnSil.setOnClickListener(v -> {
            yeniSilmePenceresi();
        });
    }

    private void ilaciYukle(long id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(
                IlacDatabaseHelper.TABLE_ILACLAR,
                null,
                IlacDatabaseHelper.COLUMN_ID + "=?",
                new String[]{String.valueOf(id)},
                null, null, null
        );

        if (cursor.moveToFirst()) {
            String ad = cursor.getString(cursor.getColumnIndexOrThrow(IlacDatabaseHelper.COLUMN_ILAC_ADI));
            String saatler = cursor.getString(cursor.getColumnIndexOrThrow(IlacDatabaseHelper.COLUMN_SAATLER));
            String baslangic = cursor.getString(cursor.getColumnIndexOrThrow(IlacDatabaseHelper.COLUMN_BASLANGIC));
            String bitis = cursor.getString(cursor.getColumnIndexOrThrow(IlacDatabaseHelper.COLUMN_BITIS));
            int suresiz = cursor.getInt(cursor.getColumnIndexOrThrow(IlacDatabaseHelper.COLUMN_SURESIZ));

            txtIlacAdi.setText("İlaç Adı: " + ad);
            txtSaatler.setText("Saatler: " + saatler);
            txtTarihAraligi.setText("Tarih Aralığı: " + baslangic + " - " + (bitis.equals("Suresiz") ? "Süresiz" : bitis));
            txtSureliMi.setText("Süreli mi: " + (suresiz == 1 ? "Süresiz" : "Belirli Süre"));
        }

        cursor.close();
    }

    private void yeniSilmePenceresi() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("İlacı Sil")
                .setMessage("Bu ilacı silmek istediğinize emin misiniz?")
                .setPositiveButton("Evet", (dialog, which) -> {
                    ilaciSil(ilacId);
                })
                .setNegativeButton("Hayır", null)
                .show();
    }

    private void ilaciSil(long id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int silinen = db.delete(IlacDatabaseHelper.TABLE_ILACLAR,
                IlacDatabaseHelper.COLUMN_ID + "=?",
                new String[]{String.valueOf(id)});

        if (silinen > 0) {
            Toast.makeText(this, "İlaç silindi.", Toast.LENGTH_SHORT).show();
            finish(); // ekranı kapat
        } else {
            Toast.makeText(this, "Silme başarısız!", Toast.LENGTH_SHORT).show();
        }
    }
}
