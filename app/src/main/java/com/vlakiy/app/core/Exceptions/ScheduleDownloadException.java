package com.vlakiy.app.core.Exceptions;

public class ScheduleDownloadException extends Exception {
    public ScheduleDownloadException(String message) {
        super(message);
    }

    public ScheduleDownloadException(String message, Throwable throwable) {
        super(message, throwable);
    }
}
