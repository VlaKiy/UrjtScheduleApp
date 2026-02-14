package com.vlakiy.app.UI;

import android.content.Context;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;

import com.vlakiy.app.core.Schedule;

public class DaysOfWeekSpinner {
    private final Context context;
    private final Spinner spinner;
    private final Schedule schedule;

    private String selectedDayOfWeek;

    public DaysOfWeekSpinner (Context context, Spinner spinner, Schedule schedule) {
        this.context = context;
        this.spinner = spinner;
        this.schedule = schedule;

        setDaysOfWeekAdapter();

        trackSelectedGroup();
    }

    private void setDaysOfWeekAdapter() {
        String[] daysOfWeek = this.schedule.getDaysOfWeek();
        ArrayAdapter<String> daysOfWeekAdapter = new ArrayAdapter<>(this.context, android.R.layout.simple_spinner_dropdown_item, daysOfWeek);
        this.spinner.setAdapter(daysOfWeekAdapter);
    }

    private void trackSelectedGroup() {
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedDayOfWeek = parent.getSelectedItem().toString();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
    }
}
