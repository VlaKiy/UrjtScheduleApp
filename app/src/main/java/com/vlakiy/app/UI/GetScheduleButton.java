package com.vlakiy.app.UI;

import android.content.Context;
import android.widget.Button;

import com.vlakiy.app.core.Schedule;

public class GetScheduleButton {
    private final Context context;
    private final Button button;
    private final Schedule schedule;

    public GetScheduleButton(Context context, Button button, Schedule schedule) {
        this.context = context;
        this.button = button;
        this.schedule = schedule;


    }


    public Button getButton() {
        return button;
    }
}
