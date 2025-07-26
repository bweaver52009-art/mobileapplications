package com.example.myapplication.UI;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.EditText;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.myapplication.Entities.Excursion;
import com.example.myapplication.R;
import com.example.myapplication.database.Repository;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class ExcursionDetails extends AppCompatActivity {
    Repository repository;
    String exName;

    String exDate;
    int excursionID;
    int vacationID;
    EditText editExName;

    EditText editExDate;
    DatePickerDialog.OnDateSetListener excursionDate;
    final Calendar excCalendarDate = Calendar.getInstance();
   // EditText editNote;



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
        //editExName.setText(exName);
        //editExDate.setText(exDate);
        String myFormat = "MM/dd/yy";
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);


        //editNote=findViewById(R.id.editNote);

        //RecyclerView recyclerView = findViewById(R.id.excursionRV);
        repository = new Repository(getApplication());
       // final ExcursionAdapter excursionAdapter = new ExcursionAdapter(this);
        //recyclerView.setAdapter(excursionAdapter);
        //recyclerView.setLayoutManager(new LinearLayoutManager(this));
        //List<Excursion> filteredExcursions = new ArrayList<>();
       /* if (exDate != null) {
            try {
                Date excursionDate = sdf.parse(exDate);
                excCalendarDate.setTime(excursionDate);
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }*/
    }
    public boolean onCreateOptionsMenu(Menu menu){
        getMenuInflater().inflate(R.menu.menu_excursion_details,menu);
        return true;
    }

    public boolean onOptionsItemSelected(MenuItem item){

        if (item.getItemId() == android.R.id.home) {
            this.finish();
            return true;
        }

        if(item.getItemId()==R.id.exSave){
            Excursion excursion;
            if(excursionID== -1){
                if (repository.getmAllExcursions().size() == 0) excursionID = 1;
                else excursionID = repository.getmAllExcursions().get(repository.getmAllExcursions().size()-1).getExcursionID() + 1;
                excursion = new Excursion(excursionID, editExName.getText().toString(), editExDate.getText().toString(), vacationID);
                repository.insert(excursion);
                this.finish();
            }
            else {
                excursion = new Excursion(excursionID, editExName.getText().toString(), editExDate.getText().toString(), vacationID);
                repository.update(excursion);
                this.finish();
            }

        }
        return true;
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

}