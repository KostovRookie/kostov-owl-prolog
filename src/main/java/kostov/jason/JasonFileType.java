package kostov.jason;

import com.intellij.openapi.fileTypes.LanguageFileType;
import org.jetbrains.annotations.NotNull;

import javax.swing.Icon;

public final class JasonFileType extends LanguageFileType {
    public static final JasonFileType INSTANCE = new JasonFileType();

    private JasonFileType() {
        super(JasonLanguage.INSTANCE);
    }

    @Override
    public @NotNull String getName() {
        return "Jason";
    }

    @Override
    public @NotNull String getDescription() {
        return "Jason AgentSpeak";
    }

    @Override
    public @NotNull String getDefaultExtension() {
        return "asl";
    }

    @Override
    public Icon getIcon() {
        return null;
    }
}
