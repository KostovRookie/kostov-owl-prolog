package kostov.jason;

import com.intellij.codeInsight.completion.CompletionContributor;
import com.intellij.codeInsight.completion.CompletionParameters;
import com.intellij.codeInsight.completion.CompletionProvider;
import com.intellij.codeInsight.completion.CompletionResultSet;
import com.intellij.codeInsight.completion.CompletionType;
import com.intellij.codeInsight.completion.CompletionUtilCore;
import com.intellij.codeInsight.lookup.LookupElementBuilder;
import com.intellij.patterns.PlatformPatterns;
import com.intellij.util.ProcessingContext;
import kostov.i18n.L;
import org.jetbrains.annotations.NotNull;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class JasonCompletionContributor extends CompletionContributor {
    public JasonCompletionContributor() {
        Provider provider = new Provider();
        extend(CompletionType.BASIC, PlatformPatterns.psiElement().withLanguage(JasonLanguage.INSTANCE), provider);
        extend(CompletionType.SMART, PlatformPatterns.psiElement().withLanguage(JasonLanguage.INSTANCE), provider);
    }

    private static final class Provider extends CompletionProvider<CompletionParameters> {
        @Override
        protected void addCompletions(@NotNull CompletionParameters parameters,
                                      @NotNull ProcessingContext context,
                                      @NotNull CompletionResultSet result) {
            try {
                String text = parameters.getEditor().getDocument().getText();
                int offset = parameters.getOffset();
                String dummy = CompletionUtilCore.DUMMY_IDENTIFIER_TRIMMED;
                int dummyAt = text.lastIndexOf(dummy, offset);
                int end = dummyAt >= 0 ? dummyAt : offset;
                int start = end;
                while (start > 0) {
                    char current = text.charAt(start - 1);
                    if (Character.isLetterOrDigit(current) || current == '_' || current == '.') {
                        start--;
                    } else {
                        break;
                    }
                }
                if (start >= end) {
                    return;
                }
                String prefix = text.substring(start, end);
                if (prefix.startsWith(".")) {
                    CompletionResultSet matched = result.withPrefixMatcher(prefix);
                    for (AgentSpeakDocs.Tip tip : AgentSpeakDocs.actions()) {
                        matched.addElement(LookupElementBuilder.create(tip.lookup())
                                .withTypeText(shortText(tip.summary()), true));
                    }
                    return;
                }
                CompletionResultSet matched = result.withPrefixMatcher(prefix);
                for (String keyword : KEYWORDS) {
                    matched.addElement(LookupElementBuilder.create(keyword).withTypeText("Jason"));
                }
                Set<String> seen = new LinkedHashSet<>();
                Matcher names = ATOMS.matcher(text);
                while (names.find() && seen.size() < 80) {
                    seen.add(names.group(1));
                }
                for (String name : seen) {
                    matched.addElement(LookupElementBuilder.create(name).withTypeText(L.t("from this file", "от този файл")));
                }
            } catch (RuntimeException ignored) {
                // Completion must not break the editor popup.
            }
        }
    }

    private static final String[] KEYWORDS = {
            "true", "false", "not", "source", "include", "tell", "untell", "achieve", "unachieve", "askOne", "askAll"
    };
    private static final Pattern ATOMS = Pattern.compile("(?m)^\\s*[+\\-]*[!?]?([a-z][\\w]*)");

    private static String shortText(String body) {
        int dot = body.indexOf('.');
        String sentence = dot > 20 ? body.substring(0, dot + 1) : body;
        return sentence.length() > 100 ? sentence.substring(0, 100) + "…" : sentence;
    }
}
