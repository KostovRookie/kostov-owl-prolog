package kostov.jcm;

import com.intellij.lang.Language;

public final class JcmLanguage extends Language {
    public static final JcmLanguage INSTANCE = new JcmLanguage();

    private JcmLanguage() {
        super("JCM");
    }
}
