package com.logsense.cli;

import com.logsense.application.LogAnalysisService;
import com.logsense.domain.LogFormat;
import com.logsense.infrastructure.SQLiteAnalysisRepository;
import com.logsense.infrastructure.SQLiteDatabase;
import com.logsense.parser.ParserFactory;
import com.logsense.parser.PlainTextLogParser;
import com.logsense.parser.SalesforceLogParser;
import com.logsense.reporting.ConsoleReport;

import java.nio.file.Path;
import java.sql.SQLException;
import java.util.Scanner;

public final class Main {
    private final LogAnalysisService analysisService;
    private final ConsoleReport report;
    private final Scanner scanner;

    private Main() throws Exception {
        SQLiteDatabase database = new SQLiteDatabase(Path.of("data", "logsense.db"));
        var repository = new SQLiteAnalysisRepository(database);
        var parserFactory = new ParserFactory(
                new SalesforceLogParser(),
                new PlainTextLogParser()
        );
        this.analysisService = new LogAnalysisService(parserFactory, repository);
        this.report = new ConsoleReport();
        this.scanner = new Scanner(System.in);
    }

    public static void main(String[] args) {
        try {
            Main application = new Main();
            if (args.length > 0) {
                application.runCommand(args);
            } else {
                application.runInteractive();
            }
        } catch (Exception exception) {
            System.err.println("LogSense could not start: " + exception.getMessage());
            System.exit(1);
        }
    }

    private void runCommand(String[] args) throws Exception {
        if ("--help".equals(args[0]) || "help".equals(args[0])) {
            printUsage();
            return;
        }
        if (!"analyze".equals(args[0]) || args.length < 2) {
            printUsage();
            return;
        }

        Path file = Path.of(args[1]);
        LogFormat format = parseFormat(args);
        analyze(file, format);
    }

    private void runInteractive() {
        System.out.println("==============================================");
        System.out.println("              LOGSENSE v1.0");
        System.out.println("       UNIVERSAL LOG INTELLIGENCE TOOL");
        System.out.println("==============================================");

        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("1. Analyze a log file");
            System.out.println("0. Exit");
            System.out.print("Select an option: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> promptForFile();
                case "0" -> running = false;
                default -> System.out.println("Invalid option. Please try again.");
            }
        }
        System.out.println("Goodbye.");
    }

    private void promptForFile() {
        System.out.print("Enter log file path: ");
        Path file = Path.of(scanner.nextLine().trim());
        System.out.print("Format (auto/salesforce/text) [auto]: ");
        String input = scanner.nextLine().trim();
        LogFormat format = input.isBlank() ? LogFormat.AUTO : parseFormatName(input);
        analyze(file, format);
    }

    private void analyze(Path file, LogFormat format) {
        try {
            report.print(analysisService.analyze(file, format));
        } catch (Exception exception) {
            System.err.println("Analysis failed: " + exception.getMessage());
        }
    }

    private LogFormat parseFormat(String[] args) {
        for (int index = 2; index < args.length - 1; index++) {
            if ("--format".equals(args[index])) {
                return parseFormatName(args[index + 1]);
            }
        }
        return LogFormat.AUTO;
    }

    private LogFormat parseFormatName(String value) {
        return switch (value.toLowerCase()) {
            case "auto" -> LogFormat.AUTO;
            case "salesforce" -> LogFormat.SALESFORCE;
            case "text" -> LogFormat.PLAIN_TEXT;
            default -> throw new IllegalArgumentException("Unsupported format: " + value);
        };
    }

    private void printUsage() {
        System.out.println("""
                LogSense v1.0
                Usage:
                  java -jar logsense.jar
                  java -jar logsense.jar analyze <file> [--format auto|salesforce|text]
                """);
    }
}
