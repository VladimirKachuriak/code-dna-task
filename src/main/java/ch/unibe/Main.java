package ch.unibe;

import ch.unibe.cli.RootCli;
import picocli.CommandLine;

public class Main {
    public static void main(String[] args) {
        CommandLine commandLine = new CommandLine(new RootCli());
        commandLine.execute(args);
    }
}