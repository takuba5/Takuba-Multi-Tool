package pl.takuba.modules.osint;

import java.util.Scanner;

public class OsintMenu {
    private final Scanner scanner = new Scanner(System.in);


    public void menu() {
        System.out.println("==============================");
        System.out.println("          OSINT MODULE        ");
        System.out.println("==============================");

        boolean running = true;
        while (running){
            running = choice();
        }


    }
    private boolean choice(){
            System.out.println("[1] Username Lookup\n" +
                    "[2] Email Analysis\n" +
                    "[3] Domain Analysis\n" +
                    "[4] IP Analysis\n" +
                    "[back] Back to main menu");


        String choice;
        choice = scanner.nextLine().trim().toLowerCase();
        switch (choice){
            case "1":
                System.out.println(" Username Lookup selected");
                return true;
            case "2":
                System.out.println("Email Analysis selected");
                return true;

            case "3":
                System.out.println("Domain Analysis selected");
                return true;

            case "4":
                System.out.println("IP Analysis");
                return true;

            case "back":
                System.out.println("Back");

                return false;

            default:
                System.out.println("Invalid option");
                return true;


        }
        }


    }

