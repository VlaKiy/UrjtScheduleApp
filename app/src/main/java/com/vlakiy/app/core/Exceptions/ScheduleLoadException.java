package com.vlakiy.app.core.Exceptions;

public class ScheduleLoadException extends Exception {
    public ScheduleLoadException(String message) {
        super(message);
    }

    public ScheduleLoadException(String message, Throwable throwable) {
    super(message, throwable);
  }
}
