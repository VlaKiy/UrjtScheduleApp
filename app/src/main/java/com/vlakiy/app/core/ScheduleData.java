package com.vlakiy.app.core;

import com.google.gson.annotations.Expose;
import com.vlakiy.app.core.Exceptions.ScheduleInitializationException;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.FileNotFoundException;
import java.io.IOException;

public class ScheduleData {
    private static final Logger log = LogManager.getLogger(ScheduleData.class);
    private final String SCHEDULE_DATA_FILENAME = "schedule.json";
    private final String SCHEDULE_DATA_PATH;

    @Expose
    private long lastModified;

    public ScheduleData(String scheduleDataPath) {
        SCHEDULE_DATA_PATH = scheduleDataPath + "/" + SCHEDULE_DATA_FILENAME;

        try {
            loadScheduleDataFromJson();
        } catch (IOException e) {
            log.error("Не удалось инициализировать ScheduleData! Ошибка:", e);
        }

    }

    public void save() throws IOException {
        JsonFileWorker.save(SCHEDULE_DATA_PATH, this);
    }

    private void loadScheduleDataFromJson() throws IOException {
        try {
            ScheduleData data = JsonFileWorker.readClass(SCHEDULE_DATA_PATH, ScheduleData.class);
            this.lastModified = data.getLastModified();
        } catch (FileNotFoundException e) {
            this.lastModified = 0;
            save();
        }
    }

    public long getLastModified() {
        return lastModified;
    }

    public void setLastModified(long lastModified) {
        this.lastModified = lastModified;
    }
}
