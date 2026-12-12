package com.toolshop.core;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.Properties;

public final class Config {
    private static final String ENV = System.getProperty("env", "public");
    private static final Properties PROPS = load(ENV);

    private Config() {}

    private static Properties load(String env){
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
        String value = System.getProperty(key);
        if(value == null) value = System.getenv(envVarName(key));
        if(value == null) value = PROPS.getProperty(key);
        if(value == null){
            throw new IllegalStateException("Missing config: " + key);
        }
        return value;
    }

    static String envVarName(String key){
        return key.replaceAll("([a-z0-9])([A-Z])", "$1_$2").toUpperCase(Locale.ROOT);
    }

    public static String baseUrl()   { return get("baseUrl"); }
    public static String apiUrl()    { return get("apiUrl"); }
    public static boolean headless() { return Boolean.parseBoolean(get("headless")); }
    public static double timeoutMs() { return Double.parseDouble(get("timeoutMs")); }
}
