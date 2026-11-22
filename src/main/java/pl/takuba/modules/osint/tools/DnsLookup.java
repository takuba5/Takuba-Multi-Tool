package pl.takuba.modules.osint.tools;


import pl.takuba.modules.osint.OsintTool;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.UnknownHostException;


import org.xbill.DNS.*;
import org.xbill.DNS.Record;

public class DnsLookup implements OsintTool{
    private StringBuilder result = new StringBuilder();




   /* public void run() {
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
    }*/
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
                //System.out.println("[ REVERSE DNS ]");
                result.append("[ REVERSE DNS ]");
               // System.out.println("IP: " + resolvedIP);
                result.append("IP: ").append(resolvedIP);
                //System.out.println("No PTR record found.");
                result.append("No PTR record found.");
                return;
            }

            //System.out.println("\n[ REVERSE DNS ]");
            result.append("\n[ REVERSE DNS ]\n");
            //System.out.println("IP: " + resolvedIP);
            result.append("IP: ").append(resolvedIP).append("\n");
            //System.out.println("Hostname: " + hostname);
            result.append("Hostname: ").append(hostname).append("\n");

        } catch (UnknownHostException e) {
            result.append("Reverse DNS lookup failed: ")
                    .append(e.getMessage())
                    .append("\n");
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
        //System.out.println("[ IP ADRESSES ]");
        result.append("[ IP ADRESSES ]\n");
        for(InetAddress address : addresses){
            if(address.getAddress().length == 4){
                //System.out.println("IPv4: " + address.getHostAddress());
                result.append("IPv4: ").append(address.getHostAddress()).append("\n");
            } else if (address.getAddress().length == 16) {
                //System.out.println("IPv6: " + address.getHostAddress());
                result.append("IPv6: ").append(address.getHostAddress()).append("\n");
            }


        }
    }
    private void lookupMX(String domain){

        try {
            Lookup lookup = new Lookup(domain, Type.MX);
            Record[] records = lookup.run();
            if(lookup.getResult()==Lookup.SUCCESSFUL){
                if(records!=null){
                   // System.out.println("\n\n[ MX RECORDS ] ");
                    result.append("\n\n[ MX RECORDS ]\n ");

                    for(Record record:records){
                        if(record instanceof MXRecord mx){
                            int priority = mx.getPriority();
                            String target = mx.getTarget().toString();
                           // System.out.println("Priority: " + priority + " | Mail server: " + target);
                            result.append("Priority: " + priority + " | Mail server: " + target).append("\n");
                        }
                    }

                }

            }
        } catch (TextParseException e) {
            result.append("Invalid DNS query: ")
                    .append(e.getMessage())
                    .append("\n");
        }

    }
    private void lookupNS(String domain){


        try {
            Lookup lookup = new Lookup(domain, Type.NS);
            Record[] records = lookup.run();
            if(lookup.getResult()==Lookup.SUCCESSFUL){
                if(records!=null){
                    //System.out.println("\n\n[ NS RECORDS ]");
                    result.append("\n\n[ NS RECORDS ]");
                    for(Record record:records){
                        if(record instanceof NSRecord ns){
                            String target = ns.getTarget().toString();
                            //System.out.println("Name server: " + target);
                            result.append("Name server: ").append(target).append("\n");
                        }


                     }
                }

            }
        } catch (TextParseException e) {
            result.append("Invalid DNS query: ")
                    .append(e.getMessage())
                    .append("\n");
        }

    }

    @Override
    public String getName() {
        return "DNS Lookup";
    }

    @Override
    public String getDescription() {
        return "Resolve domains and retrieve DNS records.";
    }

    @Override
    public String getInputLabel() {
        return "Enter domain or IP address:";
    }

    @Override
    public String execute(String input) {
        result.setLength(0);

        if (input == null || input.trim().isEmpty()) {
            return "Error: Input cannot be empty.";
        }

        input = input.trim();
        if (isIPAddress(input)) {
            result.append("Detected IP address.\n");
            lookupReverseDNS(input);

        } else if (isValidDomain(input)) {
            result.append("Detected domain.\n");
            try {
                InetAddress[] addresses = InetAddress.getAllByName(input);
                displayResults(addresses);

            } catch (UnknownHostException e) {
                result.append("Could not resolve domain: ").append(input).append("\n");
            }
            lookupMX(input);
            lookupNS(input);

        } else {
            result.append("Invalid domain or IP address!\n");
        }
        return result.toString();
    }
}