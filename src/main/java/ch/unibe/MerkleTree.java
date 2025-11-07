package ch.unibe;

import com.fasterxml.jackson.annotation.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.bouncycastle.util.encoders.Hex;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * Represents a Merkle Tree that can be constructed from a map of file paths to their byte content.
 * The tree is used to verify integrity and detect differences between sets of files.
 */
public class MerkleTree {
    private Map<Path, byte[]> map;

    /**
     * Constructs a MerkleTree from a map of file paths and byte contents.
     *
     * @param map map of file paths to their byte data
     */
    public MerkleTree(Map<Path, byte[]> map) {
        this.map = map;
    }

    /**
     * Builds the root {@link Node} of the Merkle tree.
     *
     * @return the root node of the Merkle tree
     */
    public Node createMerkleTree() {

        List<Path> list = map.keySet().stream().toList();
        List<Node> children = createMerkleTree(list, 0);
        String[] hashes = children.stream().map(x -> x.hash).toArray(String[]::new);
        Node node = new Node("root", true, hashesToHash(hashes), children);

        return node;
    }


    /**
     * Recursively constructs a list of {@link Node}s for the given paths at a specific depth.
     *
     * @param list  list of file paths
     * @param depth current depth in the directory hierarchy
     * @return list of {@link Node}s representing this level of the Merkle tree
     */
    public List<Node> createMerkleTree(List<Path> list, int depth) {


        Map<String, List<Path>> paths = new HashMap<>();
        for (Path path : list) {
            String key = path.subpath(depth, depth + 1).toString();
            paths.computeIfAbsent(key, x -> new ArrayList<>()).add(path);
        }

        List<Node> merkleTree = new ArrayList<>();
        for (Map.Entry<String, List<Path>> entry : paths.entrySet()) {
            Node node;
            if (entry.getValue().size() == 1 && entry.getValue().getFirst().getNameCount() == depth + 1) {
                boolean isDirectory = Files.isDirectory(entry.getValue().getFirst());
                assert map.get(entry.getValue().getFirst()) != null;
                String hash = hashesToHash(map.get(entry.getValue().getFirst()));
                node = new Node(entry.getValue().getFirst().getFileName().toString(), isDirectory, hash, null);
            } else {
                List<Node> children = createMerkleTree(entry.getValue(), depth + 1);
                String[] hashes = children.stream().map(x -> x.hash).toArray(String[]::new);
                node = new Node(entry.getKey(), true, hashesToHash(hashes), children);
            }
            merkleTree.add(node);
        }
        return merkleTree;
    }

    /**
     * Computes a SHA-256 hash of a given byte array and encodes it as a hex string.
     *
     * @param bytes byte data to hash
     * @return hex-encoded hash string
     */
    public static String hashesToHash(byte[] bytes) {
        MessageDigest digest;
        try {
            digest = MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
        byte[] hash = digest.digest(bytes);
        return new String(Hex.encode(hash), StandardCharsets.UTF_8);
    }

    /**
     * Combines multiple hash strings into a single hash using SHA-256.
     *
     * @param hashes array of hash strings
     * @return resulting combined hash as a hex string
     */
    public static String hashesToHash(String... hashes) {
        MessageDigest digest;
        try {
            digest = MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
        for (String b : hashes) {
//            System.out.println(b);
            byte[] bytes = Hex.decode(b);
            digest.update(bytes);
        }
        byte[] hash = digest.digest();
        return new String(Hex.encode(hash), StandardCharsets.UTF_8);
    }


    /**
     * Represents a node in the Merkle Tree.
     * Each node corresponds to a file or directory and contains a hash of its contents (or of its children's hashes).
     */
    @JsonPropertyOrder({"name", "hash", "directory", "children"})
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Getter
    @NoArgsConstructor
    public static class Node {
        @JsonProperty("name")
        private String filename;
        @JsonIgnore
        private byte[] data;
        @JsonProperty
        private String hash;
        @JsonProperty()
        private transient List<Node> children;
        @JsonProperty("directory")
        private boolean isDirectory;

        private Node(String filename, boolean isDirectory, String hash, List<Node> children) {
            this.filename = filename;
            this.hash = hash;
            this.children = children;
            this.isDirectory = isDirectory;
        }

        public Node(String filename, String hash) {
            this(filename, false, hash, null);
        }

    }
}
