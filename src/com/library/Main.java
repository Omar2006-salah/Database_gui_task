package com.library;
import com.library.service.LibraryService;
import com.library.ui.ConsoleUI;
import java.util.Scanner;

public class Main
{
    public static final boolean DEBUG = false;
    public static void main(String[] args)
    {
        try(Scanner scanner = new Scanner(System.in))
        {
            LibraryService service = new LibraryService();
            ConsoleUI ui = new ConsoleUI(service, scanner, DEBUG);
            ui.run();
        }
        catch(Throwable t)
        {
            System.out.println("Unexpected error, please try again.");
            if(DEBUG)
            {
                t.printStackTrace(System.err);
            }
        }
    }
}
