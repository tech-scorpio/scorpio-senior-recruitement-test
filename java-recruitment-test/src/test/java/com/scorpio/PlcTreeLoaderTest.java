package com.scorpio;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.scorpio.schema.Category;
import com.scorpio.schema.DataType;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class PlcTreeLoaderTest {

    private final PlcTreeLoader loader = new PlcTreeLoader();

    @Test
    void loadFromDefaultResource_charge_arbre_depuis_classpath() throws IOException {
        Category root = loader.loadFromDefaultResource();
        assertNotNull(root);
        assertEquals("root", root.getName());
        assertTrue(root.getCategories().size() >= 1);
    }

    @Test
    void load_withNull_utilise_ressource_par_defaut() throws IOException {
        Category root = loader.load(null);
        assertNotNull(root);
        assertEquals("root", root.getName());
    }

    @Test
    void load_withEmptyString_utilise_ressource_par_defaut() throws IOException {
        Category root = loader.load("   ");
        assertNotNull(root);
        assertEquals("root", root.getName());
    }

    @Test
    void loadFromFile_charge_arbre_valide(@TempDir Path tempDir) throws IOException {
        String json = """
                {"id":1,"name":"root","measures":[],"categories":[{"id":2,"name":"A","measures":[{"id":10,"name":"M1","dataType":"Float"}],"categories":[]}]}
                """;
        Path file = tempDir.resolve("tree.json");
        Files.writeString(file, json);

        Category root = loader.loadFromFile(file.toString());
        assertNotNull(root);
        assertEquals(1, root.getId());
        assertEquals("root", root.getName());
        assertEquals(1, root.getCategories().size());
        Category a = root.getCategories().get(0);
        assertEquals("A", a.getName());
        assertEquals(1, a.getMeasures().size());
        assertEquals("M1", a.getMeasures().get(0).getName());
        assertEquals(DataType.FLOAT, a.getMeasures().get(0).getDataType());
    }

    @Test
    void loadFromFile_fichierInexistant_throwsIOException() {
        assertThrows(IOException.class, () ->
                loader.loadFromFile("/chemin/inexistant/fichier.json"));
    }

    @Test
    void loadFromFile_pathNull_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () ->
                loader.loadFromFile(null));
    }

    @Test
    void loadFromFile_pathVide_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () ->
                loader.loadFromFile(""));
        assertThrows(IllegalArgumentException.class, () ->
                loader.loadFromFile("   "));
    }

    @Test
    void loadFromFile_jsonInvalide_throwsIOException(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("invalid.json");
        Files.writeString(file, "{ invalid json }");
        assertThrows(IOException.class, () -> loader.loadFromFile(file.toString()));
    }
}
