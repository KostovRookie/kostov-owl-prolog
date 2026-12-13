package kostov.jason;

import com.intellij.lang.Language;

public final class JasonLanguage extends Language {
    public static final JasonLanguage INSTANCE = new JasonLanguage();

    private JasonLanguage() {
        super("Jason");
    }
}
