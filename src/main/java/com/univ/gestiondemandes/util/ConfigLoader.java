package com.univ.gestiondemandes.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class ConfigLoader {

    private static final Properties PROPS = new Properties();

    static {
        try (InputStream in = ConfigLoader.class.getResourceAsStream("/config.properties")) {
            if (in == null) {
                throw new IOException("config.properties introuvable sur le classpath");
            }
            PROPS.load(in);
        } catch (IOException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private ConfigLoader() { }

    public static String get(String key) {
        return PROPS.getProperty(key);
    }

    public static String get(String key, String fallback) {
        return PROPS.getProperty(key, fallback);
    }
}
