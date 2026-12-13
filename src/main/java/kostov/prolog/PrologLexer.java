package kostov.prolog;

import com.intellij.lexer.LexerBase;
import com.intellij.psi.tree.IElementType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class PrologLexer extends LexerBase {
    private CharSequence text = "";
    private int endOffset;
    private int tokenStart;
    private int tokenEnd;
    private IElementType type;

    @Override
    public void start(@NotNull CharSequence buffer, int startOffset, int endOffset, int initialState) {
        text = buffer;
        this.endOffset = endOffset;
        tokenStart = startOffset;
        tokenEnd = startOffset;
        advance();
    }

    @Override
    public int getState() {
        return 0;
    }

    @Override
    public @Nullable IElementType getTokenType() {
        return type;
    }

    @Override
    public int getTokenStart() {
        return tokenStart;
    }

    @Override
    public int getTokenEnd() {
        return tokenEnd;
    }

    @Override
    public void advance() {
        tokenStart = tokenEnd;
        if (tokenStart >= endOffset) {
            type = null;
            return;
        }
        char current = text.charAt(tokenStart);
        if (current == '%') {
            tokenEnd = tokenStart + 1;
            while (tokenEnd < endOffset && text.charAt(tokenEnd) != '\n') {
                tokenEnd++;
            }
            type = PrologTokenTypes.COMMENT;
        } else if (current == '/' && tokenStart + 1 < endOffset && text.charAt(tokenStart + 1) == '*') {
            tokenEnd = tokenStart + 2;
            while (tokenEnd + 1 < endOffset
                    && !(text.charAt(tokenEnd) == '*' && text.charAt(tokenEnd + 1) == '/')) {
                tokenEnd++;
            }
            tokenEnd = tokenEnd + 1 < endOffset ? tokenEnd + 2 : endOffset;
            type = PrologTokenTypes.COMMENT;
        } else if (current == '"') {
            tokenEnd = scanQuoted(tokenStart, '"');
            type = PrologTokenTypes.DOUBLE_STRING;
        } else if (current == '\'') {
            tokenEnd = scanQuoted(tokenStart, '\'');
            type = PrologTokenTypes.SINGLE_STRING;
        } else {
            tokenEnd = tokenStart + 1;
            type = PrologTokenTypes.OTHER;
        }
    }

    private int scanQuoted(int open, char quote) {
        int index = open + 1;
        while (index < endOffset) {
            char current = text.charAt(index);
            if (current == '\\') {
                index += Math.min(2, endOffset - index);
                continue;
            }
            if (current == quote) {
                if (index + 1 < endOffset && text.charAt(index + 1) == quote) {
                    index += 2;
                    continue;
                }
                return index + 1;
            }
            index++;
        }
        return endOffset;
    }

    @Override
    public @NotNull CharSequence getBufferSequence() {
        return text;
    }

    @Override
    public int getBufferEnd() {
        return endOffset;
    }
}
