package com.vlakiy.app.core.ScheduleEntities;

import static com.vlakiy.app.core.utils.StringUtil.getEmptyStringIfNull;

import androidx.annotation.NonNull;

import com.google.gson.annotations.Expose;

public class ScheduleLesson {
    public static final int WRAP_NAME_OF_LESSON_LETTERS_AMOUNT = 24;
    @Expose
    private final String number;
    @Expose
    private final String time;
    @Expose
    private final String nameOfLesson;
    @Expose
    private final String classRoom;
    @Expose
    private String wrappedNameOfLesson;
    @Expose
    private String teacherName;
    @Expose
    private final String groupName;
    @Expose
    private final String dayOfWeek;

    public ScheduleLesson() {
        number = "";
        time = "";
        nameOfLesson = "";
        classRoom = "";
        teacherName = "";
        groupName = "";
        dayOfWeek = "";
    }

    public ScheduleLesson (String number, String time, String nameOfLesson,
                           String classRoom, String teacherName,
                           String groupName, String dayOfWeek) {

        this.number = normalizeNumberFormat(number);
        this.time = normalizeTimeFormat(time);
        this.nameOfLesson = normalizeNameOfLessonFormat(nameOfLesson);
        this.wrappedNameOfLesson = getWrappedNameOfLessonFormat();
        this.classRoom = getEmptyStringIfNull(classRoom);
        this.teacherName = getEmptyStringIfNull(teacherName);
        this.groupName = getEmptyStringIfNull(groupName);
        this.dayOfWeek = getEmptyStringIfNull(dayOfWeek);
    }

    @NonNull
    private static String normalizeNumberFormat(String number) {
        return getEmptyStringIfNull(number).replaceAll("\\s+", "");
    }

    @NonNull
    private String getWrappedNameOfLessonFormat() {
        if (this.nameOfLesson.length() > WRAP_NAME_OF_LESSON_LETTERS_AMOUNT) {
            return this.nameOfLesson.substring(0, WRAP_NAME_OF_LESSON_LETTERS_AMOUNT - 1) + "...";
        }

        return this.nameOfLesson;
    }

    @NonNull
    private static String normalizeNameOfLessonFormat(String nameOfLesson) {
        return getEmptyStringIfNull(nameOfLesson).replaceAll("\\s+", " ");
    }

    @NonNull
    private static String normalizeTimeFormat(String time) {
        return getEmptyStringIfNull(String.join(" - ", time.replace('\n', ' ').split(" ")));
    }


    public String getNumber() {
        return number;
    }

    public String getClassRoom() {
        return classRoom;
    }

    public String getGroupName() {
        return groupName;
    }

    public String getNameOfLesson() {
        return nameOfLesson;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public String getTime() {
        return time;
    }

    public String getDayOfWeek() {
        return dayOfWeek;
    }

    public void setTeacherName(String newTeacherName) {
        this.teacherName = newTeacherName;
    }

    public String getWrappedNameOfLesson() {
        return wrappedNameOfLesson;
    }

    @Override
    public String toString() {
        return "ScheduleLesson{" +
                "number='" + number + '\'' +
                ", time='" + time + '\'' +
                ", nameOfLesson='" + nameOfLesson + '\'' +
                ", classRoom='" + classRoom + '\'' +
                ", teacherName='" + teacherName + '\'' +
                ", groupName='" + groupName + '\'' +
                ", dayOfWeek='" + dayOfWeek + '\'' +
                '}';
    }
}
