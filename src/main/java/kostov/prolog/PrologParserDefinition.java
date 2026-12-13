package kostov.prolog;

import com.intellij.lang.ASTNode;
import com.intellij.lang.ParserDefinition;
import com.intellij.lang.PsiParser;
import com.intellij.lexer.Lexer;
import com.intellij.openapi.project.Project;
import com.intellij.psi.FileViewProvider;
import com.intellij.extapi.psi.ASTWrapperPsiElement;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import com.intellij.psi.tree.IFileElementType;
import com.intellij.psi.tree.TokenSet;
import org.jetbrains.annotations.NotNull;

public final class PrologParserDefinition implements ParserDefinition {
    public static final IFileElementType FILE = new IFileElementType(PrologLanguage.INSTANCE);

    @Override
    public @NotNull Lexer createLexer(Project project) {
        return new PrologLexer();
    }

    @Override
    public @NotNull PsiParser createParser(Project project) {
        return (root, builder) -> {
            var file = builder.mark();
            while (!builder.eof()) {
                if (PrologTokenTypes.STRING_TOKENS.contains(builder.getTokenType())) {
                    var literal = builder.mark();
                    builder.advanceLexer();
                    literal.done(PrologTokenTypes.STRING_LITERAL);
                } else {
                    builder.advanceLexer();
                }
            }
            file.done(root);
            return builder.getTreeBuilt();
        };
    }

    @Override
    public @NotNull IFileElementType getFileNodeType() {
        return FILE;
    }

    @Override
    public @NotNull TokenSet getCommentTokens() {
        return TokenSet.create(PrologTokenTypes.COMMENT);
    }

    @Override
    public @NotNull TokenSet getStringLiteralElements() {
        return TokenSet.create(PrologTokenTypes.STRING_LITERAL);
    }

    @Override
    public @NotNull PsiElement createElement(ASTNode node) {
        if (node.getElementType() == PrologTokenTypes.STRING_LITERAL) {
            return new PrologStringLiteral(node);
        }
        return new ASTWrapperPsiElement(node);
    }

    @Override
    public @NotNull PsiFile createFile(@NotNull FileViewProvider viewProvider) {
        return new PrologFile(viewProvider);
    }
}
