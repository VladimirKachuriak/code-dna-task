package ch.unibe;

import org.junit.jupiter.api.Test;

import java.nio.file.Paths;

class MerkleComparatorTest {

    @Test
    void compare() {
        MerkleTree.Node node1 = Util.readObjectFromJson(Paths.get("src/test/resources/file_1.json"), MerkleTree.Node.class);
        MerkleTree.Node node2 = Util.readObjectFromJson(Paths.get("src/test/resources/file_2.json"), MerkleTree.Node.class);
        MerkleComparator.ComparisonResult result = MerkleComparator.compare(node1, node2);
        Util.writeObjectAsJson(result, Paths.get("output/result.json"));

    }
}