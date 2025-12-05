package cli;

import cli.CommandLine.Command;
import cli.CommandLine.Option;
import net.datafaker.Faker;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;

import static java.nio.file.StandardOpenOption.APPEND;
import static java.nio.file.StandardOpenOption.WRITE;

@Command(
        name = "dbfeed",
        description = "Sub-command to feed database"
)
public class DbFeed implements Callable<Integer> {

    @Option(names = "-r", description = "number of rows")
    int numRows = 1_000_000;

    @Option(names = "-s", description = "chunk size")
    int chunkSize = 1000;

    @Option(names = "-f", description = "filename")
    String filename = "addresses.csv";

    Thread rt;

    Path path;

    @Override
    public Integer call() {

        Faker faker = new Faker();
        boolean running = true;
        int total = 0;

        startLoading();

        while (running) {
            createFile();

            List<String> addressList = new ArrayList<>();
            for (int i = 0; i < numRows; i++) {
                var fullAddress = new StringBuilder()
                        .append(total + 1)
                        .append(";")
                        .append(faker.address().streetName())
                        .append(", ")
                        .append(faker.address().streetAddressNumber())
                        .append(" - ")
                        .append(faker.address().cityName())
                        .toString();
                addressList.add(fullAddress);
                total++;
                if (addressList.size() >= chunkSize || total == numRows) {
                    writeLineChunk(addressList);
                    addressList.clear();
                }
            }

            rt.interrupt();
            running = false;
        }
        return 23;
    }

    private void writeLineChunk(List<String> addressList) {
        try {
            Files.write(path, addressList, WRITE, APPEND);
        } catch (IOException e) {
            throw new UncheckedIOException(e.getMessage(), e);
        }
    }

    private void createFile() throws UncheckedIOException {
        path = Paths.get(filename);
        try {
            Files.deleteIfExists(path);
            Files.createFile(path);
        } catch (IOException e) {
            throw new UncheckedIOException(e.getMessage(), e);
        }
    }

    private void startLoading() {
        rt = new Thread(() -> {
            int counter = 0;
            final String clean = "\r                \r";
            final String loading = "Loading.";
            System.out.print(loading);
            for (; ; ) {
                try {
                    if (counter < 8) {
                        System.out.print(".");
                        System.out.flush();
                        counter++;
                        Thread.sleep(500);
                    } else {
                        counter = 0;
                        System.out.print(clean);
                        System.out.print(loading);
                        System.out.flush();
                    }
                } catch (InterruptedException ignored) {
                }
            }
        });
        rt.setDaemon(true);
        rt.start();
    }
}
