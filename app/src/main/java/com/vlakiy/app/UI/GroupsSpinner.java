package com.vlakiy.app.UI;

import android.content.Context;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;

import com.vlakiy.app.core.Schedule;

public class GroupsSpinner {
    private final Context context;
    private final Spinner spinner;
    private final Schedule schedule;
    
    private String selectedGroupName;

    public GroupsSpinner (Context context, Spinner spinner, Schedule schedule) {
        this.context = context;
        this.spinner = spinner;
        this.schedule = schedule;

        setGroupNamesAdapter();

        trackSelectedGroup();
    }

    private void setGroupNamesAdapter() {
        String[] groupNames = this.schedule.getGroupNames();
        ArrayAdapter<String> groupsAdapter = new ArrayAdapter<>(this.context, android.R.layout.simple_spinner_dropdown_item, groupNames);
        this.spinner.setAdapter(groupsAdapter);
    }

    private void trackSelectedGroup() {
        this.spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedGroupName = parent.getSelectedItem().toString();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
    }
}
