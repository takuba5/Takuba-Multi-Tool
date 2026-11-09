package pl.takuba.modules.osint;

import pl.takuba.modules.osint.tools.DnsLookup;
import pl.takuba.modules.osint.tools.PeopleUsernameLookup;
import pl.takuba.modules.osint.tools.RdapLookup;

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
                    "[3] DNS Lookup\n" +
                    "[4] IP Analysis\n" +
                    "[5] RDAP Lookup\n"+
                    "[6] People Username Lookup\n"+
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
                System.out.println("DNS Lookup selected");
                DnsLookup dnsLookup = new DnsLookup();
                dnsLookup.run();
                return true;

            case "4":
                System.out.println("IP Analysis selected ");
                return true;

            case "5":
                System.out.println("RDAP Lookup selected");
                RdapLookup rdapLookup = new RdapLookup();
                rdapLookup.run();
                return true;
            case "6":
                System.out.println("People Username Lookup selected");
                PeopleUsernameLookup lookup = new PeopleUsernameLookup();
                lookup.run();

            case "back":
                System.out.println("Back");

                return false;

            default:
                System.out.println("Invalid option");
                return true;


        }
        }


    }

