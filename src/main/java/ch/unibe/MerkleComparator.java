package ch.unibe;


import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Compares two {@link MerkleTree.Node} structures and determines differences
 * between them in terms of added, removed, changed, and identical files.
 */
public class MerkleComparator {

    /**
     * Compares two Merkle trees and produces a {@link ComparisonResult}.
     *
     * @param firstTree  the root node of the "old" Merkle tree
     * @param secondTree the root node of the "new" Merkle tree
     * @return a {@link ComparisonResult} describing the differences
     */
    public static ComparisonResult compare(MerkleTree.Node firstTree, MerkleTree.Node secondTree) {
        Map<String, String> oldHashes = flatten(firstTree);
        Map<String, String> newHashes = flatten(secondTree);

        Set<String> allPaths = new HashSet<>();
        allPaths.addAll(oldHashes.keySet());
        allPaths.addAll(newHashes.keySet());

        List<String> added = new ArrayList<>();
        List<String> removed = new ArrayList<>();
        List<String> changed = new ArrayList<>();
        List<String> same = new ArrayList<>();

        for (String path : allPaths) {
            String oldHash = oldHashes.get(path);
            String newHash = newHashes.get(path);
            if (oldHash == null) added.add(path);
            else if (newHash == null) removed.add(path);
            else if (!oldHash.equals(newHash)) changed.add(path);
            else same.add(path);
        }

        double similarity = same.size() * 100.0 / allPaths.size();
        return new ComparisonResult(similarity, added, removed, changed, same);
    }

    /**
     * Flattens a Merkle tree into a map from path strings to hash values.
     *
     * @param node root node of the tree
     * @return map of relative file paths to their hashes
     */
    private static Map<String, String> flatten(MerkleTree.Node node) {
        Map<String, String> map = new HashMap<>();
        flatten(node, "", map);
        return map;
    }

    /**
     * Recursively walks the Merkle tree and fills a map with file paths and hashes.
     *
     * @param node   current node
     * @param prefix accumulated path prefix
     * @param map    result map to populate
     */
    private static void flatten(MerkleTree.Node node, String prefix, Map<String, String> map) {
        String path = prefix.isEmpty() ? node.getFilename() : prefix + "/" + node.getFilename();
        if (!node.isDirectory() && node.getHash() != null)
            map.put(path, node.getHash());
        if (node.getChildren() != null)
            for (MerkleTree.Node child : node.getChildren())
                flatten(child, path, map);
    }

    /**
     * Holds the results of comparing two Merkle trees.
     *
     * @param similarity percentage of identical nodes between trees
     * @param added      list of added file paths
     * @param removed    list of removed file paths
     * @param changed    list of modified file paths
     * @param same       list of identical file paths
     */
    @JsonPropertyOrder({"similarity", "added", "removed", "changed", "same"})
    public record ComparisonResult(
            double similarity,
            List<String> added,
            List<String> removed,
            List<String> changed,
            List<String> same
    ) {
    }
}

