package com.vlakiy.app.UI;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.vlakiy.app.core.Schedule;

public class ScheduleViewModelFactory implements ViewModelProvider.Factory {
    private Schedule schedule;

    public ScheduleViewModelFactory(Schedule schedule) {
        this.schedule = schedule;
    }

    @NonNull
    @Override
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(ScheduleViewModel.class)) {
            return (T) new ScheduleViewModel(schedule);
        }
        throw new IllegalArgumentException("Unknown ViewModel class");
    }
}
