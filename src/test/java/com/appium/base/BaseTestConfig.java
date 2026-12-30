package com.appium.base;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.Strictness;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import io.appium.java_client.android.options.UiAutomator2Options;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

record BaseTestConfig(String appiumJs, String serverIp, int serverPort,
                      String platformName, String automationName, String deviceName,
                      String udid, String platformVersion, String app, String appWaitActivity) {
    private static final String CONFIG_FILE = "appium-config.json";
    private static final Pattern ENVIRONMENT_VARIABLE = Pattern.compile("\\$\\{([A-Za-z_][A-Za-z0-9_]*)}");

    static BaseTestConfig load() {
        InputStream input = BaseTestConfig.class.getClassLoader().getResourceAsStream(CONFIG_FILE);
        if (input == null) {
            throw new IllegalStateException("Missing src/test/resources/" + CONFIG_FILE);
        }
        try (Reader reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
            return read(reader, System::getenv);
        } catch (IOException e) {
            throw new IllegalStateException("Could not read " + CONFIG_FILE, e);
        }
    }

    static BaseTestConfig read(Reader input, Function<String, String> environment) {
        try {
            JsonReader reader = new JsonReader(input);
            reader.setStrictness(Strictness.STRICT);
            JsonElement root = JsonParser.parseReader(reader);
            if (!root.isJsonObject() || reader.peek() != JsonToken.END_DOCUMENT) {
                throw new IllegalStateException(CONFIG_FILE + " must contain one JSON object");
            }
            JsonObject json = root.getAsJsonObject();
            return new BaseTestConfig(
                    expandEnvironment(requiredString(json, "appiumJs"), environment),
                    requiredString(json, "serverIp"), requiredPort(json),
                    requiredString(json, "platformName"), requiredString(json, "automationName"),
                    requiredString(json, "deviceName"), requiredString(json, "udid"),
                    requiredString(json, "platformVersion"), requiredString(json, "app"),
                    requiredString(json, "appWaitActivity"));
        } catch (JsonParseException | IOException e) {
            throw new IllegalStateException("Invalid JSON in " + CONFIG_FILE, e);
        }
    }

    UiAutomator2Options createOptions() {
        UiAutomator2Options options = new UiAutomator2Options();
        options.setPlatformName(platformName);
        options.setAutomationName(automationName);
        options.setDeviceName(deviceName);
        options.setUdid(udid);
        options.setPlatformVersion(platformVersion);
        options.setApp(new File(app).getAbsolutePath());
        options.setAppWaitActivity(appWaitActivity);
        return options;
    }

    private static String requiredString(JsonObject json, String name) {
        JsonElement value = json.get(name);
        if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isString()
                || value.getAsString().isBlank()) {
            throw new IllegalStateException("Set a non-empty string '" + name + "' in " + CONFIG_FILE);
        }
        return value.getAsString().trim();
    }

    private static int requiredPort(JsonObject json) {
        JsonElement value = json.get("serverPort");
        if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isNumber()) {
            throw new IllegalStateException("Set a numeric serverPort between 1 and 65535 in " + CONFIG_FILE);
        }
        try {
            int port = value.getAsBigDecimal().intValueExact();
            if (port >= 1 && port <= 65535) {
                return port;
            }
        } catch (ArithmeticException | NumberFormatException e) {
            throw new IllegalStateException("Set an integer serverPort between 1 and 65535 in " + CONFIG_FILE, e);
        }
        throw new IllegalStateException("Set an integer serverPort between 1 and 65535 in " + CONFIG_FILE);
    }

    private static String expandEnvironment(String value, Function<String, String> environment) {
        Matcher matcher = ENVIRONMENT_VARIABLE.matcher(value);
        StringBuffer result = new StringBuffer();
        while (matcher.find()) {
            String variable = matcher.group(1);
            String replacement = environment.apply(variable);
            if (replacement == null || replacement.isBlank()) {
                throw new IllegalStateException("Environment variable " + variable + " required by "
                        + CONFIG_FILE + " is not set");
            }
            matcher.appendReplacement(result, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(result);
        return result.toString();
    }
}
