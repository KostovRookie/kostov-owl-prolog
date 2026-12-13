package kostov.mas2j;

import com.intellij.execution.CommonJavaRunConfigurationParameters;
import com.intellij.execution.ExecutionListener;
import com.intellij.execution.ExecutionManager;
import com.intellij.execution.process.ProcessEvent;
import com.intellij.execution.process.ProcessListener;
import com.intellij.execution.runners.ExecutionEnvironment;
import com.intellij.execution.process.ProcessHandler;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.startup.StartupActivity;
import com.intellij.openapi.vfs.LocalFileSystem;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.PsiFile;
import com.intellij.psi.PsiManager;
import com.intellij.codeInsight.daemon.DaemonCodeAnalyzer;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class JasonRunErrorWatcher implements StartupActivity.DumbAware {
    private static final Pattern ERROR = Pattern.compile(
            "error parsing \"(?:file:)?([^\"]+)\".* at line (\\d+), column (\\d+)");

    @Override
    public void runActivity(@NotNull Project project) {
        project.getMessageBus().connect().subscribe(ExecutionManager.EXECUTION_TOPIC, new ExecutionListener() {
            @Override
            public void processStarted(@NotNull String executorId,
                                       @NotNull ExecutionEnvironment environment,
                                       @NotNull ProcessHandler handler) {
                if (!environment.getRunProfile().getName().startsWith("JaCaMo ")) {
                    return;
                }
                JasonRunMarks.get(project).clear();
                String folder = workingDirectory(environment);
                handler.addProcessListener(new ProcessListener() {
                    private final StringBuilder pending = new StringBuilder();

                    @Override
                    public void onTextAvailable(@NotNull ProcessEvent event, @NotNull com.intellij.openapi.util.Key outputType) {
                        pending.append(event.getText());
                        int newline;
                        while ((newline = pending.indexOf("\n")) >= 0) {
                            String line = pending.substring(0, newline);
                            pending.delete(0, newline + 1);
                            note(project, folder, line);
                        }
                    }
                });
            }
        });
    }

    private static void note(Project project, String folder, String line) {
        Matcher matcher = ERROR.matcher(line);
        if (!matcher.find()) {
            return;
        }
        String raw = matcher.group(1);
        int row = Integer.parseInt(matcher.group(2));
        int column = Integer.parseInt(matcher.group(3));
        Path file = Path.of(raw);
        if (!file.isAbsolute() && folder != null) {
            file = Path.of(folder).resolve(raw);
        }
        String path = file.toAbsolutePath().normalize().toString();
        String message = line.contains("<-")
                ? "Jason спря тук. Преди <- трябва да има условие, или махни празното двоеточие."
                : "Jason спря на ред " + row + ".";
        JasonRunMarks.get(project).add(path, new JasonRunMarks.Mark(row, column, message));
        ApplicationManager.getApplication().invokeLater(() -> refresh(project, path));
    }

    private static void refresh(Project project, String path) {
        if (project.isDisposed()) {
            return;
        }
        VirtualFile file = LocalFileSystem.getInstance().refreshAndFindFileByPath(JasonRunMarks.key(path));
        if (file == null) {
            return;
        }
        PsiFile psi = PsiManager.getInstance(project).findFile(file);
        if (psi != null) {
            DaemonCodeAnalyzer.getInstance(project).restart(psi);
        }
    }

    private static String workingDirectory(ExecutionEnvironment environment) {
        if (environment.getRunProfile() instanceof CommonJavaRunConfigurationParameters parameters) {
            return parameters.getWorkingDirectory();
        }
        return environment.getProject().getBasePath();
    }
}
