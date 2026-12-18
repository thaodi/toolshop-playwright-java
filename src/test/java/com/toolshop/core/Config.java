package com.toolshop.core;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.Optional;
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
        return find(key).orElseThrow(() -> new IllegalStateException("Missing config: " + key));
    }

    /** Optional value: empty when the key is not set anywhere or is blank. */
    public static Optional<String> find(String key){
        String value = System.getProperty(key);
        if(value == null) value = System.getenv(envVarName(key));
        if(value == null) value = PROPS.getProperty(key);
        return Optional.ofNullable(value).filter(v -> !v.isBlank());
    }

    static String envVarName(String key){
        return key.replaceAll("([a-z0-9])([A-Z])", "$1_$2").toUpperCase(Locale.ROOT);
    }

    public static String baseUrl()   { return get("baseUrl"); }
    public static String apiUrl()    { return get("apiUrl"); }
    public static boolean headless() { return Boolean.parseBoolean(get("headless")); }
    public static double timeoutMs() { return Double.parseDouble(get("timeoutMs")); }
    /** Proxy server such as http://host:port; not set = direct connection. */
    public static Optional<String> proxy()       { return find("proxy"); }
    /** Comma-separated hosts that skip the proxy, e.g. localhost,127.0.0.1 */
    public static Optional<String> proxyBypass() { return find("proxyBypass"); }
}
