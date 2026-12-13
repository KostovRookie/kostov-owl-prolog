package kostov.mas2j;

import com.intellij.lexer.LexerBase;
import com.intellij.psi.tree.IElementType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class Mas2jLexer extends LexerBase {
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
        if (current == '/' && tokenStart + 1 < endOffset && text.charAt(tokenStart + 1) == '/') {
            tokenEnd = tokenStart + 2;
            while (tokenEnd < endOffset && text.charAt(tokenEnd) != '\n') {
                tokenEnd++;
            }
            type = Mas2jTokenTypes.COMMENT;
        } else if (current == '/' && tokenStart + 1 < endOffset && text.charAt(tokenStart + 1) == '*') {
            tokenEnd = tokenStart + 2;
            while (tokenEnd + 1 < endOffset && !(text.charAt(tokenEnd) == '*' && text.charAt(tokenEnd + 1) == '/')) {
                tokenEnd++;
            }
            tokenEnd = tokenEnd + 1 < endOffset ? tokenEnd + 2 : endOffset;
            type = Mas2jTokenTypes.COMMENT;
        } else if (current == '"') {
            tokenEnd = tokenStart + 1;
            while (tokenEnd < endOffset && text.charAt(tokenEnd) != '"') {
                if (text.charAt(tokenEnd) == '\\' && tokenEnd + 1 < endOffset) {
                    tokenEnd += 2;
                } else {
                    tokenEnd++;
                }
            }
            if (tokenEnd < endOffset) {
                tokenEnd++;
            }
            type = Mas2jTokenTypes.STRING;
        } else if (current == '#') {
            tokenEnd = tokenStart + 1;
            type = Mas2jTokenTypes.KEYWORD;
        } else if (Character.isDigit(current)) {
            tokenEnd = tokenStart + 1;
            while (tokenEnd < endOffset && Character.isDigit(text.charAt(tokenEnd))) {
                tokenEnd++;
            }
            type = Mas2jTokenTypes.NUMBER;
        } else if (Character.isLetter(current) || current == '_') {
            tokenEnd = tokenStart + 1;
            while (tokenEnd < endOffset && (Character.isLetterOrDigit(text.charAt(tokenEnd)) || text.charAt(tokenEnd) == '_')) {
                tokenEnd++;
            }
            String word = text.subSequence(tokenStart, tokenEnd).toString();
            type = Mas2jTokenTypes.KEYWORDS.contains(word) ? Mas2jTokenTypes.KEYWORD : Mas2jTokenTypes.OTHER;
        } else {
            tokenEnd = tokenStart + 1;
            type = Mas2jTokenTypes.OTHER;
        }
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
