package com.stellarith.i18n;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.BiConsumer;
import org.jetbrains.annotations.Nullable;

public class Translator {
    public static final Path DEFAULT_LOCALES_DIR = Path.of("./locales");
    public static final String AMERICAN_ENGLISH = "en_us";

    private final Path localesDir;
    private String locale;
    private boolean loaded;
    @Nullable
    private JsonObject translations;

    public Translator(Path localesDir, String defaultLocale) {
        this.localesDir = localesDir.toAbsolutePath();
        this.locale = defaultLocale;
        this.loaded = false;
        this.translations = null;
    }

    public Translator(Path localesDir) {
        this(localesDir, AMERICAN_ENGLISH);
    }

    public Translator(String defaultLocale) {
        this(DEFAULT_LOCALES_DIR, defaultLocale);
    }

    public Translator() {
        this(DEFAULT_LOCALES_DIR, AMERICAN_ENGLISH);
    }

    public String getLocale() {
        return this.locale;
    }

    public void setLocale(String locale) {
        this.locale = locale;
        this.loaded = false;
    }

    public void forEachLocale(BiConsumer<String, JsonObject> action) {
        Path localesDir = this.localesDir;

        try (DirectoryStream<Path> files = Files.newDirectoryStream(
            localesDir,
            "*.json"
        )
        ) {
            for (Path file : files) {
                String locale = file
                    .getFileName()
                    .toString()
                    .replace(".json", "");

                try (Reader reader = Files.newBufferedReader(file)) {
                    action.accept(
                        locale,
                        JsonParser.parseReader(reader).getAsJsonObject()
                    );
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
    
    private void loadTranslations() {
        Path locale = this.localesDir.resolve(this.locale + ".json");
        this.loaded = true;
        try {
            this.translations = JsonParser
                .parseReader(Files.newBufferedReader(locale))
                .getAsJsonObject();
        } catch (IOException e) {
            System.err.println(e.toString());
        }
    }

    public String translate(String key) {
        if (!this.loaded) {
            this.loadTranslations();
        }
        if (this.translations == null) {
            return key;
        }
        JsonElement res = this.translations.get(key);
        if (res == null) {
            return key;
        }
        return res.getAsString();
    }
}
