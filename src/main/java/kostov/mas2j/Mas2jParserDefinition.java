package kostov.mas2j;

import com.intellij.extapi.psi.ASTWrapperPsiElement;
import com.intellij.extapi.psi.PsiFileBase;
import com.intellij.lang.ASTNode;
import com.intellij.lang.ParserDefinition;
import com.intellij.lang.PsiParser;
import com.intellij.lexer.Lexer;
import com.intellij.openapi.fileTypes.FileType;
import com.intellij.openapi.project.Project;
import com.intellij.psi.FileViewProvider;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import com.intellij.psi.tree.IFileElementType;
import com.intellij.psi.tree.TokenSet;
import org.jetbrains.annotations.NotNull;

public final class Mas2jParserDefinition implements ParserDefinition {
    public static final IFileElementType FILE = new IFileElementType(Mas2jLanguage.INSTANCE);

    @Override
    public @NotNull Lexer createLexer(Project project) {
        return new Mas2jLexer();
    }

    @Override
    public @NotNull PsiParser createParser(Project project) {
        return (root, builder) -> {
            var file = builder.mark();
            while (!builder.eof()) {
                builder.advanceLexer();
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
        return TokenSet.create(Mas2jTokenTypes.COMMENT);
    }

    @Override
    public @NotNull TokenSet getStringLiteralElements() {
        return TokenSet.create(Mas2jTokenTypes.STRING);
    }

    @Override
    public @NotNull PsiElement createElement(ASTNode node) {
        return new ASTWrapperPsiElement(node);
    }

    @Override
    public @NotNull PsiFile createFile(@NotNull FileViewProvider viewProvider) {
        return new Mas2jFile(viewProvider);
    }

    public static final class Mas2jFile extends PsiFileBase {
        public Mas2jFile(@NotNull FileViewProvider viewProvider) {
            super(viewProvider, Mas2jLanguage.INSTANCE);
        }

        @Override
        public @NotNull FileType getFileType() {
            return Mas2jFileType.INSTANCE;
        }
    }
}
