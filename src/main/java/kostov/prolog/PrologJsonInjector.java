package kostov.prolog;

import com.intellij.json.JsonLanguage;
import com.intellij.lang.injection.MultiHostInjector;
import com.intellij.lang.injection.MultiHostRegistrar;
import com.intellij.psi.PsiElement;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public final class PrologJsonInjector implements MultiHostInjector {
    @Override
    public void getLanguagesToInject(@NotNull MultiHostRegistrar registrar, @NotNull PsiElement context) {
        if (!(context instanceof PrologStringLiteral literal) || !literal.isValidHost()) {
            return;
        }
        registrar.startInjecting(JsonLanguage.INSTANCE)
                .addPlace(null, null, literal, literal.getContentRange())
                .doneInjecting();
    }

    @Override
    public @NotNull List<? extends Class<? extends PsiElement>> elementsToInjectIn() {
        return List.of(PrologStringLiteral.class);
    }
}
