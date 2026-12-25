package com.toolshop.core;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class Config {
    private static final Properties PROPS = load();

    private Config() {}

    private static Properties load(){
        String env = System.getProperty("env","public");
        String file = "env/" + env + ".properties";
        Properties props = new Properties();
        try(InputStream in = Config.class.getClassLoader().getResourceAsStream(file)) {
            if(in == null){
                throw new IllegalStateException("Cannot find the config file: " + file);
            }
            props.load(in);
        } catch (IOException e){
            throw new IllegalStateException("Cannot read: " + file, e);
        }
        return props;
    }

    public static String get(String key){
        String value = System.getProperty(key, PROPS.getProperty(key));
        if(value == null){
            throw new IllegalStateException("Missing config: " + key);
        }
        return value;
    }

    public static String baseUrl()   { return get("baseUrl"); }
    public static String apiUrl()    { return get("apiUrl"); }
    public static boolean headless() { return Boolean.parseBoolean(get("headless")); }
    public static double timeoutMs() { return Double.parseDouble(get("timeoutMs")); }
}
