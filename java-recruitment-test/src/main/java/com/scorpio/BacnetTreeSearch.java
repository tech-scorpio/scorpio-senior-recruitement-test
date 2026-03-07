package com.scorpio;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import com.scorpio.schema.Category;
import com.scorpio.schema.DataType;
import com.scorpio.schema.Measure;

/**
 * Recherches dans l'arbre Bacnet PLC (par nom, dataType, id) avec construction du chemin de chaque mesure.
 * Permet aussi de trouver une catégorie par chemin et d'ajouter des mesures.
 */
public class BacnetTreeSearch {

    private static final String PATH_SEPARATOR = "/";

    /**
     * Trouve une catégorie par son chemin (ex. root/PAC-1/analogic-values).
     *
     * @param root catégorie racine
     * @param path chemin de la catégorie
     * @return la catégorie si trouvée
     */
    public Optional<Category> findCategoryByPath(Category root, String path) {
        if (root == null || path == null || path.isBlank()) {
            return Optional.empty();
        }
        String[] segments = path.trim().split("/");
        Category current = root;
        for (int i = 0; i < segments.length; i++) {
            String seg = segments[i].trim();
            if (seg.isEmpty()) continue;
            if (i == 0) {
                if (!seg.equals(current.getName())) return Optional.empty();
                continue;
            }
            Category next = current.getCategories().stream()
                    .filter(c -> seg.equals(c.getName()))
                    .findFirst()
                    .orElse(null);
            if (next == null) return Optional.empty();
            current = next;
        }
        return Optional.of(current);
    }

    /**
     * Ajoute une mesure dans la catégorie au chemin donné.
     *
     * @param root     catégorie racine
     * @param path     chemin de la catégorie cible (ex. root/PAC-1/analogic-values)
     * @param name     nom de la mesure
     * @param dataType type de la mesure
     * @return la mesure ajoutée avec son chemin complet, ou vide si la catégorie n'existe pas
     */
    public Optional<MeasureWithPath> addMeasure(Category root, String path, String name, DataType dataType) {
        return addMeasure(root, path, name, dataType, generateMeasureId());
    }

    /**
     * Ajoute une mesure avec un id précis dans la catégorie au chemin donné.
     */
    public Optional<MeasureWithPath> addMeasure(Category root, String path, String name, DataType dataType, long id) {
        return addMeasure(root, path, name, dataType, id, null);
    }

    /**
     * Ajoute une mesure avec id et valeur optionnelle.
     */
    public Optional<MeasureWithPath> addMeasure(Category root, String path, String name, DataType dataType, long id, String value) {
        if (name == null || name.isBlank() || dataType == null) {
            throw new IllegalArgumentException("Le nom et le type de la mesure sont obligatoires.");
        }
        if (value != null && !value.isBlank()) {
            dataType.validateValue(value);
        }
        Optional<Category> cat = findCategoryByPath(root, path);
        if (cat.isEmpty()) {
            return Optional.empty();
        }
        Measure measure = new Measure();
        measure.setId(id);
        measure.setName(name.trim());
        measure.setDataType(dataType);
        if (value != null && !value.isBlank()) {
            measure.setValue(value.trim());
        }
        cat.get().getMeasures().add(measure);
        String fullPath = buildPathForCategory(root, path) + PATH_SEPARATOR + measure.getName();
        return Optional.of(new MeasureWithPath(measure, fullPath));
    }

    /**
     * Ajoute une sous-catégorie dans la catégorie au chemin parent donné.
     *
     * @param root         catégorie racine
     * @param parentPath  chemin du parent (ex. root/PAC-1)
     * @param categoryName nom de la nouvelle catégorie
     * @return le chemin de la catégorie créée si le parent existe, vide sinon
     */
    public Optional<String> addCategory(Category root, String parentPath, String categoryName) {
        return addCategory(root, parentPath, categoryName, generateMeasureId());
    }

    /**
     * Ajoute une sous-catégorie avec un id précis.
     */
    public Optional<String> addCategory(Category root, String parentPath, String categoryName, long id) {
        if (categoryName == null || categoryName.isBlank()) {
            throw new IllegalArgumentException("Le nom de la catégorie est obligatoire.");
        }
        Optional<Category> parent = findCategoryByPath(root, parentPath);
        if (parent.isEmpty()) {
            return Optional.empty();
        }
        Category newCategory = new Category();
        newCategory.setId(id);
        newCategory.setName(categoryName.trim());
        parent.get().getCategories().add(newCategory);
        String parentTrimmed = parentPath.trim();
        String newPath = parentTrimmed + (parentTrimmed.endsWith(PATH_SEPARATOR) ? "" : PATH_SEPARATOR) + newCategory.getName();
        return Optional.of(newPath);
    }

    private static long generateMeasureId() {
        return Math.abs(System.nanoTime());
    }

    private String buildPathForCategory(Category root, String path) {
        return findCategoryByPath(root, path)
                .map(c -> path.trim())
                .orElse(path.trim());
    }

    /**
     * Trouve une mesure par son chemin complet (ex. root/PAC-1/analogic-values/Heating setpoint 1).
     */
    public Optional<MeasureWithPath> findMeasureByPath(Category root, String fullPath) {
        if (root == null || fullPath == null || fullPath.isBlank()) {
            return Optional.empty();
        }
        String[] segments = fullPath.trim().split("/");
        if (segments.length < 2) {
            return Optional.empty();
        }
        String measureName = segments[segments.length - 1].trim();
        String parentPath = segments.length == 2
                ? segments[0].trim()
                : String.join(PATH_SEPARATOR, Arrays.copyOfRange(segments, 0, segments.length - 1));
        Optional<Category> cat = findCategoryByPath(root, parentPath);
        if (cat.isEmpty()) {
            return Optional.empty();
        }
        return cat.get().getMeasures().stream()
                .filter(m -> measureName.equals(m.getName()))
                .findFirst()
                .map(m -> new MeasureWithPath(m, fullPath.trim()));
    }

    /**
     * Définit la valeur d'une mesure par son id.
     *
     * @return true si la mesure a été trouvée et la valeur définie
     */
    public boolean setMeasureValueById(Category root, long id, String value) {
        Optional<MeasureWithPath> opt = findMeasureById(root, id);
        if (opt.isEmpty()) {
            return false;
        }
        Measure m = opt.get().getMeasure();
        if (value != null && !value.isBlank()) {
            m.getDataType().validateValue(value);
            m.setValue(value.trim());
        } else {
            m.setValue(null);
        }
        return true;
    }

    /**
     * Définit la valeur d'une mesure par son chemin complet.
     */
    public boolean setMeasureValueByPath(Category root, String fullPath, String value) {
        Optional<MeasureWithPath> opt = findMeasureByPath(root, fullPath);
        if (opt.isEmpty()) {
            return false;
        }
        Measure m = opt.get().getMeasure();
        if (value != null && !value.isBlank()) {
            m.getDataType().validateValue(value);
            m.setValue(value.trim());
        } else {
            m.setValue(null);
        }
        return true;
    }

    /**
     * Recherche les mesures dont le nom contient le mot donné (insensible à la casse).
     *
     * @param root catégorie racine de l'arbre
     * @param word mot à chercher dans le nom des mesures
     * @return liste des mesures trouvées avec leur chemin
     */
    public List<MeasureWithPath> findMeasuresByNameContaining(Category root, String word) {
        List<MeasureWithPath> result = new ArrayList<>();
        if (word == null || word.isBlank()) {
            return result;
        }
        String lowerWord = word.trim().toLowerCase();
        collectMeasuresByNameContaining(root, buildPath(root.getName()), lowerWord, result);
        return result;
    }

    /**
     * Recherche les mesures dont le dataType est égal à celui donné.
     *
     * @param root     catégorie racine de l'arbre
     * @param dataType type de données recherché
     * @return liste des mesures trouvées avec leur chemin
     */
    public List<MeasureWithPath> findMeasuresByDataType(Category root, DataType dataType) {
        List<MeasureWithPath> result = new ArrayList<>();
        if (dataType == null) {
            return result;
        }
        collectMeasuresByDataType(root, buildPath(root.getName()), dataType, result);
        return result;
    }

    /**
     * Recherche la mesure dont l'id est égal à celui donné.
     *
     * @param root catégorie racine de l'arbre
     * @param id   id de la mesure recherchée
     * @return la mesure avec son chemin si trouvée, vide sinon
     */
    public Optional<MeasureWithPath> findMeasureById(Category root, long id) {
        return collectMeasureById(root, buildPath(root.getName()), id);
    }

    private void collectMeasuresByNameContaining(Category category, String currentPath, String wordLower,
                                                 List<MeasureWithPath> result) {
        for (Measure m : category.getMeasures()) {
            if (m.getName() != null && m.getName().toLowerCase().contains(wordLower)) {
                result.add(new MeasureWithPath(m, currentPath + PATH_SEPARATOR + m.getName()));
            }
        }
        for (Category sub : category.getCategories()) {
            String subPath = currentPath + PATH_SEPARATOR + sub.getName();
            collectMeasuresByNameContaining(sub, subPath, wordLower, result);
        }
    }

    private void collectMeasuresByDataType(Category category, String currentPath, DataType dataType,
                                          List<MeasureWithPath> result) {
        for (Measure m : category.getMeasures()) {
            if (dataType.equals(m.getDataType())) {
                result.add(new MeasureWithPath(m, currentPath + PATH_SEPARATOR + m.getName()));
            }
        }
        for (Category sub : category.getCategories()) {
            String subPath = currentPath + PATH_SEPARATOR + sub.getName();
            collectMeasuresByDataType(sub, subPath, dataType, result);
        }
    }

    private Optional<MeasureWithPath> collectMeasureById(Category category, String currentPath, long id) {
        for (Measure m : category.getMeasures()) {
            if (m.getId() == id) {
                return Optional.of(new MeasureWithPath(m, currentPath + PATH_SEPARATOR + m.getName()));
            }
        }
        for (Category sub : category.getCategories()) {
            String subPath = currentPath + PATH_SEPARATOR + sub.getName();
            Optional<MeasureWithPath> found = collectMeasureById(sub, subPath, id);
            if (found.isPresent()) {
                return found;
            }
        }
        return Optional.empty();
    }

    private static String buildPath(String name) {
        return name != null ? name : "";
    }
}
