package ru.vsu.file.console.command;

public class HelpCommand implements Command {
    @Override
    public String getName() {
        return "help";
    }

    @Override
    public void execute(String[] args) {
        System.out.println("Команды:");
        System.out.println("help");
        System.out.println("archives");
        System.out.println("archive get <archiveName>");
        System.out.println("archive create <archiveName> [filePath...]");
        System.out.println("archive rename <archiveName> <newArchiveName>");
        System.out.println("archive delete <archiveName>");
        System.out.println("file get <archiveName> <fileName>");
        System.out.println("file get-files <archiveName>");
        System.out.println("file add <archiveName> <filePath>");
        System.out.println("file add-many <archiveName> <filePath...>");
        System.out.println("file remove <archiveName> <fileName>");
        System.out.println("exit | quit");
    }
}
