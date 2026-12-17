package com.toolshop.data;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public final class DatasetLoader {
    private static final Gson GSON = new Gson();

    private DatasetLoader() {}

    public static <T> T load(String fileName, TypeToken<T> type){
        String path = "data/" + fileName;
        try(InputStream in = DatasetLoader.class.getClassLoader().getResourceAsStream(path)){
            if(in == null){
                throw new IllegalStateException("Cannot find dataset: " + path);
            }
            return GSON.fromJson(new String(in.readAllBytes(), StandardCharsets.UTF_8), type.getType());
        }
        catch (IOException e){
            throw new IllegalStateException("Cannot read " + path, e);
        }
    }
}
