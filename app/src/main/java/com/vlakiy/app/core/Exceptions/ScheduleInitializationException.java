package com.vlakiy.app.core.Exceptions;

public class ScheduleInitializationException extends Exception {
    public ScheduleInitializationException(String message) {
        super(message);
    }

    public ScheduleInitializationException(String message, Throwable e) {
        super(message, e);
    }
}
