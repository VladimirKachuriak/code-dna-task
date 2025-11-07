package ch.unibe.cli;

import picocli.CommandLine;

/**
 * Root command entry point for the CLI tool.
 * <p>
 * This command provides access to subcommands such as:
 * <ul>
 *   <li>{@code build} — build a Merkle tree from a JAR or ZIP</li>
 *   <li>{@code compare} — compare two Merkle tree JSON files</li>
 * </ul>
 * </p>
 *
 * <p>Example usage:</p>
 * <pre>
 *   java -jar code-dna.jar build myfile.jar -o tree.json
 *   java -jar code-dna.jar compare old.json new.json
 * </pre>
 */
@CommandLine.Command(
        version = "1.0",
        mixinStandardHelpOptions = true,
        subcommands = {
                BuildCommand.class,
                CompareCommand.class,
        })
public class RootCli {
}
