package com.vlakiy.app.core.Exceptions;

public class ScheduleConnectException extends Exception {
    public ScheduleConnectException(String message) {
        super(message);
    }

    public ScheduleConnectException(String message, Throwable e) {
        super(message, e);
    }
}
