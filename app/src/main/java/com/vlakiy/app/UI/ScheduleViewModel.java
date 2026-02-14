package com.vlakiy.app.UI;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.vlakiy.app.core.Schedule;
import com.vlakiy.app.core.ScheduleEntities.ScheduleLesson;

public class ScheduleViewModel extends ViewModel {

    private final Schedule schedule;
    private final MutableLiveData<ScheduleLesson[]> lessons = new MutableLiveData<>();
    private final MutableLiveData<String[]> groupNames = new MutableLiveData<>();
    private final MutableLiveData<String[]> daysOfWeek = new MutableLiveData<>();
    private final MutableLiveData<String> selectedGroupName = new MutableLiveData<>();
    private final MutableLiveData<String> selectedDayOfWeek = new MutableLiveData<>();

    public ScheduleViewModel(Schedule schedule) {
        this.schedule = schedule;
    }

    public void updateDaysOfWeek() {
        this.daysOfWeek.setValue(this.schedule.getDaysOfWeek());
    }

    public void updateGroupNames() {
        this.groupNames.setValue(this.schedule.getGroupNames());
    }

    public MutableLiveData<ScheduleLesson[]> getLessons() {
        return lessons;
    }

    public void loadLessons(String selectedGroup, String selectedDayOfWeek) {
        ScheduleLesson[] scheduleLessons = schedule.getLessons(selectedGroup, selectedDayOfWeek);

        lessons.setValue(scheduleLessons);
    }

    public MutableLiveData<String[]> getGroupNames() {
        return groupNames;
    }

    public MutableLiveData<String> getSelectedGroupName() {
        return selectedGroupName;
    }

    public MutableLiveData<String> getSelectedDayOfWeek() {
        return selectedDayOfWeek;
    }

    public MutableLiveData<String[]> getDaysOfWeek() {
        return daysOfWeek;
    }

    public void setSelectedGroupName(String groupName) {
        selectedGroupName.setValue(groupName);
    }

    public void setSelectedDayOfWeek(String dayOfWeek) {
        selectedDayOfWeek.setValue(dayOfWeek);
    }
}