package com.stellarith.i18n;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import org.jetbrains.annotations.Nullable;

public class Translator {
    public static final Path DEFAULT_LOCALES_DIR = Path.of("./locales");

    private final Path localesDir;
    private Locale locale;
    private boolean loaded;
    @Nullable
    private JsonObject translations;

    public Translator(Path localesDir, Locale defaultLocale) {
        this.localesDir = localesDir.toAbsolutePath();
        this.locale = defaultLocale;
        this.loaded = false;
        this.translations = null;
    }

    public Translator(Path localesDir) {
        this(localesDir, Locale.US);
    }

    public Translator(Locale defaultLocale) {
        this(DEFAULT_LOCALES_DIR, defaultLocale);
    }

    public Translator() {
        this(DEFAULT_LOCALES_DIR, Locale.US);
    }

    public Locale getLocale() {
        return this.locale;
    }

    public void setLocale(Locale locale) {
        this.locale = locale;
        this.loaded = false;
    }

    private void loadTranslations() {
        Path locale = this.localesDir.resolve(this.locale.toLanguageTag() +
                                              ".json");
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
