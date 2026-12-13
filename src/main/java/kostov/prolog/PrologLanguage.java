package kostov.prolog;

import com.intellij.lang.Language;

public final class PrologLanguage extends Language {
    public static final PrologLanguage INSTANCE = new PrologLanguage();

    private PrologLanguage() {
        super("Prolog");
    }
}
