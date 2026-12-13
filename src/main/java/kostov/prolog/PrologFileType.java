package kostov.prolog;

import com.intellij.openapi.fileTypes.LanguageFileType;
import org.jetbrains.annotations.NotNull;

import javax.swing.Icon;

public final class PrologFileType extends LanguageFileType {
    public static final PrologFileType INSTANCE = new PrologFileType();

    private PrologFileType() {
        super(PrologLanguage.INSTANCE);
    }

    @Override
    public @NotNull String getName() {
        return "Prolog";
    }

    @Override
    public @NotNull String getDescription() {
        return "Prolog";
    }

    @Override
    public @NotNull String getDefaultExtension() {
        return "pl";
    }

    @Override
    public Icon getIcon() {
        return null;
    }
}
