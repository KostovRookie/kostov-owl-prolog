# Kostov - Ontology, OWL, Prolog & JaCaMo

IntelliJ IDEA plugin for students and teachers who work with ontologies, Prolog, and JaCaMo.

Requires IntelliJ IDEA 2025.3 or newer.

The tool window, hovers, and inspections are in English. They switch to Bulgarian when the IDE language is Bulgarian.

## What it does

- Opens OWL in RDF/XML, Turtle, and OWL/XML. Shows classes, properties, individuals, a zoomable class diagram, and SPARQL queries. Jump from an entity to its source, or open the file in Protégé.
- In Java and Kotlin, a string that names an ontology entity offers completion and a hover that says where it is used.
- In Prolog, JSON written inside a string is checked.
- Highlights JaCaMo (`.mas2j`, `.jcm`) and Jason (`.asl`) the same way JaCaMo4Code does in VS Code. Hover explains keywords, variables, and internal actions such as `.send`. Syntax errors are underlined.
- The gutter icon next to `MAS` compiles the module and runs the multi-agent system from that file's folder. If Jason stops on a line, that line is underlined.

On this Mac, Ctrl+Space switches the keyboard language. Use Ctrl+Shift+Space for completion.

## Build

```
./gradlew buildPlugin
```

The installable zip is `build/distributions/kostov-owl-prolog-1.0.1.zip`. In IntelliJ: Settings → Plugins → gear icon → Install Plugin from Disk.

## Author

Georgi Kostov, staff engineer.  
Questions: [georgihristovkostov@gmail.com](mailto:georgihristovkostov@gmail.com) or [kostovplovdiv.bg](https://kostovplovdiv.bg)

Licensed under the Apache License, Version 2.0.
