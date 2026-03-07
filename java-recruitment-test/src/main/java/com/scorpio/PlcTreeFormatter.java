package com.scorpio;

import com.scorpio.schema.Category;
import com.scorpio.schema.Measure;

import java.util.regex.Pattern;

/**
 * Formate l'arbre Bacnet en représentation texte ou graphique (DOT pour Graphviz).
 */
public class PlcTreeFormatter {

    private static final String INDENT = "  ";
    private static final Pattern SPECIAL_CHARS = Pattern.compile("[\"\\\\\\n\\r]");

    /**
     * Retourne une représentation texte indentée de l'arbre (état actuel).
     */
    public String formatTree(Category root) {
        StringBuilder sb = new StringBuilder();
        formatTreeRec(root, 0, sb);
        return sb.toString();
    }

    private void formatTreeRec(Category category, int depth, StringBuilder sb) {
        String indent = INDENT.repeat(depth);
        sb.append(indent).append("📁 ").append(category.getName()).append(" (id=").append(category.getId()).append(")\n");
        for (Measure m : category.getMeasures()) {
            sb.append(indent).append(INDENT).append("📊 ").append(m.getName())
                    .append(" [id=").append(m.getId())
                    .append(", type=").append(m.getDataType() != null ? m.getDataType().getValue() : "?")
                    .append(m.getValue() != null ? ", valeur=" + m.getValue() : "")
                    .append("]\n");
        }
        for (Category sub : category.getCategories()) {
            formatTreeRec(sub, depth + 1, sb);
        }
    }

    /**
     * Retourne une représentation au format DOT (Graphviz) pour génération d'un graphe.
     * Utilisation : exporter dans un fichier .dot puis "dot -Tpng arbre.dot -o arbre.png"
     */
    public String formatAsDot(Category root) {
        StringBuilder sb = new StringBuilder();
        sb.append("digraph BacnetTree {\n");
        sb.append("  rankdir=TB;\n");
        sb.append("  node [shape=box, style=rounded];\n");
        sb.append("  edge [arrowhead=vee];\n\n");
        formatDotRec(root, null, "root", sb);
        sb.append("}\n");
        return sb.toString();
    }

    private void formatDotRec(Category category, String parentId, String nodeId, StringBuilder sb) {
        String catId = nodeId + "_" + sanitizeId(category.getName()) + "_" + category.getId();
        String label = category.getName() + " (id=" + category.getId() + ")";
        sb.append("  \"").append(catId).append("\" [label=\"").append(escapeDot(label)).append("\", fillcolor=lightblue, style=\"rounded,filled\"];\n");
        if (parentId != null) {
            sb.append("  \"").append(parentId).append("\" -> \"").append(catId).append("\";\n");
        }
        int mIndex = 0;
        for (Measure m : category.getMeasures()) {
            String measureId = catId + "_m" + mIndex++;
            String measureLabel = m.getName() + "\\n" + (m.getDataType() != null ? m.getDataType().getValue() : "?")
                    + (m.getValue() != null ? " = " + m.getValue() : "");
            sb.append("  \"").append(measureId).append("\" [label=\"").append(escapeDot(measureLabel)).append("\", shape=ellipse, fillcolor=lightyellow, style=filled];\n");
            sb.append("  \"").append(catId).append("\" -> \"").append(measureId).append("\";\n");
        }
        int cIndex = 0;
        for (Category sub : category.getCategories()) {
            formatDotRec(sub, catId, nodeId + "_c" + cIndex++, sb);
        }
    }

    private static String sanitizeId(String s) {
        return s != null ? s.replaceAll("[^a-zA-Z0-9]", "_") : "n";
    }

    private static String escapeDot(String s) {
        if (s == null) return "";
        return SPECIAL_CHARS.matcher(s).replaceAll(m -> "\\" + m.group());
    }
}
