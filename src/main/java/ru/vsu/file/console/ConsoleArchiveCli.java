package ru.vsu.file.console;

import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class ConsoleArchiveCli {
    private static final String PROMPT = "> ";

    private final CommandInvoker commandInvoker;

    public ConsoleArchiveCli(CommandInvoker commandInvoker) {
        this.commandInvoker = commandInvoker;
    }

    public void run(String... args) {
        printWelcome();

        try (Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)) {
            boolean endFlag = false;

            while (!endFlag && scanner.hasNextLine()) {
                System.out.print(PROMPT);

                String line = scanner.nextLine().trim();

                if (line.isEmpty()) {
                    continue;
                }

                if (isExit(line)) {
                    endFlag = true;
                    continue;
                }

                commandInvoker.invoke(line);
            }

            System.out.println("Завершение работы.");
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    private boolean isExit(String line) {
        return "exit".equalsIgnoreCase(line) || "quit".equalsIgnoreCase(line);
    }

    private void printWelcome() {
        System.out.println("Консольное хранилище архивов запущено.");
        commandInvoker.invoke("help");
    }
}
