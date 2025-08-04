package com.example.ilactakipuygulamasi;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.sqlite.SQLiteDatabase;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Calendar;

public class MainActivity extends AppCompatActivity {

    private EditText edtIlacAdi;
    private Spinner spinnerTekrarSayisi;
    private LinearLayout saatContainer;
    private ArrayList<TimePicker> timePickers;
    private DatePicker datePickerBaslangic, datePickerBitis;
    private CheckBox checkSureli;
    private Button btnEkle, btnIlacListesi;

    private IlacDatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 100);
            }
        }

        NotificationUtils.createNotificationChannel(this);

        edtIlacAdi = findViewById(R.id.edtIlacAdi);
        spinnerTekrarSayisi = findViewById(R.id.spinnerTekrarSayisi);
        saatContainer = findViewById(R.id.saatContainer);
        datePickerBaslangic = findViewById(R.id.datePickerBaslangic);
        datePickerBitis = findViewById(R.id.datePickerBitis);
        checkSureli = findViewById(R.id.checkSureli);
        btnEkle = findViewById(R.id.btnEkle);
        btnIlacListesi = findViewById(R.id.btnIlacListesi);

        dbHelper = new IlacDatabaseHelper(this);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.tekrar_sayisi_array, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTekrarSayisi.setAdapter(adapter);

        timePickers = new ArrayList<>();

        spinnerTekrarSayisi.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                int tekrarSayisi = Integer.parseInt(parent.getItemAtPosition(position).toString());
                createTimePickers(tekrarSayisi);
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
            }
        });

        btnEkle.setOnClickListener(v -> {
            String ilacAdi = edtIlacAdi.getText().toString().trim();
            if (ilacAdi.isEmpty()) {
                Toast.makeText(MainActivity.this, "Lütfen ilaç adını girin!", Toast.LENGTH_SHORT).show();
                return;
            }

            int tekrarSayisi = timePickers.size();
            ArrayList<String> saatler = new ArrayList<>();

            for (int i = 0; i < tekrarSayisi; i++) {
                TimePicker tp = timePickers.get(i);
                int saat, dakika;
                if (Build.VERSION.SDK_INT >= 23) {
                    saat = tp.getHour();
                    dakika = tp.getMinute();
                } else {
                    saat = tp.getCurrentHour();
                    dakika = tp.getCurrentMinute();
                }
                saatler.add(String.format("%02d:%02d", saat, dakika));

                Calendar cal = Calendar.getInstance();
                cal.set(Calendar.HOUR_OF_DAY, saat);
                cal.set(Calendar.MINUTE, dakika);
                cal.set(Calendar.SECOND, 0);
                cal.set(Calendar.MILLISECOND, 0);

                Calendar now = Calendar.getInstance();
                if (cal.before(now)) {
                    cal.add(Calendar.DATE, 1);
                }

                Intent intent = new Intent(MainActivity.this, AlarmReceiver.class);
                intent.putExtra("ilac_adi", ilacAdi);

                PendingIntent pi = PendingIntent.getBroadcast(
                        MainActivity.this,
                        (int) System.currentTimeMillis(),
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
                );

                AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
                if (alarmManager != null) {
                    alarmManager.setRepeating(
                            AlarmManager.RTC_WAKEUP,
                            cal.getTimeInMillis(),
                            AlarmManager.INTERVAL_DAY,
                            pi
                    );
                }
            }

            int baslangicYil = datePickerBaslangic.getYear();
            int baslangicAy = datePickerBaslangic.getMonth() + 1;
            int baslangicGun = datePickerBaslangic.getDayOfMonth();

            int bitisYil = datePickerBitis.getYear();
            int bitisAy = datePickerBitis.getMonth() + 1;
            int bitisGun = datePickerBitis.getDayOfMonth();

            boolean suresiz = checkSureli.isChecked();

            String saatlerStr = String.join(",", saatler);
            String baslangicStr = String.format("%04d-%02d-%02d", baslangicYil, baslangicAy, baslangicGun);
            String bitisStr = suresiz ? "Suresiz" : String.format("%04d-%02d-%02d", bitisYil, bitisAy, bitisGun);

            SQLiteDatabase db = dbHelper.getWritableDatabase();

            ContentValues values = new ContentValues();
            values.put("ilac_adi", ilacAdi);
            values.put("tekrar_sayisi", tekrarSayisi);
            values.put("saatler", saatlerStr);
            values.put("baslangic_tarihi", baslangicStr);
            values.put("bitis_tarihi", bitisStr);
            values.put("suresiz", suresiz ? 1 : 0);

            long newRowId = db.insert("ilaclar", null, values);
            if (newRowId == -1) {
                Toast.makeText(MainActivity.this, "Kayıt yapılamadı!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(MainActivity.this, "İlaç kaydedildi!", Toast.LENGTH_SHORT).show();
                edtIlacAdi.setText("");
            }
        });

        btnIlacListesi.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, IlacListActivity.class);
            startActivity(intent);
        });
    }

    private void createTimePickers(int count) {
        saatContainer.removeAllViews();
        timePickers.clear();

        for (int i = 0; i < count; i++) {
            TimePicker tp = new TimePicker(this);
            tp.setIs24HourView(true);

            if (Build.VERSION.SDK_INT >= 23) {
                tp.setHour(8 + i * 2);
                tp.setMinute(0);
            } else {
                tp.setCurrentHour(8 + i * 2);
                tp.setCurrentMinute(0);
            }

            saatContainer.addView(tp);
            timePickers.add(tp);
        }
    }
}
