package ch.unibe;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * Utility class providing helper methods for working with ZIP files
 * and JSON serialization/deserialization of {@link MerkleTree.Node}.
 */
public class Util {

    /**
     * Extracts all file entries (excluding directories) from a ZIP archive into a map.
     *
     * @param path path to the ZIP archive
     * @return a map where keys are relative paths of entries inside the ZIP file,
     * and values are the corresponding byte contents
     * @throws RuntimeException if reading the ZIP file fails
     */
    public static Map<Path, byte[]> zipEntries(Path path) {
        Map<Path, byte[]> map = new HashMap<>();

        try (ZipFile zipFile = new ZipFile(path.toFile())) {
            Enumeration<? extends ZipEntry> entries = zipFile.entries();
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                // Check if entry is a directory
                if (!entry.isDirectory()) {
                    try (InputStream inputStream = zipFile.getInputStream(entry)) {
                        map.put(Paths.get(entry.getName()), inputStream.readAllBytes());
                    }
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return map;
    }

    /**
     * Writes a {@link MerkleTree.Node} structure to a JSON file.
     *
     * @param object the object to serialize
     * @param path       the path where the JSON file will be written
     * @throws RuntimeException if writing the file fails
     */
    public static<T> void writeObjectAsJson(T object, Path path) {
        try {
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        ObjectMapper objectMapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
        try {
            objectMapper.writeValue(path.toFile(), object);
        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }

    /**
     * Converts a object into a formatted JSON string.
     *
     * @param object the Merkle tree node to serialize
     * @return the JSON representation of the node
     * @throws RuntimeException if serialization fails
     */
    public static<T> String getJsonFromObject(T object) {
        ObjectMapper objectMapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
        String json = null;
        try {
            json = objectMapper.writeValueAsString(object);
        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
        return json;
    }

    /**
     * Reads a {@link MerkleTree.Node} structure from a JSON file.
     *
     * @param path the path to the JSON file
     * @return deserialized {@link MerkleTree.Node} instance
     * @throws RuntimeException if reading or parsing the file fails
     */
    public static<T> T readObjectFromJson(Path path, Class<T> clazz) {
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            return objectMapper.readValue(path.toFile(), clazz);
        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }
}
