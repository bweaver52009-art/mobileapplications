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

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class ExcursionDetails extends AppCompatActivity {
    Repository repository;
    String exName;

    String exDate;
    int excursionID;
    int vacationID;
    EditText editExName;

    EditText editExDate;
    Excursion currentExcursion;
    DatePickerDialog.OnDateSetListener excursionDate;
    final Calendar excCalendarDate = Calendar.getInstance();
    Random rand = new Random();
    int alertNum = rand.nextInt(99999);



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_excursion_details);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        editExName =findViewById(R.id.editExName);
        editExDate = findViewById(R.id.editExcDate);
        vacationID = getIntent().getIntExtra("vacationID", -1);
        exName = getIntent().getStringExtra("excursionName");
        exDate = getIntent().getStringExtra("excursionDate");
        excursionID = getIntent().getIntExtra("excursionID", -1);
        editExName.setText(exName);
        editExDate.setText(exDate);
        String myFormat = "MM/dd/yy";
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);
        int alertNum  = rand.nextInt(99999);


        //editNote=findViewById(R.id.editNote);

        RecyclerView recyclerView = findViewById(R.id.excursionRV);
        repository = new Repository(getApplication());
        final ExcursionAdapter excursionAdapter = new ExcursionAdapter(this);
        recyclerView.setAdapter(excursionAdapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        List<Excursion> filteredExcursions = new ArrayList<>();
        if (exDate != null) {
            try {
                Date excursionDate = sdf.parse(exDate);
                excCalendarDate.setTime(excursionDate);
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }



        editExDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Date date;
                String info = editExDate.getText().toString();
                if (info.equals("")) info = exDate;
                try {
                    excCalendarDate.setTime(sdf.parse(info));
                } catch (ParseException e) {
                    e.printStackTrace();
                }
                new DatePickerDialog(ExcursionDetails.this, excursionDate, excCalendarDate
                        .get(Calendar.YEAR), excCalendarDate.get(Calendar.MONTH),
                        excCalendarDate.get(Calendar.DAY_OF_MONTH)).show();
            }
        });

        //sets the calendar instance to whatever is selected
        excursionDate = new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                excCalendarDate.set(Calendar.YEAR, year);
                excCalendarDate.set(Calendar.MONTH, month);
                excCalendarDate.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                updateLabel();
            }
        };
    }


    private void updateLabel() {
        String myFormat = "MM/dd/yy";
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);
        editExDate.setText(sdf.format(excCalendarDate.getTime()));
    }

    private boolean isValidDate(String dateStr) {
        String myFormat = "MM/dd/yy";
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);
        sdf.setLenient(false);
        try {
            sdf.parse(dateStr);
            return true;
        } catch (ParseException e) {
            return false;
        }}



    public boolean onCreateOptionsMenu(Menu menu){
        getMenuInflater().inflate(R.menu.menu_excursion_details,menu);
        return true;
    }

    public boolean onOptionsItemSelected(MenuItem item) {

        if (item.getItemId() == android.R.id.home) {
            this.finish();
            return true;
        }

        if (item.getItemId() == R.id.exSave) {
            String myFormat = "MM/dd/yy";
            SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);
            String excursionDateString = sdf.format(excCalendarDate.getTime());
            try {
                sdf.parse(excursionDateString);
            } catch (ParseException e) {
                Toast.makeText(this, "Invalid date format", Toast.LENGTH_LONG).show();
                return true;
            }
            Vacation vacation = null;
            List<Vacation> vacations = repository.getmAllVacations();
            for (Vacation vac : vacations) {
                if (vac.getVacationID() == vacationID) {
                    vacation = vac;
                }}
            try {
                Date excursionDate = sdf.parse(excursionDateString);
                Date startDate = sdf.parse(vacation.getStartDate());
                Date endDate = sdf.parse(vacation.getEndDate());
                if (excursionDate.before(startDate) || excursionDate.after(endDate)) {
                    Toast.makeText(this, "Excursion Date must be within the Vacation's Start and End dates", Toast.LENGTH_LONG).show();
                    return true;
                } else {
                Excursion excursion;
                if (excursionID == -1) {
                    if (repository.getmAllExcursions().size() == 0) excursionID = 1;
                    else
                        excursionID = repository.getmAllExcursions().get(repository.getmAllExcursions().size() - 1).getExcursionID() + 1;
                    excursion = new Excursion(excursionID, editExName.getText().toString(), excursionDateString, vacationID);

                    repository.insert(excursion);
                    this.finish();
                } else {
                    excursion = new Excursion(excursionID, editExName.getText().toString(), excursionDateString, vacationID);
                    repository.update(excursion);
                    this.finish();
                }

            } } catch (ParseException e) {
                e.printStackTrace();
            }
            return true;
        }
        if (item.getItemId() == R.id.exDelete) {
            for (Excursion excursion : repository.getmAllExcursions()) {
                if (excursion.getExcursionID() == excursionID) currentExcursion = excursion;
            }
            repository.delete(currentExcursion);
            Toast.makeText(ExcursionDetails.this, currentExcursion.getExcursionName() + " was deleted", Toast.LENGTH_LONG).show();
            ExcursionDetails.this.finish();
        }
        if (item.getItemId() == R.id.exAlert) {
            String dateFromScreen = editExDate.getText().toString();
            String alert = "Excursion " + exName + " is today";

            String myFormat = "MM/dd/yy";
            SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);
            Date myDate = null;
            try {
                myDate = sdf.parse(dateFromScreen);
            } catch (ParseException e) {
                e.printStackTrace();
            }
            Long trigger = myDate.getTime();
            Intent intent = new Intent(ExcursionDetails.this, Receiver.class);
            intent.putExtra("key", alert);

            PendingIntent sender = PendingIntent.getBroadcast(ExcursionDetails.this, alertNum, intent, PendingIntent.FLAG_IMMUTABLE);
            AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            alarmManager.set(AlarmManager.RTC_WAKEUP, trigger, sender);
            alertNum = rand.nextInt(99999);
            System.out.println("alertNum Excursion = " + alertNum);

            return true;
        }

        return super.onOptionsItemSelected(item);
    }


    /*@Override
    protected void onResume(){
        super.onResume();
        List<Excursion> allExcursions = repository.getAllExcursions();
        RecyclerView recyclerView = findViewById(R.id.excursionRV);
        final ExcursionAdapter excursionAdapter = new ExcursionAdapter(this);
        recyclerView.setAdapter(excursionAdapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        excursionAdapter.setExcursions(allExcursions);
    }*/


     @Override
    protected void onResume() {
        super.onResume();

        updateLabel();
    }}