package ch.unibe.cli;


import ch.unibe.MerkleComparator;
import ch.unibe.MerkleTree;
import ch.unibe.Util;
import picocli.CommandLine;

import java.nio.file.Path;
import java.util.concurrent.Callable;

/**
 * CLI command that compares two Merkle tree JSON files.
 * <p>
 * The comparison identifies files that were added, removed, or changed between
 * the two Merkle trees and prints the similarity percentage.
 * </p>
 *
 * <p>Example usage:</p>
 * <pre>
 *   java -jar code-dna.jar compare old.json new.json
 * </pre>
 */
@CommandLine.Command(name = "compare", description = "Compares two Merkle tree JSON files")
class CompareCommand implements Callable<Integer> {

    @CommandLine.Parameters(index = "0", description = "Old JSON file")
    private Path firstFile;

    @CommandLine.Parameters(index = "1", description = "New JSON file")
    private Path secondFile;

    @CommandLine.Option(names = {"-o", "--output"}, description = "Output JSON file", required = false)
    private Path outputFile;

    @Override
    public Integer call() {

        MerkleTree.Node oldTree = Util.readObjectFromJson(firstFile, MerkleTree.Node.class);
        MerkleTree.Node newTree = Util.readObjectFromJson(secondFile, MerkleTree.Node.class);

        MerkleComparator.ComparisonResult result = MerkleComparator.compare(oldTree, newTree);

        if (outputFile != null) {
            Util.writeObjectAsJson(result, outputFile);
        } else {

            System.out.printf("Similarity: %.2f%%%n", result.similarity());

            System.out.println("Added files:");
            result.added().forEach(f -> System.out.println("  + " + f));

            System.out.println("Removed files:");
            result.removed().forEach(f -> System.out.println("  - " + f));

            System.out.println("Changed files:");
            result.changed().forEach(f -> System.out.println("  * " + f));
        }
        return 0;
    }
}
