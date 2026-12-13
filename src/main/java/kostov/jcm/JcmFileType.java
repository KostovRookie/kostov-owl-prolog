package kostov.jcm;

import com.intellij.openapi.fileTypes.LanguageFileType;
import org.jetbrains.annotations.NotNull;

import javax.swing.Icon;

public final class JcmFileType extends LanguageFileType {
    public static final JcmFileType INSTANCE = new JcmFileType();

    private JcmFileType() {
        super(JcmLanguage.INSTANCE);
    }

    @Override
    public @NotNull String getName() {
        return "JCM";
    }

    @Override
    public @NotNull String getDescription() {
        return "JaCaMo project";
    }

    @Override
    public @NotNull String getDefaultExtension() {
        return "jcm";
    }

    @Override
    public Icon getIcon() {
        return null;
    }
}
