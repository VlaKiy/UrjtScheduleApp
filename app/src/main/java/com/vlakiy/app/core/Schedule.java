package com.vlakiy.app.core;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;

import com.vlakiy.app.core.Exceptions.ScheduleConnectException;
import com.vlakiy.app.core.Exceptions.ScheduleDownloadException;
import com.vlakiy.app.core.Exceptions.ScheduleInitializationException;
import com.vlakiy.app.core.ScheduleEntities.ScheduleGroup;
import com.vlakiy.app.core.ScheduleEntities.ScheduleLesson;
import com.vlakiy.app.core.interfaces.ScheduleDownloader;
import com.vlakiy.app.core.interfaces.ScheduleParser;

public class Schedule {

    public static final String MONDAY = "пн";
    public static final String TUESDAY = "вт";
    public static final String WEDNESDAY = "ср";
    public static final String THURSDAY = "чт";
    public static final String FRIDAY = "пт";
    public static final String SATURDAY = "сб";

    static final public String SCHEDULE_URL_FROM_DOWNLOAD = "https://getfile.dokpub.com/yandex/get/https://disk.yandex.ru/i/0_vCJnMYg2rr-g";

    private static final String GROUPS_DATA_FILENAME = "groups.json";
    private static final Logger log = LogManager.getLogger(Schedule.class);
    private final String GROUPS_DATA_PATH;

    private ScheduleGroup[] scheduleGroupsData;

    private final Connector connector;
    private final ScheduleData scheduleData;
    ScheduleDownloader downloader;
    private final ScheduleParser tableParser;

    public Schedule (ScheduleDownloader downloader, Connector connector, ScheduleData scheduleData, ScheduleParser parser) {
        this.downloader = downloader;
        this.connector = connector;
        this.scheduleData = scheduleData;
        this.tableParser = parser;

        GROUPS_DATA_PATH = this.downloader.getPathToDownload() + "/" + GROUPS_DATA_FILENAME;
    }

    public boolean tryLoadGroups() {
        try {
            if (isScheduleModified()) {
                if (tryUpdateScheduleFromServer()) return true;
                log.error("Не удалось загрузить группы с таблицы!");

                if (tryLoadGroupsFromJson()) return true;
                log.error("Не удалось загрузить группы ни из JSON, ни из таблицы!");

                return false;
            } else {
                if (tryLoadGroupsFromJson()) return true;
                log.error("Не удалось загрузить группы ни из JSON, ни из таблицы!");

                return false;
            }
        } catch (ScheduleConnectException e) {
            log.warn("Не удалось проверить изменения расписания. Пробуем загрузку из JSON...", e);
            if (tryLoadGroupsFromJson()) return true;
            if (tryLoadFromParserAndSaveJson()) return true;

            log.error("Не удалось загрузить группы ни из JSON, ни из таблицы.");
            return false;
        }
    }

    private boolean trySaveScheduleData() {
        try {
            this.scheduleData.setLastModified(connector.getLastModified());
            this.scheduleData.save();
            return true;
        } catch (ScheduleConnectException | IOException e) {
            log.warn("Не удалось сохранить ScheduleData!", e);
            return false;
        }
    }

    private boolean tryDownloadScheduleFile() {
        String filename = tableParser.getTableFilename();

        try {
            downloader.download(connector, filename);
            log.info("Расписание успешно скачано!");
            return true;
        } catch (ScheduleDownloadException e) {
            log.warn("Не удалось скачать расписание из интернета!", e);
        } catch (Exception e) {
            log.error("Неизвестная ошибка при скачивании расписания!", e);
        }

        return false;
    }

    private boolean tryUpdateScheduleFromServer() {
        if (!trySaveScheduleData())
            log.warn("Не удалось сохранить ScheduleData!");

        if (tryDownloadScheduleFile()) {
            if (tryLoadFromParserAndSaveJson()) return true;
            log.error("Не удалось загрузить группы из таблицы!");
            return false;
        }

        return false;
    }

    private boolean trySaveGroupsToJson() {
        try {
            saveGroupsToJson();
            return true;
        } catch (IOException e) {
            log.warn("Не удалось сохранить группы в JSON!", e);
            return false;
        }
    }

    private boolean tryLoadFromParserAndSaveJson() {
        if (tryLoadGroupsFromParser()) {
            if (trySaveGroupsToJson()) return true;
            log.warn("Не удалось сохранить группы в JSON!");
            return true;
        }
        return false;
    }


    private boolean tryLoadGroupsFromJson() {
        try {
            loadGroupsFromJson();
            return true;
        } catch (ScheduleInitializationException e) {
            log.warn("Не удалось загрузить группы из JSON!", e);
            return false;
        }
    }

    private boolean tryLoadGroupsFromParser() {
        try {
            loadGroupsFromParser();
            return true;
        } catch (ScheduleInitializationException e) {
            log.error("Не удалось загрузить данные из таблицы!", e);
            return false;
        }
    }

    private void loadGroupsFromParser() throws ScheduleInitializationException {
        try {
            this.scheduleGroupsData = tableParser.getGroupsData();

            if (scheduleGroupsData == null || scheduleGroupsData.length == 0) {
                log.error("scheduleGroupsData пуст или не содержит данных о группах!");
                throw new ScheduleInitializationException("scheduleGroupsData пуст или не содержит данных о группах!");
            }

            log.info("Расписание успешно инициализировано через таблицу!");
        } catch (IOException e) {
            log.error("Не удалось получить группы из парсера", e);
            throw new ScheduleInitializationException("Не удалось получить группы из парсера", e);
        }
    }


    private void loadGroupsFromJson() throws ScheduleInitializationException {
        try {
            this.scheduleGroupsData = JsonFileWorker.readClasses(GROUPS_DATA_PATH, ScheduleGroup.class);

            if (scheduleGroupsData == null || this.scheduleGroupsData.length == 0) {
                log.error("scheduleGroupsData не содержит данных о группах!");
                throw new ScheduleInitializationException("scheduleGroupsData не содержит данных о группах!");
            }

            log.info("Расписание успешно инициализированно через JSON!");
        } catch (IOException e) {
            log.error("Ошибка чтения JSON файла групп по пути: {}", GROUPS_DATA_PATH, e);
            throw new ScheduleInitializationException("Ошибка чтения JSON файла групп по пути: " + GROUPS_DATA_PATH, e);
        }
    }

    public ScheduleLesson[] getLessons(String groupName, String dayOfWeek) {
        if (scheduleGroupsData == null)
            return null;

        for (ScheduleGroup scheduleGroupsDatum : scheduleGroupsData) {
            if (groupName.equals(scheduleGroupsDatum.getGroupName())) {
                return scheduleGroupsDatum.getLessons(dayOfWeek);
            }
        }

        return null;
    }

    private boolean isScheduleModified() throws ScheduleConnectException {
        long jsonLastModified = this.scheduleData.getLastModified();
        long connectionLastModified;

        try {
            connectionLastModified = this.connector.getLastModified();
        } catch (ScheduleConnectException e) {
            log.error("Не удалось подключиться к серверу!", e);
            throw new ScheduleConnectException("Не удалось подключиться к серверу! ", e);
        }

        log.warn("Local lastModified: {}", jsonLastModified);
        log.warn("Server lastModified: {}", connectionLastModified);

        if (connectionLastModified == 0) {
            log.error("Не удалось определить время последнего изменения расписания!");
            throw new ScheduleConnectException("Не удалось определить время последнего изменения расписания!");
        }

        return jsonLastModified != connectionLastModified;
    }

    private void saveGroupsToJson() throws IOException {
        JsonFileWorker.save(GROUPS_DATA_PATH, scheduleGroupsData);
    }

    public String[] getGroupNames() {
        if (scheduleGroupsData == null)
            return new String[0];

        String[] groupsNames = new String[scheduleGroupsData.length];

        for (int i = 0; i < scheduleGroupsData.length; i++) {
            groupsNames[i] = scheduleGroupsData[i].getGroupName();
        }

        return groupsNames;
    }

    public String[] getDaysOfWeek() {
        return new String[]{"пн", "вт", "ср", "чт", "пт", "сб"};
    }
}
