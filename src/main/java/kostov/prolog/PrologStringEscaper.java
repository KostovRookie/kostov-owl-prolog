package kostov.prolog;

import com.intellij.openapi.util.TextRange;
import com.intellij.psi.LiteralTextEscaper;
import org.jetbrains.annotations.NotNull;

final class PrologStringEscaper extends LiteralTextEscaper<PrologStringLiteral> {
    private int[] decodedToHost = new int[0];

    PrologStringEscaper(@NotNull PrologStringLiteral host) {
        super(host);
    }

    @Override
    public boolean decode(@NotNull TextRange rangeInsideHost, @NotNull StringBuilder outChars) {
        String raw = myHost.getText().substring(rangeInsideHost.getStartOffset(), rangeInsideHost.getEndOffset());
        decodedToHost = new int[raw.length() + 1];
        int decoded = 0;
        for (int i = 0; i < raw.length(); i++) {
            decodedToHost[decoded] = rangeInsideHost.getStartOffset() + i;
            char current = raw.charAt(i);
            if (current == '\\' && i + 1 < raw.length()) {
                char next = raw.charAt(++i);
                outChars.append(switch (next) {
                    case 'n' -> '\n';
                    case 't' -> '\t';
                    case 'r' -> '\r';
                    default -> next;
                });
            } else if ((current == '"' || current == '\'') && i + 1 < raw.length() && raw.charAt(i + 1) == current) {
                outChars.append(current);
                i++;
            } else {
                outChars.append(current);
            }
            decoded++;
        }
        decodedToHost[decoded] = rangeInsideHost.getEndOffset();
        return true;
    }

    @Override
    public int getOffsetInHost(int offsetInDecoded, @NotNull TextRange rangeInsideHost) {
        if (offsetInDecoded < 0 || offsetInDecoded >= decodedToHost.length) {
            return -1;
        }
        return decodedToHost[offsetInDecoded];
    }

    @Override
    public boolean isOneLine() {
        return !myHost.getText().contains("\n");
    }
}
