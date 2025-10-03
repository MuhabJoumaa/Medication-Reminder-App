package com.example.iusovkursovoi;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;

public class AddDrugIntake extends AppCompatActivity {

    private ImageButton btnBack;
    private EditText etMedicine;
    private EditText etDate;
    private EditText etTimeSpan;
    private EditText etCount;
    private Button btnAdd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_drug_intake);
        btnBack = findViewById(R.id.btnBack);
        etMedicine = findViewById(R.id.etMedicine);
        etDate = findViewById(R.id.etDate);
        etTimeSpan = findViewById(R.id.etTimeSpan);
        etCount = findViewById(R.id.etCount);
        btnAdd = findViewById(R.id.btnAdd);
        btnBack.setOnClickListener(view -> finish());
        btnAdd.setOnClickListener(view -> {
            try {
                String dateAndTime = etDate.getText().toString(), date = getDate(dateAndTime.split(" ")[0]), drugName = etMedicine.getText().toString();
                if (drugName.isEmpty() | Integer.parseInt(etTimeSpan.getText().toString()) < 1 | date.isEmpty() | Integer.parseInt(etCount.getText().toString()) < 1) {
                    Toast.makeText(getBaseContext(), "Не заполнены обязательные данные.", Toast.LENGTH_LONG).show();
                    return;
                }
                scheduleNotification(getDateAndTime(dateAndTime), drugName);
                SQLiteDatabase db = getBaseContext().openOrCreateDatabase("base.db", MODE_PRIVATE, null);
                db.execSQL("INSERT OR IGNORE INTO DrugIntakes VALUES (NULL,'" + drugName + "', '" + date + "', '" + Integer.parseInt(etTimeSpan.getText().toString()) + "', '" + Integer.parseInt(etCount.getText().toString()) + "')");
                finish();
            } catch (Exception e) {
                Toast.makeText(getBaseContext(), "Некорректные данные " + e.getMessage() + ".", Toast.LENGTH_LONG).show();
            }

        });
    }

    private void scheduleNotification(LocalDateTime localDateTime, String drugName) {
        try {
            if (localDateTime != null) {
                int hour = localDateTime.getHour(), minute = localDateTime.getMinute();
                Calendar calendar = Calendar.getInstance();
                calendar.set(localDateTime.getYear(), localDateTime.getMonthValue() - 1, localDateTime.getDayOfMonth(), hour, minute, 0);
                AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
                Intent intent = new Intent(getBaseContext(), DrugNotificationReceiver.class);
                intent.putExtra("drug_name", drugName);
                intent.putExtra("drug_time", hour + ":" + minute);
                PendingIntent pendingIntent = PendingIntent.getBroadcast(getBaseContext(), 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
            }
        } catch (Exception e) {
            Toast.makeText(getBaseContext(), "Error scheduling notification: " + e.getMessage() + ".", Toast.LENGTH_LONG).show();
        }
    }

    private String getDate(String dateString) { // получение текущей даты в формате
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        DateTimeFormatter stringFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        try {
            return (LocalDate.parse(dateString, stringFormatter)).format(formatter);
        } catch (Exception e) {
            // Toast.makeText(getBaseContext(), e.getMessage(), Toast.LENGTH_LONG).show();
            return "";
        }
    }

    private LocalDateTime getDateAndTime(String dateString) {
        DateTimeFormatter stringFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy H:mm");
        try {
            return LocalDateTime.parse(dateString, stringFormatter);
        } catch (Exception e) {
            return null;
        }
    }
}