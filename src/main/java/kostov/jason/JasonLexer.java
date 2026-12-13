package kostov.jason;

import com.intellij.lexer.LexerBase;
import com.intellij.psi.tree.IElementType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Set;

public final class JasonLexer extends LexerBase {
    public static final IElementType COMMENT = new IElementType("JASON_COMMENT", JasonLanguage.INSTANCE);
    public static final IElementType STRING = new IElementType("JASON_STRING", JasonLanguage.INSTANCE);
    public static final IElementType KEYWORD = new IElementType("JASON_KEYWORD", JasonLanguage.INSTANCE);
    public static final IElementType VARIABLE = new IElementType("JASON_VARIABLE", JasonLanguage.INSTANCE);
    public static final IElementType ACTION = new IElementType("JASON_ACTION", JasonLanguage.INSTANCE);
    public static final IElementType NUMBER = new IElementType("JASON_NUMBER", JasonLanguage.INSTANCE);
    public static final IElementType OTHER = new IElementType("JASON_OTHER", JasonLanguage.INSTANCE);

    private static final Set<String> KEYWORDS = Set.of(
            "true", "false", "not", "include", "begin", "end", "namespace", "div", "mod", "global", "local");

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
            lineComment(2);
        } else if (current == '%') {
            lineComment(1);
        } else if (current == '/' && tokenStart + 1 < endOffset && text.charAt(tokenStart + 1) == '*') {
            tokenEnd = tokenStart + 2;
            while (tokenEnd + 1 < endOffset && !(text.charAt(tokenEnd) == '*' && text.charAt(tokenEnd + 1) == '/')) {
                tokenEnd++;
            }
            tokenEnd = tokenEnd + 1 < endOffset ? tokenEnd + 2 : endOffset;
            type = COMMENT;
        } else if (current == '"') {
            tokenEnd = tokenStart + 1;
            while (tokenEnd < endOffset && text.charAt(tokenEnd) != '"' && text.charAt(tokenEnd) != '\n') {
                tokenEnd += text.charAt(tokenEnd) == '\\' && tokenEnd + 1 < endOffset ? 2 : 1;
            }
            if (tokenEnd < endOffset && text.charAt(tokenEnd) == '"') {
                tokenEnd++;
            }
            type = STRING;
        } else if (current == '.' && tokenStart + 1 < endOffset && Character.isLetter(text.charAt(tokenStart + 1))) {
            tokenEnd = tokenStart + 2;
            while (tokenEnd < endOffset && (Character.isLetterOrDigit(text.charAt(tokenEnd)) || text.charAt(tokenEnd) == '_')) {
                tokenEnd++;
            }
            type = ACTION;
        } else if (Character.isDigit(current)) {
            tokenEnd = tokenStart + 1;
            while (tokenEnd < endOffset && Character.isDigit(text.charAt(tokenEnd))) {
                tokenEnd++;
            }
            if (tokenEnd + 1 < endOffset && text.charAt(tokenEnd) == '.' && Character.isDigit(text.charAt(tokenEnd + 1))) {
                tokenEnd++;
                while (tokenEnd < endOffset && Character.isDigit(text.charAt(tokenEnd))) {
                    tokenEnd++;
                }
            }
            type = NUMBER;
        } else if (Character.isLetter(current) || current == '_') {
            tokenEnd = tokenStart + 1;
            while (tokenEnd < endOffset && (Character.isLetterOrDigit(text.charAt(tokenEnd)) || text.charAt(tokenEnd) == '_')) {
                tokenEnd++;
            }
            String word = text.subSequence(tokenStart, tokenEnd).toString();
            if (KEYWORDS.contains(word)) {
                type = KEYWORD;
            } else if (Character.isUpperCase(current) || current == '_') {
                type = VARIABLE;
            } else {
                type = OTHER;
            }
        } else {
            tokenEnd = tokenStart + 1;
            type = OTHER;
        }
    }

    private void lineComment(int from) {
        tokenEnd = tokenStart + from;
        while (tokenEnd < endOffset && text.charAt(tokenEnd) != '\n') {
            tokenEnd++;
        }
        type = COMMENT;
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
