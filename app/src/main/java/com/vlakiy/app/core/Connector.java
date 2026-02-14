package com.vlakiy.app.core;

import com.vlakiy.app.core.Exceptions.ScheduleConnectException;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.net.ConnectException;
import java.net.URL;

import javax.net.ssl.HttpsURLConnection;

public class Connector {
    private static final Logger log = LogManager.getLogger(Connector.class);
    private final URL url;

    private int contentLength;
    private boolean isHttp200 = false;

    private HttpsURLConnection connection;

    public Connector (URL url) {
        this.url = url;
    }

    public void connect() throws IOException {
        try {
            if (this.connection != null)
                throw new IllegalStateException("Соединение уже установлено ранее!");

            this.connection = (HttpsURLConnection) url.openConnection();
            int responseCode = connection.getResponseCode();
            this.isHttp200 = responseCode == HttpsURLConnection.HTTP_OK;

            if (isHttp200) {
                this.contentLength = connection.getContentLength();
                log.info("Размер файла с URL: {}", contentLength);
            } else {
                log.warn("Response code not OK. Code: {}", responseCode);
            }

        } catch (IOException e) {
            throw new IOException("Ошибка при подключении к " + url, e);
        }
    }

    public void disconnect() {
        if (this.connection != null) {
            this.connection.disconnect();
            this.connection = null;
        }
    }

    public boolean isResponseOk() {
        return isHttp200;
    }

    public boolean hasContent() {
        return this.contentLength > 0;
    }

    public int getContentLength() {
        return contentLength;
    }

    /**
     * Возвращает дату последней модификации файла по URL,
     * используя отдельное HEAD-соединение. Не зависит от connect().
     */
    public long getLastModified() throws ScheduleConnectException {
        HttpsURLConnection urlConnection = null;

        try {
            urlConnection = (HttpsURLConnection) this.url.openConnection();
            urlConnection.setRequestMethod("HEAD");
            urlConnection.connect();
            return urlConnection.getLastModified();
        } catch (IOException e) {
            throw new ScheduleConnectException("Не удалось открыть соединение! " + e, e);
        } finally {
            if (urlConnection != null) {
                urlConnection.disconnect();
            }
        }
    }

    public InputStream getInputStream() throws IOException {
        if (this.connection == null)
            throw new IllegalStateException("Connection has not been established!");

        return this.connection.getInputStream();
    }

}
