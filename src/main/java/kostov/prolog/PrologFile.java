package kostov.prolog;

import com.intellij.extapi.psi.PsiFileBase;
import com.intellij.openapi.fileTypes.FileType;
import com.intellij.psi.FileViewProvider;
import org.jetbrains.annotations.NotNull;

public final class PrologFile extends PsiFileBase {
    public PrologFile(@NotNull FileViewProvider viewProvider) {
        super(viewProvider, PrologLanguage.INSTANCE);
    }

    @Override
    public @NotNull FileType getFileType() {
        return PrologFileType.INSTANCE;
    }
}
