package kostov.mas2j;

import com.intellij.codeInsight.completion.CompletionContributor;
import com.intellij.codeInsight.completion.CompletionParameters;
import com.intellij.codeInsight.completion.CompletionProvider;
import com.intellij.codeInsight.completion.CompletionResultSet;
import com.intellij.codeInsight.completion.CompletionType;
import com.intellij.codeInsight.completion.CompletionUtilCore;
import com.intellij.codeInsight.lookup.LookupElementBuilder;
import com.intellij.patterns.PlatformPatterns;
import com.intellij.util.ProcessingContext;
import org.jetbrains.annotations.NotNull;

public final class Mas2jCompletionContributor extends CompletionContributor {
    public Mas2jCompletionContributor() {
        Provider provider = new Provider();
        extend(CompletionType.BASIC, PlatformPatterns.psiElement().withLanguage(Mas2jLanguage.INSTANCE), provider);
        extend(CompletionType.SMART, PlatformPatterns.psiElement().withLanguage(Mas2jLanguage.INSTANCE), provider);
    }

    private static final class Provider extends CompletionProvider<CompletionParameters> {
        @Override
        protected void addCompletions(@NotNull CompletionParameters parameters,
                                      @NotNull ProcessingContext context,
                                      @NotNull CompletionResultSet result) {
            String text = parameters.getEditor().getDocument().getText();
            int offset = parameters.getOffset();
            String dummy = CompletionUtilCore.DUMMY_IDENTIFIER_TRIMMED;
            int dummyAt = text.lastIndexOf(dummy, offset);
            int end = dummyAt >= 0 ? dummyAt : offset;
            int start = end;
            while (start > 0 && Character.isLetterOrDigit(text.charAt(start - 1))) {
                start--;
            }
            if (start >= end) {
                return;
            }
            String prefix = text.substring(start, end);
            CompletionResultSet matched = result.withPrefixMatcher(prefix);
            for (String keyword : Mas2jTokenTypes.KEYWORDS) {
                matched.addElement(LookupElementBuilder.create(keyword).withTypeText("JaCaMo"));
            }
        }
    }
}
