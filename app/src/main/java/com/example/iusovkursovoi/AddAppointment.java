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

public class AddAppointment extends AppCompatActivity {

    private ImageButton btnBack;
    private EditText etSpecialization;
    private EditText etDoctor;
    private EditText etDate;
    private EditText etCabinet;
    private EditText etNote;
    private Button btnAdd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_appointment);
        btnBack = findViewById(R.id.btnBack);
        etSpecialization = findViewById(R.id.etSpecialization);
        etDoctor = findViewById(R.id.etDoctor);
        etDate = findViewById(R.id.etDate);
        etCabinet = findViewById(R.id.etCabinet);
        etNote = findViewById(R.id.etNote);
        btnAdd = findViewById(R.id.btnAdd);
        btnBack.setOnClickListener(view -> finish());
        btnAdd.setOnClickListener(view -> {
            String date = getDate(etDate.getText().toString()), doctorName = etDoctor.getText().toString();
            if (etSpecialization.getText().toString().isEmpty() | etDoctor.getText().toString().isEmpty() | date.isEmpty() | etCabinet.getText().toString().isEmpty()) {
                Toast.makeText(getBaseContext(), "Не заполнены обязательные данные.", Toast.LENGTH_LONG).show();
                return;
            }
            scheduleNotification(getDateOnly(date), doctorName);
            try (SQLiteDatabase db = getBaseContext().openOrCreateDatabase("base.db", MODE_PRIVATE, null)) {
                db.execSQL("INSERT OR IGNORE INTO Appointments VALUES (NULL,'" + etSpecialization.getText().toString() + "', '" + doctorName + "', '" + date + "', '" + etCabinet.getText().toString() + "', '" + etNote.getText().toString() + "')");
            }
            finish();
        });
    }

    private void scheduleNotification(LocalDate date, String doctorName) {
        try {
            if (date != null) {
                LocalDate notificationDate = date.minusDays(1);
                Calendar calendar = Calendar.getInstance();
                calendar.set(notificationDate.getYear(), notificationDate.getMonthValue() - 1, notificationDate.getDayOfMonth(), 13, 0, 0);
                AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
                Intent intent = new Intent(getBaseContext(), AppointmentNotificationReceiver.class);
                intent.putExtra("doctor_name", doctorName);
                PendingIntent pendingIntent = PendingIntent.getBroadcast(getBaseContext(), 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
            }
        } catch (Exception e) {
            Toast.makeText(getBaseContext(), "Error scheduling notification: " + e.getMessage() + ".", Toast.LENGTH_LONG).show();
        }
    }

    private String getDate(String dateString) { // получение текущей даты в формате
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd H:mm");
        DateTimeFormatter stringFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy H:mm");
        try {
            return (LocalDateTime.parse(dateString, stringFormatter)).format(formatter);
        } catch (Exception e) {
            return "";
        }
    }

    private LocalDate getDateOnly(String dateString) {
        DateTimeFormatter stringFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd H:mm");
        try {
            LocalDateTime localDateTime = LocalDateTime.parse(dateString, stringFormatter);
            return localDateTime.toLocalDate();
        } catch (Exception e) {
            return null;
        }
    }
}