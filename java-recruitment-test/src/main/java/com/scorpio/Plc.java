package com.scorpio;

import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

import com.scorpio.schema.Category;
import com.scorpio.schema.DataType;
import com.scorpio.schema.Measure;

@Slf4j
public class Plc {

    private static final String CMD_NAME = "name";
    private static final String CMD_TYPE = "type";
    private static final String CMD_ID = "id";
    private static final String CMD_ADD = "add";
    private static final String CMD_ADD_CATEGORY = "addcategory";
    private static final String CMD_SET = "set";
    private static final String CMD_READ = "read";
    private static final String CMD_TREE = "tree";
    private static final String CMD_EXPORT = "export";
    private static final String CMD_HELP = "help";
    private static final String CMD_QUIT = "quit";
    private static final String CMD_EXIT = "exit";

    private static final String HELP_TEXT = """
            Commandes:
              name <mot>       Recherche les mesures dont le nom contient <mot>
              type <type>      Recherche par type (Float, Boolean, Integer, Double, etc.)
              id <id>          Recherche la mesure avec l'id donné
              add <path> <nom> <type> [id] [valeur]   Ajoute une mesure (valeur optionnelle)
              addcategory <path_parent> <nom> [id]    Ajoute une sous-catégorie
              set id <id> <valeur>    Définit la valeur d'une mesure (par id)
              read id <id>     Affiche une mesure et sa valeur (par id)
              tree             Affiche l'état actuel de l'arbre (catégories et mesures)
              export <fichier> Exporte l'arbre en .txt (texte) ou .dot (Graphviz)
              help             Affiche cette aide
              quit / exit      Quitter l'application
            """;

    public static void main(String[] args) {
        try {
            args = args != null ? args : new String[0];
            String filePath = (args.length > 0 && looksLikeFilePath(args[0])) ? args[0].trim() : null;

            Category root = loadTree(filePath);
            printSummary(root);
            System.out.println(HELP_TEXT);

            BacnetTreeIndex index = new BacnetTreeIndex(root);
            try (Scanner scanner = new Scanner(System.in)) {
                while (true) {
                    System.out.print("> ");
                    if (!scanner.hasNextLine()) break;
                    String line = scanner.nextLine().trim();
                    if (line.isEmpty()) continue;

                    String[] parts = line.split("\\s+", 2);
                    String command = parts[0].toLowerCase();
                    String value = parts.length > 1 ? parts[1].trim() : "";

                    if (CMD_QUIT.equals(command) || CMD_EXIT.equals(command) || "q".equals(command)) {
                        System.out.println("Au revoir.");
                        break;
                    }
                    if (CMD_HELP.equals(command) || "?".equals(command)) {
                        System.out.println(HELP_TEXT);
                        continue;
                    }

                    try {
                        switch (command) {
                            case CMD_NAME -> runSearchByName(index, value);
                            case CMD_TYPE -> runSearchByType(index, value);
                            case CMD_ID -> runSearchById(index, value);
                            case CMD_ADD -> runAddMeasure(index, value);
                            case CMD_ADD_CATEGORY -> runAddCategory(index, value);
                            case CMD_SET -> runSetValue(index, value);
                            case CMD_READ -> runReadMeasure(index, value);
                            case CMD_TREE -> runTree(index.getRoot());
                            case CMD_EXPORT -> runExport(index.getRoot(), value);
                            default -> System.err.println("Commande inconnue: " + command + ". Tapez 'help' pour l'aide.");
                        }
                    } catch (IllegalArgumentException e) {
                        System.err.println("Erreur: " + e.getMessage());
                    } catch (IOException e) {
                        System.err.println("Erreur export: " + e.getMessage());
                    }
                }
            }
        } catch (IOException e) {
            log.error("Erreur lors du chargement de l'arbre: {}", e.getMessage());
            System.err.println("Erreur: " + e.getMessage());
            System.exit(1);
        }
    }

    private static Category loadTree(String filePath) throws IOException {
        PlcTreeLoader loader = new PlcTreeLoader();
        return loader.load(filePath);
    }

    private static boolean looksLikeFilePath(String s) {
        if (s == null || s.isBlank()) return false;
        return s.endsWith(".json") || Files.isRegularFile(Path.of(s.trim()));
    }

    private static void printSummary(Category root) {
        System.out.println("Arbre chargé. Racine: " + root.getName() + " (id=" + root.getId() + ")");
        System.out.println("Sous-catégories: " + root.getCategories().size());
    }

    private static void runSearchByName(BacnetTreeIndex index, String word) {
        List<MeasureWithPath> results = index.findMeasuresByNameContaining(word);
        System.out.println("Mesures dont le nom contient '" + word + "' (" + results.size() + ") :");
        results.forEach(mwp -> System.out.println("  " + mwp.getPath()));
    }

    private static void runSearchByType(BacnetTreeIndex index, String typeStr) {
        String normalized = typeStr.isEmpty() ? typeStr : typeStr.substring(0, 1).toUpperCase() + typeStr.substring(1).toLowerCase();
        DataType dataType = DataType.fromValue(normalized);
        List<MeasureWithPath> results = index.findMeasuresByDataType(dataType);
        System.out.println("Mesures de type " + typeStr + " (" + results.size() + ") :");
        results.forEach(mwp -> System.out.println("  " + mwp.getPath()));
    }

    private static void runSearchById(BacnetTreeIndex index, String idStr) {
        long id = Long.parseLong(idStr.trim());
        index.findMeasureById(id)
                .ifPresentOrElse(
                        mwp -> System.out.println("Mesure id " + id + " : " + mwp.getPath()),
                        () -> System.out.println("Aucune mesure trouvée avec l'id " + id));
    }

    private static void runAddMeasure(BacnetTreeIndex index, String value) {
        String[] tokens = value.split("\\s+");
        if (tokens.length < 3) {
            System.err.println("Usage: add <path> <nom> <type> [id] [valeur]  ex: add root/PAC-1/analogic-values MaMesure Float 22.5");
            return;
        }
        String path = tokens[0];
        String name = tokens[1];
        String typeStr = tokens[2];
        DataType dataType = DataType.fromValue(
                typeStr.isEmpty() ? typeStr : typeStr.substring(0, 1).toUpperCase() + typeStr.substring(1).toLowerCase());

        Long idArg = null;
        String valueArg = null;
        if (tokens.length >= 4) {
            try {
                idArg = Long.parseLong(tokens[3].trim());
                if (tokens.length >= 5) {
                    valueArg = String.join(" ", Arrays.copyOfRange(tokens, 4, tokens.length)).trim();
                }
            } catch (NumberFormatException e) {
                valueArg = String.join(" ", Arrays.copyOfRange(tokens, 3, tokens.length)).trim();
            }
        }
        if (valueArg != null && !valueArg.isBlank()) {
            dataType.validateValue(valueArg);
        }

        final String valueToUse = valueArg;
        if (idArg != null) {
            index.addMeasure(path, name, dataType, idArg, valueArg)
                    .ifPresentOrElse(
                            mwp -> System.out.println("Mesure ajoutée : " + mwp.getPath() + " (id=" + mwp.getMeasure().getId()
                                    + (valueToUse != null ? ", valeur=" + valueToUse : "") + ")"),
                            () -> System.err.println("Catégorie introuvable : " + path));
        } else {
            index.addMeasure(path, name, dataType)
                    .ifPresentOrElse(
                            mwp -> {
                                if (valueToUse != null) {
                                    mwp.getMeasure().setValue(valueToUse);
                                }
                                System.out.println("Mesure ajoutée : " + mwp.getPath() + " (id=" + mwp.getMeasure().getId()
                                        + (valueToUse != null ? ", valeur=" + valueToUse : "") + ")");
                            },
                            () -> System.err.println("Catégorie introuvable : " + path));
        }
    }

    private static void runAddCategory(BacnetTreeIndex index, String value) {
        String[] tokens = value.split("\\s+");
        if (tokens.length < 2) {
            System.err.println("Usage: addcategory <path_parent> <nom_catégorie> [id]  ex: addcategory root/PAC-1 MaSousCat");
            return;
        }
        String parentPath = tokens[0];
        String categoryName = tokens[1];
        if (tokens.length >= 3) {
            long id = Long.parseLong(tokens[2].trim());
            index.addCategory(parentPath, categoryName, id)
                    .ifPresentOrElse(
                            p -> System.out.println("Catégorie ajoutée : " + p + " (id=" + id + ")"),
                            () -> System.err.println("Parent introuvable : " + parentPath));
        } else {
            index.addCategory(parentPath, categoryName)
                    .ifPresentOrElse(
                            p -> System.out.println("Catégorie ajoutée : " + p),
                            () -> System.err.println("Parent introuvable : " + parentPath));
        }
    }

    private static void runSetValue(BacnetTreeIndex index, String value) {
        String[] tokens = value.trim().split("\\s+", 3);
        if (tokens.length < 3 || !"id".equalsIgnoreCase(tokens[0])) {
            System.err.println("Usage: set id <id> <valeur>  ex: set id 6287015995768832 22.5");
            return;
        }
        long id = Long.parseLong(tokens[1].trim());
        String measureValue = tokens.length > 2 ? tokens[2].trim() : "";
        if (index.setMeasureValueById(id, measureValue)) {
            System.out.println("Valeur définie pour la mesure id " + id + " : " + measureValue);
        } else {
            System.err.println("Mesure introuvable avec l'id " + id);
        }
    }

    private static void runReadMeasure(BacnetTreeIndex index, String value) {
        String[] tokens = value.trim().split("\\s+", 2);
        if (tokens.length < 2 || !"id".equalsIgnoreCase(tokens[0])) {
            System.err.println("Usage: read id <id>  ex: read id 6287015995768832");
            return;
        }
        long id = Long.parseLong(tokens[1].trim());
        index.findMeasureById(id)
                .ifPresentOrElse(
                        mwp -> {
                            Measure m = mwp.getMeasure();
                            System.out.println("Chemin : " + mwp.getPath());
                            System.out.println("  id=" + m.getId() + ", nom=" + m.getName() + ", type=" + m.getDataType()
                                    + ", valeur=" + (m.getValue() != null ? m.getValue() : "(non définie)"));
                        },
                        () -> System.err.println("Mesure introuvable avec l'id " + id));
    }

    private static void runTree(Category root) {
        PlcTreeFormatter formatter = new PlcTreeFormatter();
        System.out.println(formatter.formatTree(root));
    }

    private static void runExport(Category root, String value) throws IOException {
        if (value == null || value.isBlank()) {
            System.err.println("Usage: export <fichier>  ex: export arbre.txt  ou  export arbre.dot");
            return;
        }
        String pathStr = value.trim();
        PlcTreeFormatter formatter = new PlcTreeFormatter();
        String content = pathStr.toLowerCase().endsWith(".dot")
                ? formatter.formatAsDot(root)
                : formatter.formatTree(root);
        Path path = Path.of(pathStr);
        Files.writeString(path, content);
        System.out.println("Arbre exporté vers " + path.toAbsolutePath()
                + (pathStr.toLowerCase().endsWith(".dot") ? " (format Graphviz - dot -Tpng " + pathStr + " -o arbre.png)" : ""));
    }
}
