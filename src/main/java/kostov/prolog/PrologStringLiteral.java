package kostov.prolog;

import com.intellij.extapi.psi.ASTWrapperPsiElement;
import com.intellij.lang.ASTNode;
import com.intellij.openapi.util.TextRange;
import com.intellij.psi.LiteralTextEscaper;
import com.intellij.psi.PsiLanguageInjectionHost;
import org.jetbrains.annotations.NotNull;

public final class PrologStringLiteral extends ASTWrapperPsiElement implements PsiLanguageInjectionHost {
    public PrologStringLiteral(@NotNull ASTNode node) {
        super(node);
    }

    public @NotNull String getStringValue() {
        TextRange content = getContentRange();
        String raw = getText().substring(content.getStartOffset(), content.getEndOffset());
        return decode(raw);
    }

    public @NotNull TextRange getContentRange() {
        String text = getText();
        int end = text.length();
        if (end > 0 && (text.charAt(end - 1) == '"' || text.charAt(end - 1) == '\'')) {
            end--;
        }
        int start = text.isEmpty() ? 0 : 1;
        if (start > end) {
            start = end;
        }
        return TextRange.create(start, end);
    }

    static @NotNull String decode(@NotNull String raw) {
        StringBuilder out = new StringBuilder(raw.length());
        for (int i = 0; i < raw.length(); i++) {
            char current = raw.charAt(i);
            if (current == '\\' && i + 1 < raw.length()) {
                char next = raw.charAt(++i);
                out.append(switch (next) {
                    case 'n' -> '\n';
                    case 't' -> '\t';
                    case 'r' -> '\r';
                    default -> next;
                });
            } else if ((current == '"' || current == '\'') && i + 1 < raw.length() && raw.charAt(i + 1) == current) {
                out.append(current);
                i++;
            } else {
                out.append(current);
            }
        }
        return out.toString();
    }

    @Override
    public boolean isValidHost() {
        String value = getStringValue().stripLeading();
        return value.startsWith("{") || value.startsWith("[");
    }

    @Override
    public PsiLanguageInjectionHost updateText(@NotNull String text) {
        return this;
    }

    @Override
    public @NotNull LiteralTextEscaper<? extends PsiLanguageInjectionHost> createLiteralTextEscaper() {
        return new PrologStringEscaper(this);
    }
}
