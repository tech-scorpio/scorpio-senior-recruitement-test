package com.scorpio;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.scorpio.schema.Category;

import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Charge l'arbre Bacnet PLC depuis un fichier JSON (chemin fourni ou ressource par défaut).
 */
@Slf4j
public class PlcTreeLoader {

    private static final String DEFAULT_RESOURCE = "bacnetPlcTree.json";
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    /**
     * Charge l'arbre depuis le fichier dont le chemin est fourni.
     *
     * @param filePath chemin du fichier JSON (non null, non vide)
     * @return la catégorie racine
     * @throws IOException si le fichier est introuvable ou le JSON invalide
     */
    public Category loadFromFile(String filePath) throws IOException {
        if (filePath == null || filePath.isBlank()) {
            throw new IllegalArgumentException("Le chemin du fichier ne peut pas être null ou vide");
        }
        Path path = Paths.get(filePath);
        if (!Files.exists(path)) {
            throw new IOException("Fichier introuvable: " + path.toAbsolutePath());
        }
        if (!Files.isReadable(path)) {
            throw new IOException("Fichier non lisible: " + path.toAbsolutePath());
        }
        log.info("Chargement de l'arbre depuis le fichier: {}", path.toAbsolutePath());
        return OBJECT_MAPPER.readValue(path.toFile(), Category.class);
    }

    /**
     * Charge l'arbre depuis la ressource par défaut du classpath (bacnetPlcTree.json).
     *
     * @return la catégorie racine
     * @throws IOException si la ressource est introuvable ou le JSON invalide
     */
    public Category loadFromDefaultResource() throws IOException {
        log.info("Chargement de l'arbre depuis la ressource par défaut: {}", DEFAULT_RESOURCE);
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(DEFAULT_RESOURCE)) {
            if (is == null) {
                throw new IOException("Ressource introuvable dans le classpath: " + DEFAULT_RESOURCE);
            }
            return OBJECT_MAPPER.readValue(is, Category.class);
        }
    }

    /**
     * Charge l'arbre : si un chemin est fourni, charge depuis ce fichier ; sinon depuis la ressource par défaut.
     *
     * @param filePath chemin optionnel du fichier JSON (null ou vide = ressource par défaut)
     * @return la catégorie racine
     * @throws IOException si le fichier/ressource est introuvable ou le JSON invalide
     */
    public Category load(String filePath) throws IOException {
        if (filePath != null && !filePath.isBlank()) {
            return loadFromFile(filePath);
        }
        return loadFromDefaultResource();
    }
}
