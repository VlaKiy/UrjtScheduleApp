package com.vlakiy.app.core;

import com.vlakiy.app.core.Exceptions.ScheduleDownloadException;
import com.vlakiy.app.core.interfaces.ScheduleDownloader;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.*;

public class DownloaderFromUrl implements ScheduleDownloader {
    private static final Logger log = LogManager.getLogger(DownloaderFromUrl.class);
    private final String PATH_TO_DOWNLOAD;

    public DownloaderFromUrl(String pathToDownload) {
        this.PATH_TO_DOWNLOAD = pathToDownload;
    }

    public void download(Connector connector, String fileName) throws ScheduleDownloadException {
        try {
            downloadFromConnector(connector, fileName);
        } catch (IOException e) {
            throw new ScheduleDownloadException("Не удалось скачать файл! ", e);
        }
    }

    private void downloadFromConnector(Connector connector, String fileName) throws IOException {
        try {
            connector.connect();

            if (!connector.isResponseOk()) {
                log.error("Сервер вернул неуспешный ответ!");
                throw new IOException("Сервер вернул неуспешный ответ!");
            }

            if (!connector.hasContent()) {
                log.error("Файл на сервере не был найден!");
                throw new FileNotFoundException("Файл на сервере не был найден!");
            }

            File file = new File(PATH_TO_DOWNLOAD + File.separator + fileName);

            try (InputStream input = connector.getInputStream();
                 FileOutputStream output = new FileOutputStream(file)) {

                writeFromInputToFile(input, output, connector.getContentLength());

                log.info("Файл {} успешно загружен.", fileName);
            }

        } catch (IOException e) {
            log.error("Ошибка при скачивании файла {}: {}", fileName, e.getMessage());
            throw new IOException("Не удалось скачать файл: " + fileName, e);
        } finally {
            connector.disconnect();
        }
    }


    private void writeFromInputToFile(InputStream input, FileOutputStream output, int contentLength) throws IOException {
        byte[] buffer = new byte[contentLength];
        int bytesRead;

        try {
            while ((bytesRead = input.read(buffer)) != -1) {
                output.write(buffer, 0, bytesRead);
            }
        } catch (IOException e) {
            throw new IOException("Не удалось прочитать или записать файл!", e);
        }
    }

    public String getPathToDownload() {
        return PATH_TO_DOWNLOAD;
    }
}
