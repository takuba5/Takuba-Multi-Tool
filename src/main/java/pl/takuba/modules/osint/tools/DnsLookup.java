package pl.takuba.modules.osint.tools;

import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.UnknownHostException;

import java.util.Scanner;
import org.xbill.DNS.*;
import org.xbill.DNS.Record;

public class DnsLookup {
    private final Scanner scanner = new Scanner(System.in);



    public void run() {
        System.out.print("Enter domain or IP: ");
        String input = scanner.nextLine().trim();

        if (isIPAddress(input)) {
            System.out.println("Detected IP address.");
           lookupReverseDNS(input);

        } else if (isValidDomain(input)) {
            System.out.println("Detected domain.");

            try {
                InetAddress[] addresses = InetAddress.getAllByName(input);
                displayResults(addresses);
            } catch (UnknownHostException e) {
                System.err.println("Could not resolve domain: " + input);
            }

            lookupMX(input);
            lookupNS(input);

        } else {
            System.err.println("Invalid domain or IP address!");
        }
    }
    private boolean isIPAddress(String input) {

        if (input.contains(":")) {
            try {
                return InetAddress.getByName(input) instanceof Inet6Address;
            } catch (UnknownHostException e) {
                return false;
            }
        }
        String[] parts = input.split("\\.", -1);

        if (parts.length != 4) {
            return false;
        }

        for (String part : parts) {
            if (!part.matches("\\d{1,3}")) {
                return false;
            }
            if (part.length() > 1 && part.startsWith("0")) {
                return false;
            }
            int number = Integer.parseInt(part);

            if (number > 255) {
                return false;
            }
        }

        return true;
    }
    private void lookupReverseDNS(String ip) {
        try {
            InetAddress address = InetAddress.getByName(ip);

            String hostname = address.getCanonicalHostName();
            String resolvedIP = address.getHostAddress();

            if (hostname.equalsIgnoreCase(resolvedIP)) {
                System.out.println("[ REVERSE DNS ]");
                System.out.println("IP: " + resolvedIP);
                System.out.println("No PTR record found.");
                return;
            }

            System.out.println("\n[ REVERSE DNS ]");
            System.out.println("IP: " + resolvedIP);
            System.out.println("Hostname: " + hostname);

        } catch (UnknownHostException e) {
            System.err.println("Reverse DNS lookup failed: " + e.getMessage());
        }
    }
    private boolean isValidDomain(String domain){

        if(domain.isEmpty()){
            return false;
        }
        return domain.matches(
                "^(?=.{1,253}$)([a-zA-Z0-9]+([a-zA-Z0-9-]*[a-zA-Z0-9])?\\.)+[a-zA-Z]{2,63}$"
        );
    }
    private void displayResults(InetAddress[] addresses){
        System.out.println("[ IP ADRESSES ]");
        for(InetAddress address : addresses){
            if(address.getAddress().length == 4){
                System.out.println("IPv4: " + address.getHostAddress());
            } else if (address.getAddress().length == 16) {
                System.out.println("IPv6: " + address.getHostAddress());
            }


        }
    }
    private void lookupMX(String domain){

        try {
            Lookup lookup = new Lookup(domain, Type.MX);
            Record[] records = lookup.run();
            if(lookup.getResult()==Lookup.SUCCESSFUL){
                if(records!=null){
                    System.out.println("\n\n[ MX RECORDS ] ");

                    for(Record record:records){
                        if(record instanceof MXRecord mx){
                            int priority = mx.getPriority();
                            String target = mx.getTarget().toString();
                            System.out.println("Priority: " + priority + " | Mail server: " + target);

                        }
                    }

                }

            }
        } catch (TextParseException e) {
            System.err.println("Invalid DNS query: " + e.getMessage());
        }

    }
    private void lookupNS(String domain){


        try {
            Lookup lookup = new Lookup(domain, Type.NS);
            Record[] records = lookup.run();
            if(lookup.getResult()==Lookup.SUCCESSFUL){
                if(records!=null){
                    System.out.println("\n\n[ NS RECORDS ]");
                    for(Record record:records){
                        if(record instanceof NSRecord ns){
                            String target = ns.getTarget().toString();
                            System.out.println("Name server: " + target);
                        }


                     }
                }

            }
        } catch (TextParseException e) {
            System.err.println("Invalid DNS query: " + e.getMessage());
        }

    }
}