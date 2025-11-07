package ch.unibe;

import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MerkleTreeTest {

    @Test
    void createMerkleTree() {
        Path path = Paths.get("src/test/resources/tic-tac-toe-lib-1.0-SNAPSHOT.jar");
//        System.out.println(path.subpath(4,5));
        Map<Path, byte[]> map = Util.zipEntries(path);

        MerkleTree merkleTree = new MerkleTree(map);

        MerkleTree.Node node = merkleTree.createMerkleTree();

        Util.writeObjectAsJson(node, Paths.get("output/tic-tac-toe-lib-1.0-SNAPSHOT.json"));

        MerkleComparator.ComparisonResult comparisonResult = MerkleComparator.compare(node, node);
        System.out.println(comparisonResult);
    }
}