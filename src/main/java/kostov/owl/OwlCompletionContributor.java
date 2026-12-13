package kostov.owl;

import com.intellij.codeInsight.completion.CompletionContributor;
import com.intellij.codeInsight.completion.CompletionParameters;
import com.intellij.codeInsight.completion.CompletionProvider;
import com.intellij.codeInsight.completion.CompletionResultSet;
import com.intellij.codeInsight.completion.CompletionType;
import com.intellij.codeInsight.completion.CompletionUtilCore;
import com.intellij.codeInsight.completion.InsertionContext;
import com.intellij.codeInsight.lookup.LookupElement;
import com.intellij.codeInsight.lookup.LookupElementBuilder;
import com.intellij.patterns.PlatformPatterns;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiLanguageInjectionHost;
import com.intellij.util.ProcessingContext;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class OwlCompletionContributor extends CompletionContributor {
    public OwlCompletionContributor() {
        extend(CompletionType.BASIC, PlatformPatterns.psiElement(), new Provider());
    }

    private static final class Provider extends CompletionProvider<CompletionParameters> {
        @Override
        protected void addCompletions(@NotNull CompletionParameters parameters,
                                      @NotNull ProcessingContext context,
                                      @NotNull CompletionResultSet result) {
            PsiLanguageInjectionHost host = host(parameters.getPosition());
            if (host == null) {
                return;
            }
            var document = parameters.getEditor().getDocument();
            String rawHost = host.getText();
            int openQuote = rawHost.startsWith("\"") || rawHost.startsWith("'") ? 1 : 0;
            int closeQuote = rawHost.length();
            if (closeQuote > openQuote) {
                char last = rawHost.charAt(closeQuote - 1);
                if (last == '"' || last == '\'') {
                    closeQuote--;
                }
            }
            int valueStart = host.getTextRange().getStartOffset() + openQuote;
            int valueEnd = host.getTextRange().getStartOffset() + closeQuote;
            String dummy = CompletionUtilCore.DUMMY_IDENTIFIER_TRIMMED;
            int dummyAt = document.getText().lastIndexOf(dummy, parameters.getOffset());
            if (dummyAt < valueStart || dummyAt > valueEnd) {
                dummyAt = parameters.getOffset();
            }
            int wordStart = dummyAt;
            CharSequence chars = document.getCharsSequence();
            while (wordStart > valueStart && isNameChar(chars.charAt(wordStart - 1))) {
                wordStart--;
            }
            String prefix = document.getText().substring(wordStart, dummyAt);
            if (prefix.isEmpty()) {
                return;
            }
            final int replaceStart = wordStart;
            final int replaceEnd = dummyAt < document.getTextLength() && document.getText().startsWith(dummy, dummyAt)
                    ? dummyAt + dummy.length()
                    : parameters.getOffset();
            for (OwlIndex.Entity entity : OwlCatalog.entities(parameters.getPosition().getProject())) {
                if (!matches(entity.name, prefix)) {
                    continue;
                }
                String kind = OwlCatalog.kind(entity, parameters.getPosition().getProject());
                result.addElement(LookupElementBuilder.create(entity.name)
                        .withTypeText(kind)
                        .withTailText(entity.label.isBlank() ? "" : "  " + entity.label, true)
                        .withInsertHandler((InsertionContext ctx, LookupElement item) -> {
                            int start = replaceStart;
                            int end = Math.min(replaceEnd, ctx.getDocument().getTextLength());
                            if (start < end) {
                                ctx.getDocument().replaceString(start, end, entity.name);
                                ctx.getEditor().getCaretModel().moveToOffset(start + entity.name.length());
                            }
                        }));
            }
        }
    }

    private static boolean matches(String name, String prefix) {
        return name.regionMatches(true, 0, prefix, 0, prefix.length());
    }

    private static boolean isNameChar(char c) {
        return Character.isLetterOrDigit(c) || c == '_' || c == '-';
    }

    private static @Nullable PsiLanguageInjectionHost host(PsiElement element) {
        PsiElement current = element;
        for (int i = 0; i < 8 && current != null; i++) {
            if (current instanceof PsiLanguageInjectionHost host) {
                return host;
            }
            current = current.getParent();
        }
        return null;
    }
}
