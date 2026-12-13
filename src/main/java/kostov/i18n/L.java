package kostov.i18n;

import com.intellij.DynamicBundle;

public final class L {
    private L() {
    }

    public static String t(String english, String bulgarian) {
        return "bg".equalsIgnoreCase(DynamicBundle.getLocale().getLanguage()) ? bulgarian : english;
    }
}
