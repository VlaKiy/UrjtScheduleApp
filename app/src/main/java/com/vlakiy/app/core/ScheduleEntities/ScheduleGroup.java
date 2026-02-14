package com.vlakiy.app.core.ScheduleEntities;

import java.util.HashMap;

import com.google.gson.annotations.Expose;
import com.vlakiy.app.core.Schedule;

public class ScheduleGroup {
    @Expose
    private final String groupName;
    @Expose
    private final HashMap<String, ScheduleLesson[]> lessonsMap = new HashMap<>();

    @Expose
    public final boolean isFirstCourse;
    @Expose
    public final int courseNum;

    public ScheduleGroup() {
        groupName = "";
        isFirstCourse = false;
        courseNum = 0;
    }
    
    public ScheduleGroup (String groupName) {
        this.groupName = groupName;
        this.courseNum = Integer.parseInt(groupName.split("-")[1].split("")[0]);
        this.isFirstCourse = groupName.split("-")[1].split("")[0].equals("1");

        if (isFirstCourse) {
            lessonsMap.put(Schedule.MONDAY, new ScheduleLesson[7]);
        }
        else {
            lessonsMap.put(Schedule.MONDAY, new ScheduleLesson[6]);
        }

        lessonsMap.put(Schedule.TUESDAY, new ScheduleLesson[6]);
        lessonsMap.put(Schedule.WEDNESDAY, new ScheduleLesson[6]);
        lessonsMap.put(Schedule.THURSDAY, new ScheduleLesson[6]);
        lessonsMap.put(Schedule.FRIDAY, new ScheduleLesson[6]);
        lessonsMap.put(Schedule.SATURDAY, new ScheduleLesson[4]);
    }

    public String getGroupName() {
        return groupName;
    }

    public void addLesson(ScheduleLesson lesson) throws IndexOutOfBoundsException {
        ScheduleLesson[] lessons = lessonsMap.get(lesson.getDayOfWeek());

        for (int i = 0; i < lessons.length; i++) {
            if (lessons[i] == null) {
                lessons[i] = lesson;
                return;
            }
        }

        throw new IndexOutOfBoundsException("Не удалось добавить урок, потому что массив с уроками переполнен!");
    }

    public void addLessons(ScheduleLesson[] lessons) throws IndexOutOfBoundsException {
        for (ScheduleLesson lesson : lessons) {
            addLesson(lesson);
        }
    }

    public ScheduleLesson[] getLessons(String dayOfWeek) {
        return lessonsMap.get(dayOfWeek);
    }

    public ScheduleLesson[] getLessonsByDay(String dayOfWeek) {
        return lessonsMap.get(dayOfWeek);
    }

    @Override
    public String toString() {
        return "ScheduleGroup{" +
                "groupName='" + groupName + '\'' +
                ", lessonsMap=" + lessonsMap +
                ", isFirstCourse=" + isFirstCourse +
                ", courseNum=" + courseNum +
                '}';
    }

    public ScheduleLesson getLesson(String dayOfWeek, String lessonNumber) {
        for (ScheduleLesson lesson : lessonsMap.get(dayOfWeek)) {
            if (lesson == null) {
                for (int i = 0; i < lessonsMap.get(dayOfWeek).length; i++) {
                    System.out.println("Lesson is null " + this.getGroupName() + " day: " + dayOfWeek);
                }

            }

            if (lesson.getNumber().equals(lessonNumber)) {
                return lesson;
            }
        }

        return null;
    }
}
