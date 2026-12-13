package kostov.owl;

import com.intellij.codeInsight.completion.CompletionConfidence;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import com.intellij.psi.PsiLanguageInjectionHost;
import com.intellij.util.ThreeState;
import org.jetbrains.annotations.NotNull;

public final class OwlStringCompletionConfidence extends CompletionConfidence {
    @Override
    public @NotNull ThreeState shouldSkipAutopopup(@NotNull PsiElement contextElement, @NotNull PsiFile psiFile, int offset) {
        PsiElement current = contextElement;
        for (int i = 0; i < 8 && current != null; i++) {
            if (current instanceof PsiLanguageInjectionHost) {
                return ThreeState.NO;
            }
            current = current.getParent();
        }
        return ThreeState.UNSURE;
    }
}
