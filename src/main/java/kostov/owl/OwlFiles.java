package kostov.owl;

import com.intellij.openapi.vfs.VirtualFile;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Set;

public final class OwlFiles {
    public static final Set<String> EXTENSIONS = Set.of("owl", "ttl", "turtle", "rdf", "owx", "n3", "nt");

    private OwlFiles() {
    }

    public static boolean isOntology(@Nullable VirtualFile file) {
        return file != null && isOntology(file.getExtension());
    }

    public static boolean isOntology(@Nullable String extension) {
        return extension != null && EXTENSIONS.contains(extension.toLowerCase(Locale.ROOT));
    }

    public static boolean looksLikeXml(@NotNull VirtualFile file) {
        String extension = file.getExtension() == null ? "" : file.getExtension().toLowerCase(Locale.ROOT);
        if (extension.equals("ttl") || extension.equals("turtle") || extension.equals("n3") || extension.equals("nt")) {
            return false;
        }
        try (InputStream input = file.getInputStream()) {
            byte[] bytes = input.readNBytes(512);
            String head = new String(bytes, StandardCharsets.UTF_8).stripLeading().toLowerCase(Locale.ROOT);
            return head.startsWith("<?xml") || head.startsWith("<rdf") || head.startsWith("<owl") || head.startsWith("<ontology");
        } catch (Exception exception) {
            return extension.equals("owl") || extension.equals("rdf") || extension.equals("owx");
        }
    }
}
