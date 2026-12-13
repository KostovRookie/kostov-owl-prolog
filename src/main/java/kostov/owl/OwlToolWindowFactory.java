package kostov.owl;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.fileChooser.FileChooser;
import com.intellij.openapi.fileChooser.FileChooserDescriptorFactory;
import com.intellij.openapi.fileEditor.FileEditorManager;
import com.intellij.openapi.fileEditor.FileEditorManagerEvent;
import com.intellij.openapi.fileEditor.FileEditorManagerListener;
import com.intellij.openapi.fileEditor.OpenFileDescriptor;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.util.Computable;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.openapi.vfs.VirtualFileManager;
import com.intellij.openapi.vfs.newvfs.BulkFileListener;
import com.intellij.openapi.vfs.newvfs.events.VFileEvent;
import com.intellij.openapi.wm.ToolWindow;
import com.intellij.openapi.wm.ToolWindowFactory;
import com.intellij.ide.util.PropertiesComponent;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.ui.content.ContentFactory;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JList;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTree;
import javax.swing.table.DefaultTableModel;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public final class OwlToolWindowFactory implements ToolWindowFactory {
    private static final String PROTEGE_KEY = "kostov.owl.protege.path";

    @Override
    public void createToolWindowContent(@NotNull Project project, @NotNull ToolWindow toolWindow) {
        var ui = new Studio(project);
        var content = ContentFactory.getInstance().createContent(ui.panel, "", false);
        toolWindow.getContentManager().addContent(content);
        project.getMessageBus().connect(toolWindow.getDisposable())
                .subscribe(FileEditorManagerListener.FILE_EDITOR_MANAGER, new FileEditorManagerListener() {
                    @Override
                    public void selectionChanged(@NotNull FileEditorManagerEvent event) {
                        ui.load(FileEditorManager.getInstance(project).getSelectedFiles());
                    }
                });
        ui.load(FileEditorManager.getInstance(project).getSelectedFiles());
        project.getMessageBus().connect(toolWindow.getDisposable())
                .subscribe(VirtualFileManager.VFS_CHANGES, new BulkFileListener() {
                    @Override
                    public void after(@NotNull List<? extends VFileEvent> events) {
                        for (VFileEvent event : events) {
                            if (ui.file != null && ui.file.equals(event.getFile())) {
                                ApplicationManager.getApplication().invokeLater(() -> {
                                    ui.note("Файлът е променен на диска");
                                    ui.load(new VirtualFile[]{ui.file});
                                });
                            }
                        }
                    }
                });
    }

    private static final class Studio {
        private final Project project;
        private final JPanel panel = new JPanel(new BorderLayout());
        private final JTree tree = new JTree(new DefaultMutableTreeNode("Отвори .owl файл"));
        private final OwlGraphPanel graph = new OwlGraphPanel();
        private final JTextArea queryField = new JTextArea(OwlSparql.prefixes("") + """
                SELECT ?class ?label WHERE {
                  ?class a owl:Class .
                  OPTIONAL { ?class rdfs:label ?label . FILTER(lang(?label) = "bg") }
                }
                LIMIT 30
                """, 8, 40);
        private final DefaultTableModel tableModel = new DefaultTableModel();
        private final JTable resultTable = new JTable(tableModel);
        private final JLabel queryStatus = new JLabel(" ");
        private final JLabel selection = new JLabel("Нищо не е избрано");
        private final DefaultListModel<String> history = new DefaultListModel<>();
        private final JTextArea problems = new JTextArea("Няма грешки при четене на онтологията.");
        private VirtualFile file;
        private OwlIndex index;
        private OwlIndex.Entity selected;

        private Studio(Project project) {
            this.project = project;
            tree.setRootVisible(true);
            graph.setOnSelect(this::select);
            tree.addTreeSelectionListener(event -> select(entityOf(event.getPath())));
            tree.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent event) {
                    if (event.getClickCount() == 2) {
                        openSource();
                    }
                }
            });
            resultTable.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent event) {
                    if (event.getClickCount() == 2) {
                        openResult();
                    }
                }
            });

            var tabs = new JTabbedPane();
            tabs.addTab("Структура", new JBScrollPane(tree));
            tabs.addTab("Визуализация", visualization());
            tabs.addTab("Заявки", queryPanel());
            tabs.addTab("Помощ", new JBScrollPane(help()));
            tabs.addTab("Технически", technical());

            var source = new JButton("Към източника");
            source.addActionListener(event -> openSource());
            var protege = new JButton("Отвори в Protégé");
            protege.addActionListener(event -> openProtege());
            var bar = new JPanel(new FlowLayout(FlowLayout.LEFT));
            bar.add(source);
            bar.add(protege);
            bar.add(selection);

            panel.add(bar, BorderLayout.NORTH);
            panel.add(tabs, BorderLayout.CENTER);
        }

        private JPanel visualization() {
            var zoomIn = new JButton("+");
            var zoomOut = new JButton("−");
            var fit = new JButton("Вмести");
            var expand = new JButton("Разгъни");
            var collapse = new JButton("Свий");
            zoomIn.addActionListener(event -> graph.zoomBy(1.2));
            zoomOut.addActionListener(event -> graph.zoomBy(0.8));
            fit.addActionListener(event -> graph.fit());
            expand.addActionListener(event -> graph.expandAll());
            collapse.addActionListener(event -> graph.collapseAll());
            var bar = new JPanel(new FlowLayout(FlowLayout.LEFT));
            bar.add(zoomOut);
            bar.add(zoomIn);
            bar.add(fit);
            bar.add(expand);
            bar.add(collapse);
            var panel = new JPanel(new BorderLayout());
            panel.add(bar, BorderLayout.NORTH);
            panel.add(graph, BorderLayout.CENTER);
            return panel;
        }

        private JSplitPane queryPanel() {
            queryField.setLineWrap(true);
            queryField.setWrapStyleWord(true);
            var examples = new JComboBox<>(new String[]{
                    "Класове с български етикет",
                    "Подкласове",
                    "Индивиди и типове",
                    "Литерали",
                    "Ограничения"
            });
            examples.addActionListener(event -> queryField.setText(example(String.valueOf(examples.getSelectedItem()))));
            var run = new JButton("Пусни SPARQL");
            run.addActionListener(event -> runQuery());
            var top = new JPanel(new BorderLayout(6, 6));
            top.add(examples, BorderLayout.NORTH);
            top.add(new JScrollPane(queryField), BorderLayout.CENTER);
            var buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
            buttons.add(run);
            buttons.add(queryStatus);
            top.add(buttons, BorderLayout.SOUTH);
            var split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, top, new JScrollPane(resultTable));
            split.setResizeWeight(0.45);
            return split;
        }

        private String example(String name) {
            String body = switch (name) {
                case "Подкласове" -> """
                        SELECT ?child ?parent WHERE {
                          ?child rdfs:subClassOf ?parent .
                          FILTER(isIRI(?child) && isIRI(?parent))
                        }
                        LIMIT 40
                        """;
                case "Индивиди и типове" -> """
                        SELECT ?individual ?type WHERE {
                          ?individual a ?type .
                          FILTER(isIRI(?individual) && isIRI(?type)
                            && ?type != owl:Class
                            && ?type != owl:NamedIndividual
                            && ?type != owl:ObjectProperty
                            && ?type != owl:DatatypeProperty)
                        }
                        LIMIT 40
                        """;
                case "Литерали" -> """
                        SELECT ?subject ?property ?value WHERE {
                          ?subject ?property ?value .
                          FILTER(isLiteral(?value))
                        }
                        LIMIT 40
                        """;
                case "Ограничения" -> """
                        SELECT ?class ?property ?value WHERE {
                          ?class rdfs:subClassOf ?restriction .
                          ?restriction owl:onProperty ?property .
                          ?restriction owl:someValuesFrom ?value .
                        }
                        LIMIT 40
                        """;
                default -> """
                        SELECT ?class ?label WHERE {
                          ?class a owl:Class .
                          OPTIONAL { ?class rdfs:label ?label }
                        }
                        LIMIT 30
                        """;
            };
            return OwlSparql.prefixes(index == null ? "" : index.namespace) + body;
        }

        private JTextArea help() {
            var area = new JTextArea("""
                    Плъгин за студенти и преподаватели. Чете RDF/XML, Turtle и OWL/XML.

                    Структура показва класове, свойства, инстанции, връзки, атрибути и брой аксиоми.
                    Визуализация: колелцето увеличава, влачене на фона мести платното, влачене на кутия я премества.
                    Двоен клик свива или разгъва подкласовете. Бутоните +, −, Вмести, Разгъни и Свий правят същото.
                    Заявки са SPARQL, както в Protégé. Двоен клик върху URI отваря реда в XML.
                    Технически пази история на презарежданията и показва целия текст на грешката, ако файлът или заявката гръмне.
                    „Отвори в Protégé“ пуска файла във външния редактор, ако Protégé е инсталиран.

                    Prolog: низ, който започва с { или [, се проверява като JSON.

                    Автор: Georgi Kostov, staff engineer
                    За въпроси, съвети и помощ:
                    georgihristovkostov@gmail.com
                    kostovplovdiv.bg
                    """);
            area.setEditable(false);
            area.setLineWrap(true);
            area.setWrapStyleWord(true);
            return area;
        }

        private void load(VirtualFile[] files) {
            VirtualFile owl = null;
            for (VirtualFile candidate : files) {
                if (OwlFiles.isOntology(candidate)) {
                    owl = candidate;
                    break;
                }
            }
            file = owl;
            if (owl == null) {
                index = null;
                graph.setIndex(null);
                setRoot(new DefaultMutableTreeNode("Отвори онтология (.owl, .ttl, .owx)"));
                return;
            }
            VirtualFile current = owl;
            ApplicationManager.getApplication().executeOnPooledThread(() -> {
                try {
                    OwlIndex parsed = ApplicationManager.getApplication().runReadAction(
                            (Computable<OwlIndex>) () -> {
                                try {
                                    return OwlIndex.parse(current);
                                } catch (Exception exception) {
                                    throw new RuntimeException(exception);
                                }
                            });
                    ApplicationManager.getApplication().invokeLater(() -> show(parsed));
                } catch (RuntimeException exception) {
                    ApplicationManager.getApplication().invokeLater(() -> {
                        setRoot(new DefaultMutableTreeNode("Грешка при четене"));
                        graph.setIndex(null);
                        fail("Онтологията не се чете", exception);
                    });
                }
            });
        }

        private void show(OwlIndex parsed) {
            index = parsed;
            graph.setIndex(parsed);
            setRoot(parsed.toTree(file.getName()));
            problems.setText("Няма грешки при четене на онтологията.");
            note("Презаредено: " + parsed.classes.size() + " класа, "
                    + parsed.individuals.size() + " индивида, "
                    + parsed.logicalAxioms + " логически аксиоми");
            refreshPrefix();
        }

        private void refreshPrefix() {
            String text = queryField.getText();
            int body = text.toLowerCase().indexOf("select ");
            if (body < 0) {
                body = text.toLowerCase().indexOf("ask ");
            }
            if (body < 0 || index == null) {
                return;
            }
            queryField.setText(OwlSparql.prefixes(index.namespace) + text.substring(body));
        }

        private JSplitPane technical() {
            problems.setEditable(false);
            problems.setLineWrap(true);
            problems.setWrapStyleWord(true);
            var split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                    new JScrollPane(new JList<>(history)),
                    new JScrollPane(problems));
            split.setResizeWeight(0.4);
            return split;
        }

        private void note(String message) {
            history.add(0, LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")) + "  " + message);
            while (history.size() > 40) {
                history.remove(history.size() - 1);
            }
        }

        private void fail(String where, Throwable error) {
            Throwable cause = error.getCause() == null ? error : error.getCause();
            var writer = new StringWriter();
            cause.printStackTrace(new PrintWriter(writer));
            problems.setText(where + "\n\n" + writer);
            problems.setCaretPosition(0);
            note(where + ": " + cause.getMessage());
            queryStatus.setText(cause.getMessage());
        }

        private void setRoot(DefaultMutableTreeNode root) {
            ((DefaultTreeModel) tree.getModel()).setRoot(root);
            tree.expandPath(new TreePath(root));
            for (int i = 0; i < root.getChildCount(); i++) {
                tree.expandPath(new TreePath(new Object[]{root, root.getChildAt(i)}));
            }
        }

        private void runQuery() {
            if (file == null) {
                queryStatus.setText("Отвори .owl файл");
                return;
            }
            VirtualFile current = file;
            String sparql = queryField.getText();
            ApplicationManager.getApplication().executeOnPooledThread(() -> {
                try {
                    byte[] bytes = ApplicationManager.getApplication().runReadAction((Computable<byte[]>) () -> {
                        try {
                            return current.contentsToByteArray();
                        } catch (IOException exception) {
                            throw new RuntimeException(exception);
                        }
                    });
                    OwlSparql.Table table = OwlSparql.run(bytes, sparql, index == null ? "" : index.namespace);
                    ApplicationManager.getApplication().invokeLater(() -> showTable(table));
                } catch (RuntimeException exception) {
                    ApplicationManager.getApplication().invokeLater(() -> fail("SPARQL грешка", exception));
                }
            });
        }

        private void showTable(OwlSparql.Table table) {
            tableModel.setColumnIdentifiers(table.columns().toArray());
            tableModel.setRowCount(0);
            for (java.util.List<String> row : table.rows()) {
                tableModel.addRow(row.toArray());
            }
            queryStatus.setText(table.rows().size() + " реда");
            note("SPARQL върна " + table.rows().size() + " реда");
        }

        private void openResult() {
            int row = resultTable.getSelectedRow();
            int column = resultTable.getSelectedColumn();
            if (row < 0 || column < 0 || index == null) {
                return;
            }
            String value = String.valueOf(resultTable.getValueAt(row, column));
            OwlIndex.Entity entity = findByIri(value);
            if (entity == null) {
                queryStatus.setText("Този резултат не е елемент от файла");
                return;
            }
            select(entity);
            openSource();
        }

        private @Nullable OwlIndex.Entity findByIri(String value) {
            for (OwlIndex.Entity entity : concat()) {
                if (entity.iri.equals(value) || value.endsWith("#" + entity.name) || value.endsWith("/" + entity.name)) {
                    return entity;
                }
            }
            return null;
        }

        private java.util.List<OwlIndex.Entity> concat() {
            java.util.List<OwlIndex.Entity> all = new java.util.ArrayList<>();
            all.addAll(index.classes.values());
            all.addAll(index.objectProperties.values());
            all.addAll(index.dataProperties.values());
            all.addAll(index.individuals.values());
            return all;
        }

        private void select(@Nullable OwlIndex.Entity entity) {
            selected = entity;
            selection.setText(entity == null ? "Нищо не е избрано" : entity.display());
        }

        private void openSource() {
            if (file == null || selected == null || selected.offset < 0) {
                Messages.showInfoMessage(project, "Избери елемент от онтологията, който има ред в XML.", "Онтология");
                return;
            }
            new OpenFileDescriptor(project, file, selected.offset).navigate(true);
        }

        private void openProtege() {
            if (file == null) {
                Messages.showInfoMessage(project, "Отвори .owl файл.", "Protégé");
                return;
            }
            String app = protegeApp();
            if (app == null) {
                return;
            }
            try {
                new ProcessBuilder("open", "-a", app, file.getPath()).start();
            } catch (IOException exception) {
                Messages.showErrorDialog(project, exception.getMessage(), "Protégé");
            }
        }

        private @Nullable String protegeApp() {
            String saved = PropertiesComponent.getInstance().getValue(PROTEGE_KEY);
            if (saved != null && new File(saved).exists()) {
                return saved;
            }
            String found = findProtege();
            if (found != null) {
                PropertiesComponent.getInstance().setValue(PROTEGE_KEY, found);
                return found;
            }
            if (Messages.showYesNoDialog(project,
                    "Protégé не е намерен. Да посочиш ли приложението?",
                    "Protégé", "Избери", "Отказ", null) != Messages.YES) {
                return null;
            }
            VirtualFile chosen = FileChooser.chooseFile(
                    FileChooserDescriptorFactory.createSingleFileOrFolderDescriptor(), project, null);
            if (chosen == null) {
                return null;
            }
            PropertiesComponent.getInstance().setValue(PROTEGE_KEY, chosen.getPath());
            return chosen.getPath();
        }

        private static @Nullable String findProtege() {
            List<File> roots = List.of(new File("/Applications"), new File(System.getProperty("user.home"), "Applications"));
            for (File root : roots) {
                File[] apps = root.listFiles();
                if (apps == null) {
                    continue;
                }
                for (File app : apps) {
                    String name = app.getName().toLowerCase();
                    if (name.contains("protege") || app.getName().contains("Protégé")) {
                        return app.getAbsolutePath();
                    }
                }
            }
            return null;
        }

        private static @Nullable OwlIndex.Entity entityOf(@Nullable TreePath path) {
            if (path == null) {
                return null;
            }
            for (int i = path.getPathCount() - 1; i >= 0; i--) {
                if (!(path.getPathComponent(i) instanceof DefaultMutableTreeNode node)) {
                    continue;
                }
                if (node.getUserObject() instanceof OwlIndex.Ref ref && ref.entity != null) {
                    return ref.entity;
                }
            }
            return null;
        }
    }
}
