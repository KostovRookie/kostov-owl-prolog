package kostov.mas2j;

import com.intellij.openapi.fileTypes.LanguageFileType;
import org.jetbrains.annotations.NotNull;

import javax.swing.Icon;

public final class Mas2jFileType extends LanguageFileType {
    public static final Mas2jFileType INSTANCE = new Mas2jFileType();

    private Mas2jFileType() {
        super(Mas2jLanguage.INSTANCE);
    }

    @Override
    public @NotNull String getName() {
        return "MAS2J";
    }

    @Override
    public @NotNull String getDescription() {
        return "JaCaMo / Jason multi-agent system";
    }

    @Override
    public @NotNull String getDefaultExtension() {
        return "mas2j";
    }

    @Override
    public Icon getIcon() {
        return null;
    }
}
