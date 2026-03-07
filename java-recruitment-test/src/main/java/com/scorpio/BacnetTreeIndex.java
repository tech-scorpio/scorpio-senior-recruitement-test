package com.scorpio;

import com.scorpio.schema.Category;
import com.scorpio.schema.DataType;
import com.scorpio.schema.Measure;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Arbre Bacnet indexé pour des recherches O(1) ou O(k) au lieu d'un parcours complet O(N).
 * Les index sont construits au chargement et mis à jour à chaque add (mesure ou catégorie).
 */
public class BacnetTreeIndex {

    private static final String PATH_SEPARATOR = "/";

    private final Category root;

    /** Index id mesure → MeasureWithPath (recherche par id en O(1)). */
    private final Map<Long, MeasureWithPath> byId = new HashMap<>();

    /** Index dataType → liste de mesures (recherche par type en O(1)). */
    private final Map<DataType, List<MeasureWithPath>> byType = new HashMap<>();

    /** Index chemin catégorie → Category (findCategoryByPath en O(1)). */
    private final Map<String, Category> byPath = new HashMap<>();

    /** Index mot (lowercase) → mesures dont le nom contient ce mot (recherche par mot en O(1) si mot indexé). */
    private final Map<String, List<MeasureWithPath>> byNameWord = new HashMap<>();

    /** Index chemin complet mesure → MeasureWithPath (findMeasureByPath en O(1)). */
    private final Map<String, MeasureWithPath> byMeasurePath = new HashMap<>();

    public BacnetTreeIndex(Category root) {
        this.root = root;
        buildIndexes();
    }

    public Category getRoot() {
        return root;
    }

    private void buildIndexes() {
        if (root == null) return;
        buildIndexesRec(root, root.getName() != null ? root.getName() : "root");
    }

    private void buildIndexesRec(Category category, String currentPath) {
        String pathKey = currentPath.trim();
        byPath.put(pathKey, category);

        for (Measure m : category.getMeasures()) {
            String fullPath = pathKey + PATH_SEPARATOR + m.getName();
            MeasureWithPath mwp = new MeasureWithPath(m, fullPath);
            byId.put(m.getId(), mwp);
            byMeasurePath.put(fullPath, mwp);

            DataType type = m.getDataType();
            if (type != null) {
                byType.computeIfAbsent(type, k -> new ArrayList<>()).add(mwp);
            }

            if (m.getName() != null && !m.getName().isBlank()) {
                for (String word : m.getName().trim().toLowerCase().split("\\s+")) {
                    if (!word.isEmpty()) {
                        byNameWord.computeIfAbsent(word, k -> new ArrayList<>()).add(mwp);
                    }
                }
            }
        }

        for (Category sub : category.getCategories()) {
            String subPath = pathKey + PATH_SEPARATOR + sub.getName();
            buildIndexesRec(sub, subPath);
        }
    }

    // ---------- Recherches (utilisent les index) ----------

    public Optional<MeasureWithPath> findMeasureById(long id) {
        return Optional.ofNullable(byId.get(id));
    }

    public List<MeasureWithPath> findMeasuresByDataType(DataType dataType) {
        if (dataType == null) return List.of();
        List<MeasureWithPath> list = byType.get(dataType);
        return list != null ? new ArrayList<>(list) : List.of();
    }

    public Optional<Category> findCategoryByPath(String path) {
        if (path == null || path.isBlank()) return Optional.empty();
        return Optional.ofNullable(byPath.get(path.trim()));
    }

    public Optional<MeasureWithPath> findMeasureByPath(String fullPath) {
        if (fullPath == null || fullPath.isBlank()) return Optional.empty();
        return Optional.ofNullable(byMeasurePath.get(fullPath.trim()));
    }

    /**
     * Recherche par mot : utilise l'index par mot si disponible, sinon parcourt les mesures indexées (byId).
     */
    public List<MeasureWithPath> findMeasuresByNameContaining(String word) {
        if (word == null || word.isBlank()) return List.of();
        String w = word.trim().toLowerCase();
        List<MeasureWithPath> fromIndex = byNameWord.get(w);
        if (fromIndex != null && !fromIndex.isEmpty()) {
            return new ArrayList<>(fromIndex);
        }
        List<MeasureWithPath> result = new ArrayList<>();
        for (MeasureWithPath mwp : byId.values()) {
            if (mwp.getMeasure().getName() != null && mwp.getMeasure().getName().toLowerCase().contains(w)) {
                result.add(mwp);
            }
        }
        return result;
    }

    // ---------- Modifications (arbre + mise à jour des index) ----------

    public Optional<MeasureWithPath> addMeasure(String path, String name, DataType dataType) {
        return addMeasure(path, name, dataType, generateId(), null);
    }

    public Optional<MeasureWithPath> addMeasure(String path, String name, DataType dataType, long id) {
        return addMeasure(path, name, dataType, id, null);
    }

    public Optional<MeasureWithPath> addMeasure(String path, String name, DataType dataType, long id, String value) {
        if (name == null || name.isBlank() || dataType == null) {
            throw new IllegalArgumentException("Le nom et le type de la mesure sont obligatoires.");
        }
        if (value != null && !value.isBlank()) {
            dataType.validateValue(value);
        }
        Optional<Category> catOpt = findCategoryByPath(path);
        if (catOpt.isEmpty()) return Optional.empty();

        Category cat = catOpt.get();
        Measure measure = new Measure();
        measure.setId(id);
        measure.setName(name.trim());
        measure.setDataType(dataType);
        if (value != null && !value.isBlank()) {
            measure.setValue(value.trim());
        }
        cat.getMeasures().add(measure);

        String fullPath = path.trim() + PATH_SEPARATOR + measure.getName();
        MeasureWithPath mwp = new MeasureWithPath(measure, fullPath);

        byId.put(id, mwp);
        byMeasurePath.put(fullPath, mwp);
        byType.computeIfAbsent(dataType, k -> new ArrayList<>()).add(mwp);
        for (String word : measure.getName().toLowerCase().split("\\s+")) {
            if (!word.isEmpty()) {
                byNameWord.computeIfAbsent(word, k -> new ArrayList<>()).add(mwp);
            }
        }

        return Optional.of(mwp);
    }

    public Optional<String> addCategory(String parentPath, String categoryName) {
        return addCategory(parentPath, categoryName, generateId());
    }

    public Optional<String> addCategory(String parentPath, String categoryName, long id) {
        if (categoryName == null || categoryName.isBlank()) {
            throw new IllegalArgumentException("Le nom de la catégorie est obligatoire.");
        }
        Optional<Category> parentOpt = findCategoryByPath(parentPath);
        if (parentOpt.isEmpty()) return Optional.empty();

        Category parent = parentOpt.get();
        Category newCategory = new Category();
        newCategory.setId(id);
        newCategory.setName(categoryName.trim());
        parent.getCategories().add(newCategory);

        String parentTrimmed = parentPath.trim();
        String newPath = parentTrimmed + (parentTrimmed.endsWith(PATH_SEPARATOR) ? "" : PATH_SEPARATOR) + newCategory.getName();
        byPath.put(newPath, newCategory);
        return Optional.of(newPath);
    }

    public boolean setMeasureValueById(long id, String value) {
        MeasureWithPath mwp = byId.get(id);
        if (mwp == null) return false;
        Measure m = mwp.getMeasure();
        if (value != null && !value.isBlank()) {
            m.getDataType().validateValue(value);
            m.setValue(value.trim());
        } else {
            m.setValue(null);
        }
        return true;
    }

    public boolean setMeasureValueByPath(String fullPath, String value) {
        MeasureWithPath mwp = byMeasurePath.get(fullPath != null ? fullPath.trim() : null);
        if (mwp == null) return false;
        Measure m = mwp.getMeasure();
        if (value != null && !value.isBlank()) {
            m.getDataType().validateValue(value);
            m.setValue(value.trim());
        } else {
            m.setValue(null);
        }
        return true;
    }

    private static long generateId() {
        return Math.abs(System.nanoTime());
    }
}
