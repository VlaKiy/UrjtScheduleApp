package com.vlakiy.app.core;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.read.listener.ReadListener;
import com.vlakiy.app.core.ScheduleEntities.ScheduleGroup;
import com.vlakiy.app.core.ScheduleEntities.ScheduleLesson;
import com.vlakiy.app.core.enums.ScheduleRowTypes;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.HashMap;
import java.util.Map;

public class ScheduleExcelListener implements ReadListener<Map<Integer, String>> {

    public static final int START_GROUPNAMES_INDEX = 3;
    public static final int LESSON_NUMBER_CELL_INDEX = 1;
    public static final int LESSON_TIME_CELL_INDEX = 2;
    private static final Logger log = LogManager.getLogger(ScheduleExcelListener.class);
    private final int SECOND_HEADER_ROW_INDEX = 13;

    private int currentRowIndex = 0;
    private int headerRowIndex = SECOND_HEADER_ROW_INDEX;
    private int lastGroupIndex = 0;
    private int currentOffsetFactor = 2;
    private int currentDayOfWeekNum = 0;
    private String currentDayOfWeek = "пн";
    private boolean isFirstCourse = false;
    private boolean mainHeaderWasRead = false;
    private ScheduleRowTypes lastRowType = ScheduleRowTypes.MainHeader;
    private ScheduleRowTypes currentRowType = null;
    private Map<Integer, String> lastRowData;

    private Map<Integer, ScheduleGroup> groups = new HashMap<>();

    @Override
    public void invoke(Map<Integer, String> data, AnalysisContext context) {
        updateCurrentRowType(data);

        //log.error("Current row type is: {}", currentRowType);
        //log.error("Current row index is: {}", currentRowIndex);

        if (lastRowType == ScheduleRowTypes.Teachers && currentRowType == ScheduleRowTypes.Teachers) {
            return;
        }

        if (lastRowType == ScheduleRowTypes.Lessons
                && (currentRowType == ScheduleRowTypes.Lessons || currentRowType == ScheduleRowTypes.Header) ) {
            currentRowIndex++;
            //log.error("Add 1 to currentRowIndex, now is: {}", currentRowIndex);
        }

        if (currentRowType == ScheduleRowTypes.Header) {
            updateHeaderRowIndex();
            //log.error("Update header row index is: {}", headerRowIndex);

            updateCurrentDayOfWeek();
            //log.error("Update current day of week is: {}", currentDayOfWeek);
        }

        if (currentRowType == ScheduleRowTypes.MainHeader) {
            updateGroups(data);

            isFirstCourse = groups.get(START_GROUPNAMES_INDEX).isFirstCourse;

            if (isFirstCourse) {
                headerRowIndex++;
                //log.error("Add 1 to headerRowIndex, now is: {}", headerRowIndex);
            }

            mainHeaderWasRead = true;
        }

        // Если это Линейка или строка уроков
        if (currentRowType == ScheduleRowTypes.EventLessons || currentRowType == ScheduleRowTypes.Lessons) {
            addLessonsToGroups(data);
        }
        else if (currentRowType == ScheduleRowTypes.Teachers) { // Иначе если это строка с преподавателями
            addTeachersToLessonsOfGroup(data);
        }

        lastRowData = data;
        //log.error("Save data to lastRowData: {}", data);

        lastRowType = currentRowType;
        //log.error("lastRowType is: {}", lastRowType);

        currentRowIndex++;
        //log.error("Add 1 to currentRowIndex, now is: {}", currentRowIndex);
        //log.error("---------------------END ROW-----------------------");
    }

    private void updateCurrentRowType(Map<Integer, String> data) {
        currentRowType = getCurrentRowType(data);
    }

    private ScheduleRowTypes getCurrentRowType(Map<Integer, String> data) {
         if (data.get(LESSON_NUMBER_CELL_INDEX) == null && data.get(LESSON_TIME_CELL_INDEX) == null) {
            return ScheduleRowTypes.Teachers;
         } else if (data.get(LESSON_TIME_CELL_INDEX) != null && data.get(LESSON_TIME_CELL_INDEX).equals("Время")) {
            if (mainHeaderWasRead) {
                return ScheduleRowTypes.Header;
            }

            return ScheduleRowTypes.MainHeader;
        } else if ((data.get(LESSON_NUMBER_CELL_INDEX) == null || data.get(LESSON_NUMBER_CELL_INDEX).replaceAll("\\s+", "").isEmpty()) 
                 && data.get(LESSON_TIME_CELL_INDEX) != null) {
            return ScheduleRowTypes.EventLessons;
        } else if (data.get(LESSON_NUMBER_CELL_INDEX) != null && data.get(LESSON_TIME_CELL_INDEX) != null) {
            return ScheduleRowTypes.Lessons;
        }

        return null;
    }

    private void addTeachersToLessonsOfGroup(Map<Integer, String> data) {
        for (int cellNum = START_GROUPNAMES_INDEX; cellNum < data.size(); cellNum += 2) {

            // Если значение ячейки у нас пустое
            // Или если номер строки равен отступу (а там еще раз повторяется header), то мы делаем следующую итерацию
            if (data.get(cellNum) == null || data.get(cellNum).isEmpty() || currentRowIndex == headerRowIndex)
                continue;

            String lessonNumber = lastRowData.get(LESSON_NUMBER_CELL_INDEX);
            String lessonTeacher = data.get(cellNum);

            ScheduleGroup group = groups.get(cellNum);

            ScheduleLesson lesson = group.getLesson(currentDayOfWeek, lessonNumber);

            lesson.setTeacherName(lessonTeacher);
        }
    }

    private void addLessonsToGroups(Map<Integer, String> data) {
        String lessonNumber = data.get(LESSON_NUMBER_CELL_INDEX);
        String lessonTime = data.get(LESSON_TIME_CELL_INDEX);
        String lessonDayOfWeek = currentDayOfWeek;

        for (int cellNum = START_GROUPNAMES_INDEX; cellNum < lastGroupIndex+1; cellNum += 2) {
            String lessonName = data.get(cellNum);
            String lessonClassroom = data.get(cellNum + 1);

            ScheduleGroup group = groups.get(cellNum);

            ScheduleLesson lesson = new ScheduleLesson(
                    lessonNumber,
                    lessonTime,
                    lessonName,
                    lessonClassroom,
                    "",
                    group.getGroupName(),
                    lessonDayOfWeek
            );

            group.addLesson(lesson);
        }
    }

    private void updateHeaderRowIndex() {
        headerRowIndex = SECOND_HEADER_ROW_INDEX * currentOffsetFactor;
        currentOffsetFactor++;

        if (groups.get(START_GROUPNAMES_INDEX).isFirstCourse) {
            headerRowIndex++;
        }
    }

    private void updateGroups(Map<Integer, String> data) {
        for (int cellNum = START_GROUPNAMES_INDEX; cellNum < data.size(); cellNum++) {

            // Если значение ячейки у нас пустое, то мы делаем следующую итерацию
            if (data.get(cellNum) == null || data.get(cellNum).isEmpty())
                continue;

            groups.put(cellNum, new ScheduleGroup(data.get(cellNum)));

            if (lastGroupIndex < cellNum) {
                lastGroupIndex = cellNum;
            }
        }
    }

    private void updateCurrentDayOfWeek() {
        currentDayOfWeekNum++;

        switch (currentDayOfWeekNum) {
            case 0:
                currentDayOfWeek = Schedule.MONDAY;
                break;
            case 1:
                currentDayOfWeek = Schedule.TUESDAY;
                break;
            case 2:
                currentDayOfWeek = Schedule.WEDNESDAY;
                break;
            case 3:
                currentDayOfWeek = Schedule.THURSDAY;
                break;
            case 4:
                currentDayOfWeek = Schedule.FRIDAY;
                break;
            case 5:
                currentDayOfWeek = Schedule.SATURDAY;
                break;
        }
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {

    }

    public ScheduleGroup[] getGroupsData() {
        return this.groups.values().toArray(new ScheduleGroup[0]);
    }
}
