package com.example.ilactakipuygulamasi;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;

import androidx.appcompat.app.AppCompatActivity;

public class IlacListActivity extends AppCompatActivity {

    private ListView listViewIlaclar;
    private IlacDatabaseHelper dbHelper;
    private SQLiteDatabase database;
    private SimpleCursorAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ilac_list);

        listViewIlaclar = findViewById(R.id.listViewIlaclar);
        dbHelper = new IlacDatabaseHelper(this);

        loadIlaclar();

        listViewIlaclar.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(IlacListActivity.this, IlacDetayActivity.class);
            intent.putExtra("ilac_id", id);
            startActivity(intent);
        });
    }

    private void loadIlaclar() {
        database = dbHelper.getReadableDatabase();

        Cursor cursor = database.query(
                IlacDatabaseHelper.TABLE_ILACLAR,
                new String[]{IlacDatabaseHelper.COLUMN_ID, IlacDatabaseHelper.COLUMN_ILAC_ADI},
                null,
                null,
                null,
                null,
                IlacDatabaseHelper.COLUMN_ID + " DESC"
        );

        String[] from = {IlacDatabaseHelper.COLUMN_ILAC_ADI};
        int[] to = {android.R.id.text1};

        adapter = new SimpleCursorAdapter(
                this,
                android.R.layout.simple_list_item_1,
                cursor,
                from,
                to,
                0
        );

        listViewIlaclar.setAdapter(adapter);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (database != null && database.isOpen()) {
            database.close();
        }
    }
    @Override
    protected void onResume() {
        super.onResume();
        loadIlaclar();
    }

}
