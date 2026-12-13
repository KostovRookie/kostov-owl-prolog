package kostov.jason;

import com.intellij.codeInsight.AutoPopupController;
import com.intellij.codeInsight.editorActions.TypedHandlerDelegate;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.project.Project;
import com.intellij.psi.PsiFile;
import kostov.mas2j.Mas2jLanguage;
import org.jetbrains.annotations.NotNull;

public final class JasonTypedHandler extends TypedHandlerDelegate {
    @Override
    public @NotNull Result checkAutoPopup(char charTyped, @NotNull Project project, @NotNull Editor editor, @NotNull PsiFile file) {
        boolean agents = file.getLanguage().isKindOf(JasonLanguage.INSTANCE)
                || file.getLanguage().isKindOf(Mas2jLanguage.INSTANCE);
        if (agents && (charTyped == '.' || Character.isLetter(charTyped))) {
            AutoPopupController.getInstance(project).autoPopupMemberLookup(editor, null);
        }
        return Result.CONTINUE;
    }
}
