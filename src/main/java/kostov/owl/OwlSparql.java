package kostov.owl;

import org.apache.jena.query.Query;
import org.apache.jena.query.QueryExecution;
import org.apache.jena.query.QueryExecutionFactory;
import org.apache.jena.query.QueryFactory;
import org.apache.jena.query.QuerySolution;
import org.apache.jena.query.ResultSet;
import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.RDFNode;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public final class OwlSparql {
    public static @NotNull String prefixes(@org.jetbrains.annotations.Nullable String namespace) {
        String ns = namespace == null || namespace.isBlank()
                ? "http://www.w3.org/2002/07/owl#"
                : namespace;
        return """
                PREFIX owl: <http://www.w3.org/2002/07/owl#>
                PREFIX rdf: <http://www.w3.org/1999/02/22-rdf-syntax-ns#>
                PREFIX rdfs: <http://www.w3.org/2000/01/rdf-schema#>
                PREFIX ont: <%s>

                """.formatted(ns);
    }

    public record Table(List<String> columns, List<List<String>> rows) {
    }

    private OwlSparql() {
    }

    public static @NotNull Table run(byte[] rdfXml, @NotNull String sparql, @org.jetbrains.annotations.Nullable String namespace) {
        Model model = OwlModels.read(rdfXml);
        String text = sparql.toLowerCase().contains("prefix ") ? sparql : prefixes(namespace) + sparql;
        Query query = QueryFactory.create(text);
        try (QueryExecution execution = QueryExecutionFactory.create(query, model)) {
            if (query.isAskType()) {
                return new Table(List.of("ask"), List.of(List.of(Boolean.toString(execution.execAsk()))));
            }
            if (query.isConstructType()) {
                return triples(execution.execConstruct());
            }
            if (query.isDescribeType()) {
                return triples(execution.execDescribe());
            }
            return select(execution.execSelect());
        }
    }

    private static @NotNull Table select(ResultSet resultSet) {
        List<String> columns = new ArrayList<>(resultSet.getResultVars());
        List<List<String>> rows = new ArrayList<>();
        while (resultSet.hasNext() && rows.size() < 500) {
            QuerySolution solution = resultSet.next();
            List<String> row = new ArrayList<>();
            for (String column : columns) {
                row.add(text(solution.get(column)));
            }
            rows.add(row);
        }
        return new Table(columns, rows);
    }

    private static @NotNull Table triples(Model model) {
        List<List<String>> rows = new ArrayList<>();
        model.listStatements().forEachRemaining(statement -> {
            if (rows.size() < 500) {
                rows.add(List.of(
                        text(statement.getSubject()),
                        text(statement.getPredicate()),
                        text(statement.getObject())));
            }
        });
        return new Table(List.of("subject", "predicate", "object"), rows);
    }

    private static @NotNull String text(RDFNode node) {
        if (node == null) {
            return "";
        }
        if (node.isLiteral()) {
            String lexical = node.asLiteral().getLexicalForm();
            String lang = node.asLiteral().getLanguage();
            return lang == null || lang.isBlank() ? lexical : lexical + " @" + lang;
        }
        if (node.isURIResource()) {
            return node.asResource().getURI();
        }
        return node.toString();
    }
}
