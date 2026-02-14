package com.vlakiy.app.core;

import com.alibaba.excel.EasyExcel;
import com.vlakiy.app.core.ScheduleEntities.ScheduleGroup;
import com.vlakiy.app.core.interfaces.ScheduleParser;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ScheduleExcelParser implements ScheduleParser {
    private static final Logger log = LogManager.getLogger(ScheduleExcelParser.class);
    private final String SCHEDULE_TABLE_FILENAME = "scheduleTable.xlsx";
    private final String SCHEDULE_TABLE_PATH;

    private final String SHEETNAME_COURSE_1 = "ЗАМЕНЫ 1 КУРС";
    private final String SHEETNAME_COURSE_2 = "ЗАМЕНЫ 2 КУРС";
    private final String SHEETNAME_COURSE_3 = "ЗАМЕНЫ 3 КУРС";
    private final String SHEETNAME_COURSE_4 = "ЗАМЕНЫ 4 КУРС";
    private final String[] COURSE_SHEETNAMES = new String[]{
            SHEETNAME_COURSE_1,
            SHEETNAME_COURSE_2,
            SHEETNAME_COURSE_3,
            SHEETNAME_COURSE_4
    };

    public ScheduleExcelParser(String scheduleTablePath) {
        SCHEDULE_TABLE_PATH = scheduleTablePath + "/" + SCHEDULE_TABLE_FILENAME;
    }

    @Override
    public ScheduleGroup[] getGroupsData() {
        List<ScheduleGroup[]> rawGroupArrays = readAllSheets();
        List<ScheduleGroup> flatGroups = flattenGroupArrays(rawGroupArrays);
        return flatGroups.toArray(new ScheduleGroup[0]);
    }

    private List<ScheduleGroup[]> readAllSheets() {
        List<ScheduleGroup[]> result = new ArrayList<>();
        for (String sheetName : COURSE_SHEETNAMES) {
            result.add(readSheet(sheetName));
        }
        return result;
    }

    private ScheduleGroup[] readSheet(String sheetName) {
        try {
            ScheduleExcelListener listener = new ScheduleExcelListener();
            EasyExcel.read(SCHEDULE_TABLE_PATH, listener)
                    .sheet(sheetName)
                    .headRowNumber(0)
                    .doRead();

            return listener.getGroupsData();
        } catch (Exception e) {
            log.error("Ошибка при чтении листа '{}': {}", sheetName, e);
            return new ScheduleGroup[0];
        }
    }

    private List<ScheduleGroup> flattenGroupArrays(List<ScheduleGroup[]> groupsArray) {
        List<ScheduleGroup> result = new ArrayList<>();
        for (ScheduleGroup[] array : groupsArray) {
            result.addAll(Arrays.asList(array));
        }
        return result;
    }


    @Override
    public String getTableFilename() {
        return SCHEDULE_TABLE_FILENAME;
    }
}
