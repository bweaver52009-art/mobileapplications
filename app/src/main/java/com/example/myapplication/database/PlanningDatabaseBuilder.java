package com.example.myapplication.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.myapplication.DAO.ExcursionDAO;
import com.example.myapplication.DAO.VacationDAO;
import com.example.myapplication.Entities.Excursion;
import com.example.myapplication.Entities.Vacation;

@Database(entities = {Vacation.class,Excursion.class}, version = 4, exportSchema = false)
public abstract class PlanningDatabaseBuilder extends RoomDatabase {
    public abstract VacationDAO vacationDAO();
    public abstract ExcursionDAO excursionDAO();
    private static volatile PlanningDatabaseBuilder INSTANCE;

    static PlanningDatabaseBuilder getDatabase(final Context context){
        if(INSTANCE==null){
            synchronized (PlanningDatabaseBuilder.class){
                if (INSTANCE==null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(), PlanningDatabaseBuilder.class, "MyVacationDatabase.db")
                            .fallbackToDestructiveMigration()
                            .build();


                }
            }
        }
        return INSTANCE;
    }
}
