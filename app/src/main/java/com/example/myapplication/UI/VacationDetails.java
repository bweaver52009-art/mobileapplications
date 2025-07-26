package com.example.myapplication.UI;

import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.Entities.Excursion;
import com.example.myapplication.Entities.Vacation;
import com.example.myapplication.R;
import com.example.myapplication.database.Repository;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class VacationDetails extends AppCompatActivity {
    Repository repository;
    String name;
    String hotel;
    String setStartDate;
    String setEndDate;
    int vacationID;
    EditText editName;
    EditText editHotel;
    EditText editStartDate;
    EditText editEndDate;
    Vacation currentVacation;
    DatePickerDialog.OnDateSetListener startDate;
    DatePickerDialog.OnDateSetListener endDate;
    final Calendar myCalendarStart = Calendar.getInstance();
    final Calendar myCalendarEnd = Calendar.getInstance();
    int numExc;
    Random rand = new Random();
    int alertNum = rand.nextInt(99999);
    List<Excursion> filteredExcursions = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_vacation_details);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        FloatingActionButton fab2 =findViewById(R.id.floatingActionButton2);
        fab2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(VacationDetails.this, ExcursionDetails.class);
                startActivity(intent);
            }

        } );
        editName =findViewById(R.id.editName);
        editHotel = findViewById(R.id.editHotel);
        editStartDate = findViewById(R.id.editStartDate);
        editEndDate = findViewById(R.id.editEndDate);
        vacationID = getIntent().getIntExtra("id", -1);
        name = getIntent().getStringExtra("name");
        hotel = getIntent().getStringExtra("hotel");
        setStartDate = getIntent().getStringExtra("startdate");
        setEndDate = getIntent().getStringExtra("enddate");
        editName.setText(name);
        editHotel.setText(hotel);
        alertNum = rand.nextInt(99999);

        RecyclerView recyclerView = findViewById(R.id.vacationRV);
        repository = new Repository(getApplication());
        final ExcursionAdapter excursionAdapter = new ExcursionAdapter(this);
        recyclerView.setAdapter(excursionAdapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        List<Excursion> filteredExcursions = new ArrayList<>();
        for (Excursion e : repository.getmAllExcursions()){
            if (e.getVacationID() == vacationID) filteredExcursions.add(e);
        }
        excursionAdapter.setExcursions(filteredExcursions);

        String myFormat = "MM/dd/yy";
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);
        sdf.setLenient(false);

        try {
            if (setStartDate != null && !setStartDate.trim().isEmpty()) {
                Date parsedStart = sdf.parse(setStartDate);
                myCalendarStart.setTime(parsedStart);
            }
            if (setEndDate != null && !setEndDate.trim().isEmpty()) {
                Date parsedEnd = sdf.parse(setEndDate);
                myCalendarEnd.setTime(parsedEnd);
            }
        } catch (ParseException e) {
            e.printStackTrace();
        }
        updateLabelStart();
        updateLabelEnd();


        editStartDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Date date;
                String info = editStartDate.getText().toString();
                if (info.equals("")) info = setStartDate;
                if (info == null || info.trim().isEmpty()) {
                    Toast.makeText(VacationDetails.this, "Start date is empty", Toast.LENGTH_SHORT).show();
                    return;
                }
                try {
                    myCalendarStart.setTime(sdf.parse(info));
                } catch (ParseException e) {
                    e.printStackTrace();
                    Toast.makeText(VacationDetails.this, "Invalid start date format", Toast.LENGTH_SHORT).show();
                    return;
                }
                new DatePickerDialog(VacationDetails.this, startDate, myCalendarStart
                        .get(Calendar.YEAR), myCalendarStart.get(Calendar.MONTH),
                        myCalendarStart.get(Calendar.DAY_OF_MONTH)).show();
            }
        });


        startDate = new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                myCalendarStart.set(Calendar.YEAR, year);
                myCalendarStart.set(Calendar.MONTH, month);
                myCalendarStart.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                if (myCalendarStart.getTime().after(myCalendarEnd.getTime())) {
                    Toast.makeText(VacationDetails.this, "Start date cannot be after end date", Toast.LENGTH_SHORT).show();
                    return;
                }                updateLabelStart();
            }
        };

        editEndDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Date date;
                String info = editEndDate.getText().toString();
                if (info.equals("")) info = setEndDate;
                if (info == null || info.trim().isEmpty()) {
                    Toast.makeText(VacationDetails.this, "End date is empty", Toast.LENGTH_SHORT).show();
                    return;
                }
                try {
                    myCalendarEnd.setTime(sdf.parse(info));
                } catch (ParseException e) {
                    e.printStackTrace();
                    Toast.makeText(VacationDetails.this, "Invalid end date format", Toast.LENGTH_SHORT).show();
                    return;
                }
                new DatePickerDialog(VacationDetails.this, endDate, myCalendarEnd
                        .get(Calendar.YEAR), myCalendarEnd.get(Calendar.MONTH),
                        myCalendarEnd.get(Calendar.DAY_OF_MONTH)).show();
            }
        });


        endDate = new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                myCalendarEnd.set(Calendar.YEAR, year);
                myCalendarEnd.set(Calendar.MONTH, month);
                myCalendarEnd.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                if (myCalendarStart.getTime().after(myCalendarEnd.getTime())) {
                    Toast.makeText(VacationDetails.this, "End date cannot be before start date", Toast.LENGTH_SHORT).show();
                    return;
                }
                updateLabelEnd();
            }
        };
    }


    private void updateLabelStart() {
        String myFormat = "MM/dd/yy";
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);
        editStartDate.setText(sdf.format(myCalendarStart.getTime()));
    }

    private void updateLabelEnd() {
        String myFormat = "MM/dd/yy";
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);
        editEndDate.setText(sdf.format(myCalendarEnd.getTime()));
    }


        public boolean onCreateOptionsMenu(Menu menu){
        getMenuInflater().inflate(R.menu.menu_vacation_details,menu);
        return true;
        }
        public boolean onOptionsItemSelected(MenuItem item) {
            if (item.getItemId() == android.R.id.home) {
                this.finish();
                return true;
            }
            if (item.getItemId() == R.id.vacationSave) {
                Vacation vacation;
                String myFormat = "MM/dd/yy";
                SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);
                String startDateString = sdf.format(myCalendarStart.getTime());
                String endDateString = sdf.format(myCalendarEnd.getTime());

                if (vacationID == -1) {
                    if (repository.getmAllVacations().size() == 0) vacationID = 1;
                    else
                        vacationID = repository.getmAllVacations().get(repository.getmAllVacations().size() - 1).getVacationID() + 1;
                    vacation = new Vacation(vacationID, editName.getText().toString(), editHotel.getText().toString(),startDateString, endDateString);
                    repository.insert(vacation);
                    this.finish();
                } else {
                    vacation = new Vacation(vacationID, editName.getText().toString(), editHotel.getText().toString(),startDateString, endDateString);
                    repository.update(vacation);
                    this.finish();
                }


                return true;
            }
            if (item.getItemId() == R.id.vacationDelete) {
                for (Vacation vac : repository.getmAllVacations()) {
                    if (vac.getVacationID() == vacationID) currentVacation = vac;
                }
                numExc = 0;
                for (Excursion excursion : repository.getmAllExcursions()) {
                    if (excursion.getVacationID() == vacationID) ++numExc;
                }
                if (numExc == 0) {
                    repository.delete(currentVacation);
                    Toast.makeText(VacationDetails.this, currentVacation.getVacationName() + " was deleted", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(VacationDetails.this, "Can't delete a vacation with excursions", Toast.LENGTH_LONG).show();
                }

            }

            if (item.getItemId() == R.id.startAlert) {
                String dateFromScreen = editStartDate.getText().toString();
                String alert = "Vacation " + name + " is starting";
                setAlert(dateFromScreen, alert);

                return true;
            }

            //sets alert for End Date
            if (item.getItemId() == R.id.endAlert) {
                String dateFromScreen = editEndDate.getText().toString();
                String alert = "Vacation " + name + " is ending";
                setAlert(dateFromScreen, alert);

                return true;
            }


            if (item.getItemId() == R.id.alertBoth) {
                String dateFromScreen = editStartDate.getText().toString();
                String alert = "Vacation " + name + " is starting";
                setAlert(dateFromScreen, alert);
                dateFromScreen = editEndDate.getText().toString();
                alert = "Vacation " + name + " is ending";
                setAlert(dateFromScreen, alert);

                return true;
            }
            if (item.getItemId() == R.id.share) {
                Intent sentIntent = new Intent();
                sentIntent.setAction(Intent.ACTION_SEND);
                sentIntent.putExtra(Intent.EXTRA_TITLE, "Vacation Shared");

                StringBuilder shareData = new StringBuilder();
                shareData.append("Vacation title: " + editName.getText().toString() + "\n");
                shareData.append("Hotel name: " + editHotel.getText().toString() + "\n");
                shareData.append("Start Date: " + editStartDate.getText().toString() + "\n");
                shareData.append("End Date: " + editEndDate.getText().toString() + "\n");
                for (int i = 0; i < filteredExcursions.size(); i++) {
                    shareData.append("Excursion " + (i + 1) + ": " + filteredExcursions.get(i).getExcursionName() + "\n");
                    shareData.append("Excursion " + (i + 1) + " Date: " + filteredExcursions.get(i).getExcursionDate() + "\n");
                }
                sentIntent.putExtra(Intent.EXTRA_TEXT, shareData.toString());
                sentIntent.setType("text/plain");
                Intent shareIntent = Intent.createChooser(sentIntent, null);
                startActivity(shareIntent);
                return true;
            }
        return true;}
    public void setAlert(String dateFromScreen, String alert) {
        String myFormat = "MM/dd/yy";
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);
        Date vacDate = null;
        try {
            vacDate = sdf.parse(dateFromScreen);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        Long trigger = vacDate.getTime();
        Intent intent = new Intent(VacationDetails.this, Receiver.class);
        intent.putExtra("key", alert);
        //PendingIntent sender = PendingIntent.getBroadcast(VacationDetails.this, ++MainActivity.alertNum, intent, PendingIntent.FLAG_IMMUTABLE);
        PendingIntent sender = PendingIntent.getBroadcast(VacationDetails.this, alertNum, intent, PendingIntent.FLAG_IMMUTABLE);
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        alarmManager.set(AlarmManager.RTC_WAKEUP, trigger, sender);
        alertNum = rand.nextInt(99999);
        System.out.println("alertNum Vacation = " + alertNum);
    }
   /* @Override
    protected void onResume(){
        super.onResume();
        List<Excursion> allExcursions = repository.getmAllExcursions();
        RecyclerView recyclerView = findViewById(R.id.RV);
        final ExcursionAdapter excursionAdapter = new ExcursionAdapter(this);
        recyclerView.setAdapter(excursionAdapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        excursionAdapter.setExcursions(allExcursions);
    }*/


}