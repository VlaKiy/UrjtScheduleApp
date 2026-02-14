package com.vlakiy.app.core.interfaces;

import com.vlakiy.app.core.Connector;
import com.vlakiy.app.core.Exceptions.ScheduleDownloadException;

public interface ScheduleDownloader {
    void download(Connector connector, String fileName) throws ScheduleDownloadException;
    String getPathToDownload();
}
