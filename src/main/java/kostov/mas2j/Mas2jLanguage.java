package kostov.mas2j;

import com.intellij.lang.Language;

public final class Mas2jLanguage extends Language {
    public static final Mas2jLanguage INSTANCE = new Mas2jLanguage();

    private Mas2jLanguage() {
        super("MAS2J");
    }
}
