package ch.unibe.cli;

import ch.unibe.MerkleTree;
import ch.unibe.Util;
import picocli.CommandLine;

import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.Callable;

/**
 * CLI command that builds a Merkle tree from a given JAR or ZIP file.
 * <p>
 * This command extracts all entries from the provided archive file and constructs
 * a Merkle tree that represents the directory and file structure using SHA-256 hashes.
 * The resulting Merkle tree can be printed to the console or written to a JSON file.
 * </p>
 *
 * <p>Example usage:</p>
 * <pre>
 *   java -jar code-dna.jar build myfile.jar -o tree.json
 * </pre>
 */
@CommandLine.Command(name = "build", description = "Builds Merkle tree from JAR/ZIP file")
class BuildCommand implements Callable<Integer> {

    @CommandLine.Parameters(index = "0", description = "The path to the corresponding JAR/ZIP file")
    private Path path;

    @CommandLine.Option(names = {"-o", "--output"}, description = "Output JSON file", required = false)
    private Path outputFile;

    @Override
    public Integer call() throws Exception {
        System.out.println("Building Merkle tree for: " + path);

        Map<Path, byte[]> map = Util.zipEntries(path);

        MerkleTree treeBuilder = new MerkleTree(map);
        MerkleTree.Node root = treeBuilder.createMerkleTree();

        if (outputFile != null) {
            Util.writeObjectAsJson(root, outputFile);
            System.out.println("Merkle tree saved to: " + outputFile);
        }else {
            System.out.println(Util.getJsonFromObject(root));
        }

        return 0;
    }
}