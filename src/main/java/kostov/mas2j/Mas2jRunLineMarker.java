package kostov.mas2j;

import com.intellij.compiler.options.CompileStepBeforeRun;
import com.intellij.execution.ExecutionException;
import com.intellij.execution.Executor;
import com.intellij.execution.RunManager;
import com.intellij.execution.RunnerAndConfigurationSettings;
import com.intellij.execution.application.ApplicationConfiguration;
import com.intellij.execution.application.ApplicationConfigurationType;
import com.intellij.execution.configurations.ConfigurationFactory;
import com.intellij.execution.configurations.ParametersList;
import com.intellij.execution.configurations.RuntimeConfigurationException;
import com.intellij.execution.executors.DefaultRunExecutor;
import com.intellij.execution.lineMarker.RunLineMarkerContributor;
import com.intellij.execution.runners.ExecutionEnvironmentBuilder;
import com.intellij.icons.AllIcons;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.CommonDataKeys;
import com.intellij.openapi.module.Module;
import com.intellij.openapi.module.ModuleManager;
import com.intellij.openapi.module.ModuleUtilCore;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import kostov.i18n.L;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class Mas2jRunLineMarker extends RunLineMarkerContributor {
    private static final AnAction RUN = new RunAction();

    @Override
    public @Nullable Info getInfo(@NotNull PsiElement element) {
        if (element.getNode() == null || element.getNode().getElementType() != Mas2jTokenTypes.KEYWORD) {
            return null;
        }
        if (!"MAS".equals(element.getText())) {
            return null;
        }
        return new Info(AllIcons.Actions.Execute, new AnAction[]{RUN},
                ignored -> L.t("Run JaCaMo", "Пусни JaCaMo"));
    }

    private static final class RunAction extends AnAction {
        private RunAction() {
            super(() -> L.t("Run JaCaMo", "Пусни JaCaMo"));
        }

        @Override
        public void actionPerformed(@NotNull AnActionEvent event) {
            Project project = event.getProject();
            PsiElement element = event.getData(CommonDataKeys.PSI_ELEMENT);
            PsiFile file = element == null ? event.getData(CommonDataKeys.PSI_FILE) : element.getContainingFile();
            if (project == null || file == null || file.getVirtualFile() == null) {
                return;
            }
            VirtualFile virtual = file.getVirtualFile();
            VirtualFile folder = virtual.getParent();
            if (folder == null) {
                return;
            }
            Module module = ModuleUtilCore.findModuleForFile(virtual, project);
            if (module == null) {
                Module[] modules = ModuleManager.getInstance(project).getModules();
                if (modules.length == 1) {
                    module = modules[0];
                }
            }
            if (module == null) {
                Messages.showErrorDialog(project,
                        L.t("Open the folder as a Maven project so Jason and the agent classes are on the path.",
                                "Отвори папката като Maven проект, за да има Jason и класовете на агента в пътя."),
                        "JaCaMo");
                return;
            }
            String system = Mas2jModel.parse(file.getText()).systemName;
            String title = system.isBlank() ? virtual.getName() : system;
            ConfigurationFactory factory = ApplicationConfigurationType.getInstance().getConfigurationFactories()[0];
            RunnerAndConfigurationSettings settings = RunManager.getInstance(project)
                    .createConfiguration("JaCaMo " + title, factory);
            ApplicationConfiguration configuration = (ApplicationConfiguration) settings.getConfiguration();
            configuration.setMainClassName("jason.infra.local.RunLocalMAS");
            configuration.setModule(module);
            configuration.setWorkingDirectory(folder.getPath());
            ParametersList parameters = new ParametersList();
            parameters.add(virtual.getPath());
            configuration.setProgramParameters(parameters.getParametersString());
            CompileStepBeforeRun.MakeBeforeRunTask make = new CompileStepBeforeRun.MakeBeforeRunTask();
            make.setEnabled(true);
            configuration.setBeforeRunTasks(java.util.List.of(make));
            settings.setTemporary(true);
            try {
                configuration.checkConfiguration();
            } catch (RuntimeConfigurationException exception) {
                Messages.showErrorDialog(project,
                        L.t("This module has no jason.infra.local.RunLocalMAS. Reload the Maven project so jason-interpreter is on the classpath.",
                                "В модула няма jason.infra.local.RunLocalMAS. Презареди Maven проекта, за да влезе jason-interpreter."),
                        "JaCaMo");
                return;
            }
            RunManager.getInstance(project).addConfiguration(settings);
            RunManager.getInstance(project).setSelectedConfiguration(settings);
            Executor executor = DefaultRunExecutor.getRunExecutorInstance();
            try {
                ExecutionEnvironmentBuilder.create(executor, settings).buildAndExecute();
            } catch (ExecutionException exception) {
                Messages.showErrorDialog(project, exception.getMessage(), "JaCaMo");
            }
        }
    }
}
