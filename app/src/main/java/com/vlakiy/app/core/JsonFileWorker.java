package com.vlakiy.app.core;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONArray;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;

public class JsonFileWorker {
    private static final Logger log = LogManager.getLogger(JsonFileWorker.class);

    public static void save(String filePath, Object src) throws IOException {
        Gson gson = new GsonBuilder().excludeFieldsWithoutExposeAnnotation().create();

        File jsonFile = new File(filePath);

        try(FileWriter writer = new FileWriter(jsonFile)) {
            gson.toJson(src, writer);
            System.out.println("Успешное сохранение файла " + filePath);
        } catch (IOException e) {
            throw new IOException("Не удалось записать данные в файл: " + filePath, e);
        }
    }

    public static <T> T readClass(String filePath, Class<T> toClass) throws IOException {
        File jsonFile = new File(filePath);

        if (!jsonFile.exists() || !jsonFile.isFile())
            throw new FileNotFoundException("Файл не найден по пути " + jsonFile.getPath());

        Gson gson = new GsonBuilder().excludeFieldsWithoutExposeAnnotation().create();

        try(BufferedReader reader = new BufferedReader(new FileReader(jsonFile))) {

            StringBuilder stringBuilder = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                stringBuilder.append(line);
            }

            return gson.fromJson(stringBuilder.toString(), toClass);

        } catch (IOException e) {
            throw new IOException("Не удалось прочесть файл по пути" + jsonFile.getPath(), e);
        }
    }

    public static <T> T[] readClasses(String filePath, Class<T> toClass) throws IOException {
        File jsonFile = new File(filePath);

        if (!jsonFile.exists() || !jsonFile.isFile())
            throw new FileNotFoundException("Файл не найден по пути: " + filePath);

        Gson gson = new GsonBuilder().excludeFieldsWithoutExposeAnnotation().create();

        try (BufferedReader reader = new BufferedReader(new FileReader(jsonFile))) {
            Type type = TypeToken.getArray(toClass).getType();

            T[] result = gson.fromJson(reader, type);
            if (result == null) {
                log.error("Файл JSON пустой или не удалось распарсить: {}", filePath);
                throw new IOException("Файл JSON пустой или не удалось распарсить: " + filePath);
            }

            return result;

        } catch (JsonSyntaxException e) {
            log.error("Неверный формат JSON в файле: {}", filePath, e);
            throw new IOException("Неверный формат JSON в файле: " + filePath, e);
        } catch (IOException e) {
            log.error("Не удалось прочесть файл с данными по пути: {}", filePath, e);
            throw new IOException("Не удалось прочесть файл с данными по пути: " + filePath, e);
        }
    }
}
