package com.scorpio.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.scorpio.exception.PlcException;
import com.scorpio.model.Category;
import com.scorpio.model.DataType;
import com.scorpio.model.Measure;
import com.scorpio.model.MeasureSearchResult;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Slf4j
public class PlcService {

    private final ObjectMapper objectMapper;

    public PlcService() {
        this.objectMapper = new ObjectMapper();
    }

    // ==================== CHARGEMENT ====================

    public Category loadFromFile(Path filePath) {
        if (filePath == null) {
            throw new PlcException("Le chemin du fichier ne peut pas être null");
        }
        if (!Files.exists(filePath)) {
            throw new PlcException("Le fichier n'existe pas : " + filePath);
        }
        try (InputStream is = Files.newInputStream(filePath)) {
            Category root = objectMapper.readValue(is, Category.class);
            log.info("Arbre chargé depuis {} avec la catégorie racine : {}", filePath, root.getName());
            return root;
        } catch (IOException e) {
            throw new PlcException("Erreur lors de la lecture du fichier : " + filePath, e);
        }
    }

    public Category loadFromResource(String resourcePath) {
        if (resourcePath == null || resourcePath.isBlank()) {
            throw new PlcException("Le chemin de la ressource ne peut pas être null ou vide");
        }
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(resourcePath)) {
            if (is == null) {
                throw new PlcException("Ressource introuvable : " + resourcePath);
            }
            Category root = objectMapper.readValue(is, Category.class);
            log.info("Arbre chargé depuis la ressource {} avec la catégorie racine : {}", resourcePath, root.getName());
            return root;
        } catch (IOException e) {
            throw new PlcException("Erreur lors de la lecture de la ressource : " + resourcePath, e);
        }
    }

    // ==================== RECHERCHE PAR NOM ====================

    public List<MeasureSearchResult> findAll(Category root) {
        validateRoot(root);
        List<MeasureSearchResult> results = new ArrayList<>();
        collectAllMeasures(root, root.getName(), results);
        log.info("Nombre total de mesures : {}", results.size());
        return results;
    }

    private void collectAllMeasures(Category category, String currentPath, List<MeasureSearchResult> results) {
        if (category.getMeasures() != null) {
            for (Measure measure : category.getMeasures()) {
                results.add(new MeasureSearchResult(measure, currentPath));
            }
        }
        if (category.getCategories() != null) {
            for (Category subCategory : category.getCategories()) {
                collectAllMeasures(subCategory, currentPath + "/" + subCategory.getName(), results);
            }
        }
    }

    public List<MeasureSearchResult> findByNameContaining(Category root, String keyword) {
        validateRoot(root);
        validateKeyword(keyword);
        List<MeasureSearchResult> results = new ArrayList<>();
        String lowerKeyword = keyword.toLowerCase();
        searchByNameContaining(root, root.getName(), lowerKeyword, results);
        log.info("Recherche par nom contenant '{}' : {} résultat(s)", keyword, results.size());
        return results;
    }

    private void searchByNameContaining(Category category, String currentPath, String keyword, List<MeasureSearchResult> results) {
        if (category.getMeasures() != null) {
            for (Measure measure : category.getMeasures()) {
                if (measure.getName().toLowerCase().contains(keyword)) {
                    results.add(new MeasureSearchResult(measure, currentPath));
                }
            }
        }
        if (category.getCategories() != null) {
            for (Category subCategory : category.getCategories()) {
                searchByNameContaining(subCategory, currentPath + "/" + subCategory.getName(), keyword, results);
            }
        }
    }

    public MeasureSearchResult findByNameExact(Category root, String name) {
        validateRoot(root);
        validateKeyword(name);
        MeasureSearchResult result = searchByNameExact(root, root.getName(), name);
        if (result != null) {
            log.info("Mesure trouvée avec le nom '{}' : {}", name, result);
        } else {
            log.info("Aucune mesure trouvée avec le nom '{}'", name);
        }
        return result;
    }

    private MeasureSearchResult searchByNameExact(Category category, String currentPath, String name) {
        if (category.getMeasures() != null) {
            for (Measure measure : category.getMeasures()) {
                if (measure.getName().equalsIgnoreCase(name)) {
                    return new MeasureSearchResult(measure, currentPath);
                }
            }
        }
        if (category.getCategories() != null) {
            for (Category subCategory : category.getCategories()) {
                MeasureSearchResult result = searchByNameExact(subCategory, currentPath + "/" + subCategory.getName(), name);
                if (result != null) {
                    return result;
                }
            }
        }
        return null;
    }

    public List<MeasureSearchResult> findByNameStartingWith(Category root, String prefix) {
        validateRoot(root);
        validateKeyword(prefix);
        List<MeasureSearchResult> results = new ArrayList<>();
        String lowerPrefix = prefix.toLowerCase();
        searchByNameStartingWith(root, root.getName(), lowerPrefix, results);
        log.info("Recherche par nom commençant par '{}' : {} résultat(s)", prefix, results.size());
        return results;
    }

    private void searchByNameStartingWith(Category category, String currentPath, String prefix, List<MeasureSearchResult> results) {
        if (category.getMeasures() != null) {
            for (Measure measure : category.getMeasures()) {
                if (measure.getName().toLowerCase().startsWith(prefix)) {
                    results.add(new MeasureSearchResult(measure, currentPath));
                }
            }
        }
        if (category.getCategories() != null) {
            for (Category subCategory : category.getCategories()) {
                searchByNameStartingWith(subCategory, currentPath + "/" + subCategory.getName(), prefix, results);
            }
        }
    }

    public List<MeasureSearchResult> findByNameEndingWith(Category root, String suffix) {
        validateRoot(root);
        validateKeyword(suffix);
        List<MeasureSearchResult> results = new ArrayList<>();
        String lowerSuffix = suffix.toLowerCase();
        searchByNameEndingWith(root, root.getName(), lowerSuffix, results);
        log.info("Recherche par nom finissant par '{}' : {} résultat(s)", suffix, results.size());
        return results;
    }

    private void searchByNameEndingWith(Category category, String currentPath, String suffix, List<MeasureSearchResult> results) {
        if (category.getMeasures() != null) {
            for (Measure measure : category.getMeasures()) {
                if (measure.getName().toLowerCase().endsWith(suffix)) {
                    results.add(new MeasureSearchResult(measure, currentPath));
                }
            }
        }
        if (category.getCategories() != null) {
            for (Category subCategory : category.getCategories()) {
                searchByNameEndingWith(subCategory, currentPath + "/" + subCategory.getName(), suffix, results);
            }
        }
    }

    public List<MeasureSearchResult> findByNameMatching(Category root, String regex) {
        validateRoot(root);
        if (regex == null || regex.isBlank()) {
            throw new PlcException("L'expression régulière ne peut pas être null ou vide");
        }
        Pattern pattern;
        try {
            pattern = Pattern.compile(regex, Pattern.CASE_INSENSITIVE);
        } catch (Exception e) {
            throw new PlcException("Expression régulière invalide : " + regex, e);
        }
        List<MeasureSearchResult> results = new ArrayList<>();
        searchByNameMatching(root, root.getName(), pattern, results);
        log.info("Recherche par regex '{}' : {} résultat(s)", regex, results.size());
        return results;
    }

    private void searchByNameMatching(Category category, String currentPath, Pattern pattern, List<MeasureSearchResult> results) {
        if (category.getMeasures() != null) {
            for (Measure measure : category.getMeasures()) {
                if (pattern.matcher(measure.getName()).matches()) {
                    results.add(new MeasureSearchResult(measure, currentPath));
                }
            }
        }
        if (category.getCategories() != null) {
            for (Category subCategory : category.getCategories()) {
                searchByNameMatching(subCategory, currentPath + "/" + subCategory.getName(), pattern, results);
            }
        }
    }

    // ==================== RECHERCHE PAR ID ====================

    public MeasureSearchResult findById(Category root, long id) {
        validateRoot(root);
        MeasureSearchResult result = searchById(root, root.getName(), id);
        if (result != null) {
            log.info("Mesure trouvée avec l'id {} : {}", id, result);
        } else {
            log.info("Aucune mesure trouvée avec l'id {}", id);
        }
        return result;
    }

    private MeasureSearchResult searchById(Category category, String currentPath, long id) {
        if (category.getMeasures() != null) {
            for (Measure measure : category.getMeasures()) {
                if (measure.getId() == id) {
                    return new MeasureSearchResult(measure, currentPath);
                }
            }
        }
        if (category.getCategories() != null) {
            for (Category subCategory : category.getCategories()) {
                MeasureSearchResult result = searchById(subCategory, currentPath + "/" + subCategory.getName(), id);
                if (result != null) {
                    return result;
                }
            }
        }
        return null;
    }

    public List<MeasureSearchResult> findByIds(Category root, List<Long> ids) {
        validateRoot(root);
        if (ids == null || ids.isEmpty()) {
            throw new PlcException("La liste d'ids ne peut pas être null ou vide");
        }
        Set<Long> idSet = Set.copyOf(ids);
        List<MeasureSearchResult> results = new ArrayList<>();
        searchByIds(root, root.getName(), idSet, results);
        log.info("Recherche par ids {} : {} résultat(s)", ids, results.size());
        return results;
    }

    private void searchByIds(Category category, String currentPath, Set<Long> ids, List<MeasureSearchResult> results) {
        if (category.getMeasures() != null) {
            for (Measure measure : category.getMeasures()) {
                if (ids.contains(measure.getId())) {
                    results.add(new MeasureSearchResult(measure, currentPath));
                }
            }
        }
        if (category.getCategories() != null) {
            for (Category subCategory : category.getCategories()) {
                searchByIds(subCategory, currentPath + "/" + subCategory.getName(), ids, results);
            }
        }
    }

    public List<MeasureSearchResult> findByIdRange(Category root, long minId, long maxId) {
        validateRoot(root);
        if (minId > maxId) {
            throw new PlcException("L'id minimum ne peut pas être supérieur à l'id maximum");
        }
        List<MeasureSearchResult> results = new ArrayList<>();
        searchByIdRange(root, root.getName(), minId, maxId, results);
        log.info("Recherche par plage d'id [{}, {}] : {} résultat(s)", minId, maxId, results.size());
        return results;
    }

    private void searchByIdRange(Category category, String currentPath, long minId, long maxId, List<MeasureSearchResult> results) {
        if (category.getMeasures() != null) {
            for (Measure measure : category.getMeasures()) {
                if (measure.getId() >= minId && measure.getId() <= maxId) {
                    results.add(new MeasureSearchResult(measure, currentPath));
                }
            }
        }
        if (category.getCategories() != null) {
            for (Category subCategory : category.getCategories()) {
                searchByIdRange(subCategory, currentPath + "/" + subCategory.getName(), minId, maxId, results);
            }
        }
    }

    // ==================== RECHERCHE PAR DATATYPE ====================

    public List<MeasureSearchResult> findByDataType(Category root, DataType dataType) {
        validateRoot(root);
        if (dataType == null) {
            throw new PlcException("Le dataType ne peut pas être null");
        }
        List<MeasureSearchResult> results = new ArrayList<>();
        searchByDataType(root, root.getName(), dataType, results);
        log.info("Recherche par dataType '{}' : {} résultat(s)", dataType, results.size());
        return results;
    }

    private void searchByDataType(Category category, String currentPath, DataType dataType, List<MeasureSearchResult> results) {
        if (category.getMeasures() != null) {
            for (Measure measure : category.getMeasures()) {
                if (measure.getDataType() == dataType) {
                    results.add(new MeasureSearchResult(measure, currentPath));
                }
            }
        }
        if (category.getCategories() != null) {
            for (Category subCategory : category.getCategories()) {
                searchByDataType(subCategory, currentPath + "/" + subCategory.getName(), dataType, results);
            }
        }
    }

    public List<MeasureSearchResult> findByDataTypes(Category root, DataType... dataTypes) {
        validateRoot(root);
        if (dataTypes == null || dataTypes.length == 0) {
            throw new PlcException("Au moins un dataType doit être spécifié");
        }
        Set<DataType> dataTypeSet = Set.of(dataTypes);
        List<MeasureSearchResult> results = new ArrayList<>();
        searchByDataTypes(root, root.getName(), dataTypeSet, results);
        log.info("Recherche par dataTypes {} : {} résultat(s)", Arrays.toString(dataTypes), results.size());
        return results;
    }

    private void searchByDataTypes(Category category, String currentPath, Set<DataType> dataTypes, List<MeasureSearchResult> results) {
        if (category.getMeasures() != null) {
            for (Measure measure : category.getMeasures()) {
                if (dataTypes.contains(measure.getDataType())) {
                    results.add(new MeasureSearchResult(measure, currentPath));
                }
            }
        }
        if (category.getCategories() != null) {
            for (Category subCategory : category.getCategories()) {
                searchByDataTypes(subCategory, currentPath + "/" + subCategory.getName(), dataTypes, results);
            }
        }
    }

    // ==================== RECHERCHE PAR CATEGORIE ====================

    public List<MeasureSearchResult> findByCategoryName(Category root, String categoryName) {
        validateRoot(root);
        validateKeyword(categoryName);
        List<MeasureSearchResult> results = new ArrayList<>();
        searchByCategoryName(root, root.getName(), categoryName.toLowerCase(), results);
        log.info("Recherche dans la catégorie '{}' : {} résultat(s)", categoryName, results.size());
        return results;
    }

    private void searchByCategoryName(Category category, String currentPath, String categoryName, List<MeasureSearchResult> results) {
        if (category.getName().toLowerCase().contains(categoryName)) {
            collectAllMeasures(category, currentPath, results);
        } else if (category.getCategories() != null) {
            for (Category subCategory : category.getCategories()) {
                searchByCategoryName(subCategory, currentPath + "/" + subCategory.getName(), categoryName, results);
            }
        }
    }

    public List<MeasureSearchResult> findByCategoryId(Category root, long categoryId) {
        validateRoot(root);
        List<MeasureSearchResult> results = new ArrayList<>();
        searchByCategoryId(root, root.getName(), categoryId, results);
        log.info("Recherche dans la catégorie id {} : {} résultat(s)", categoryId, results.size());
        return results;
    }

    private void searchByCategoryId(Category category, String currentPath, long categoryId, List<MeasureSearchResult> results) {
        if (category.getId() == categoryId) {
            collectAllMeasures(category, currentPath, results);
        } else if (category.getCategories() != null) {
            for (Category subCategory : category.getCategories()) {
                searchByCategoryId(subCategory, currentPath + "/" + subCategory.getName(), categoryId, results);
            }
        }
    }

    public Category getCategoryById(Category root, long categoryId) {
        validateRoot(root);
        Category result = searchCategoryById(root, categoryId);
        if (result != null) {
            log.info("Catégorie trouvée avec l'id {} : {}", categoryId, result.getName());
        } else {
            log.info("Aucune catégorie trouvée avec l'id {}", categoryId);
        }
        return result;
    }

    private Category searchCategoryById(Category category, long categoryId) {
        if (category.getId() == categoryId) {
            return category;
        }
        if (category.getCategories() != null) {
            for (Category subCategory : category.getCategories()) {
                Category result = searchCategoryById(subCategory, categoryId);
                if (result != null) {
                    return result;
                }
            }
        }
        return null;
    }

    public Category getCategoryByName(Category root, String name) {
        validateRoot(root);
        validateKeyword(name);
        Category result = searchCategoryByName(root, name);
        if (result != null) {
            log.info("Catégorie trouvée avec le nom '{}' : id={}", name, result.getId());
        } else {
            log.info("Aucune catégorie trouvée avec le nom '{}'", name);
        }
        return result;
    }

    private Category searchCategoryByName(Category category, String name) {
        if (category.getName().equalsIgnoreCase(name)) {
            return category;
        }
        if (category.getCategories() != null) {
            for (Category subCategory : category.getCategories()) {
                Category result = searchCategoryByName(subCategory, name);
                if (result != null) {
                    return result;
                }
            }
        }
        return null;
    }

    public List<Category> getAllCategories(Category root) {
        validateRoot(root);
        List<Category> categories = new ArrayList<>();
        collectAllCategories(root, categories);
        log.info("Nombre total de catégories : {}", categories.size());
        return categories;
    }

    private void collectAllCategories(Category category, List<Category> categories) {
        categories.add(category);
        if (category.getCategories() != null) {
            for (Category subCategory : category.getCategories()) {
                collectAllCategories(subCategory, categories);
            }
        }
    }

    // ==================== RECHERCHE COMBINEE ====================

    public List<MeasureSearchResult> findByNameAndDataType(Category root, String keyword, DataType dataType) {
        validateRoot(root);
        validateKeyword(keyword);
        if (dataType == null) {
            throw new PlcException("Le dataType ne peut pas être null");
        }
        List<MeasureSearchResult> results = new ArrayList<>();
        String lowerKeyword = keyword.toLowerCase();
        searchByNameAndDataType(root, root.getName(), lowerKeyword, dataType, results);
        log.info("Recherche par nom '{}' et dataType '{}' : {} résultat(s)", keyword, dataType, results.size());
        return results;
    }

    private void searchByNameAndDataType(Category category, String currentPath, String keyword, DataType dataType, List<MeasureSearchResult> results) {
        if (category.getMeasures() != null) {
            for (Measure measure : category.getMeasures()) {
                if (measure.getName().toLowerCase().contains(keyword) && measure.getDataType() == dataType) {
                    results.add(new MeasureSearchResult(measure, currentPath));
                }
            }
        }
        if (category.getCategories() != null) {
            for (Category subCategory : category.getCategories()) {
                searchByNameAndDataType(subCategory, currentPath + "/" + subCategory.getName(), keyword, dataType, results);
            }
        }
    }

    public List<MeasureSearchResult> findInCategoryByDataType(Category root, String categoryName, DataType dataType) {
        validateRoot(root);
        validateKeyword(categoryName);
        if (dataType == null) {
            throw new PlcException("Le dataType ne peut pas être null");
        }
        Category targetCategory = getCategoryByName(root, categoryName);
        if (targetCategory == null) {
            return new ArrayList<>();
        }
        return findByDataType(targetCategory, dataType);
    }

    // ==================== STATISTIQUES ====================

    public long countAllMeasures(Category root) {
        validateRoot(root);
        long count = countMeasures(root);
        log.info("Nombre total de mesures : {}", count);
        return count;
    }

    private long countMeasures(Category category) {
        long count = 0;
        if (category.getMeasures() != null) {
            count += category.getMeasures().size();
        }
        if (category.getCategories() != null) {
            for (Category subCategory : category.getCategories()) {
                count += countMeasures(subCategory);
            }
        }
        return count;
    }

    public long countByDataType(Category root, DataType dataType) {
        validateRoot(root);
        if (dataType == null) {
            throw new PlcException("Le dataType ne peut pas être null");
        }
        long count = countMeasuresByDataType(root, dataType);
        log.info("Nombre de mesures de type {} : {}", dataType, count);
        return count;
    }

    private long countMeasuresByDataType(Category category, DataType dataType) {
        long count = 0;
        if (category.getMeasures() != null) {
            count += category.getMeasures().stream()
                    .filter(m -> m.getDataType() == dataType)
                    .count();
        }
        if (category.getCategories() != null) {
            for (Category subCategory : category.getCategories()) {
                count += countMeasuresByDataType(subCategory, dataType);
            }
        }
        return count;
    }

    public List<DataType> getDistinctDataTypes(Category root) {
        validateRoot(root);
        List<DataType> dataTypes = collectDistinctDataTypes(root).stream().toList();
        log.info("Types de données distincts : {}", dataTypes);
        return dataTypes;
    }

    private Set<DataType> collectDistinctDataTypes(Category category) {
        Set<DataType> dataTypes = new java.util.HashSet<>();
        if (category.getMeasures() != null) {
            for (Measure measure : category.getMeasures()) {
                dataTypes.add(measure.getDataType());
            }
        }
        if (category.getCategories() != null) {
            for (Category subCategory : category.getCategories()) {
                dataTypes.addAll(collectDistinctDataTypes(subCategory));
            }
        }
        return dataTypes;
    }

    // ==================== VALIDATION ====================

    private void validateRoot(Category root) {
        if (root == null) {
            throw new PlcException("La catégorie racine ne peut pas être null");
        }
    }

    private void validateKeyword(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            throw new PlcException("Le mot-clé de recherche ne peut pas être null ou vide");
        }
    }
}
