package cli;

import cli.CommandLine.Command;

import java.util.concurrent.Callable;

@Command(
        name = "batchimporter",
        mixinStandardHelpOptions = true,
        version = "BatchImporter 4.0",
        description = "Utility tool for testing purposes",
        subcommands = {
                DbFeed.class
        }
)
class BatchImporter implements Callable<Integer> {

    @Override
    public Integer call() throws Exception {
        return 0;
    }

    public static void main(String... args) {
        int exitCode = new CommandLine(new BatchImporter()).execute(args);
        System.exit(exitCode);
    }
}