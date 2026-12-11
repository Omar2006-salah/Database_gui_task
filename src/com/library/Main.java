package com.library;

import com.library.service.LibraryService;
import com.library.ui.ConsoleUI;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        boolean debug = Boolean.getBoolean("debug")
                || "true".equalsIgnoreCase(System.getenv("DEBUG"));
        try (Scanner scanner = new Scanner(System.in)) {
            LibraryService service = new LibraryService();
            ConsoleUI ui = new ConsoleUI(service, scanner, debug);
            ui.run();
        } catch (Throwable t) {
            System.out.println("Unexpected error, please try again.");
            if (debug) {
                t.printStackTrace(System.err);
            }
        }
    }
}
