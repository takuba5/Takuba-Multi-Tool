package pl.takuba.modules.networking.tools;

import pl.takuba.modules.networking.NetworkingTool;
import java.net.*;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;

public class LocalNetworkInfo implements NetworkingTool {


    @Override
    public String getName() {
        return "Local network info";
    }

    @Override
    public String getDescription() {
        return "Displays information about local network interfaces, including IP addresses, MAC addresses and interface status.";
    }

    @Override
    public String getInputLabel() {
        return "No input required. Click Run to continue.";
    }

    @Override
    public String execute(String input) {
        StringBuilder result = new StringBuilder();
        result.append("=== HOST INFO ===\n");
        try {
            InetAddress localHost = InetAddress.getLocalHost();
            result.append("Hostname: ").append(localHost.getHostName()).append("\n");
            result.append("Primary IP: ").append(localHost.getHostAddress()).append("\n\n");

        } catch (UnknownHostException e) {
            result.append("Hostname: Unknown\n");
            result.append("Primary IP: Unknown\n\n");
        }

        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            if(interfaces==null){
               result.append("No interfaces available");
            }else {
                while (interfaces.hasMoreElements()){
                    NetworkInterface inter = interfaces.nextElement();
                    if(!inter.isUp()){
                        continue;
                    }
                    result.append("Interface name: ").append(inter.getName()).append("\n");
                    result.append("Display name: ").append(inter.getDisplayName()).append("\n");
                    result.append("Interface status: ").append(inter.isUp()? "UP":"DOWN").append("\n");
                    result.append("MAC Address: ").append(formatMacAddress(inter.getHardwareAddress())).append("\n");

                    List<String> ipv4Addresses = new ArrayList<>();
                    List<String > ipv6Addresses = new ArrayList<>();
                    List<String > subnetInfo = new ArrayList<>();

                    for(InterfaceAddress interfaceAddress: inter.getInterfaceAddresses()){
                        InetAddress inetAddress = interfaceAddress.getAddress();
                        int prefix = interfaceAddress.getNetworkPrefixLength();

                        if(inetAddress instanceof Inet4Address){
                            ipv4Addresses.add(inetAddress.getHostAddress());
                            subnetInfo.add("/" + prefix + " (" + prefixToSubnetMask(prefix)+")");
                        }else if(inetAddress instanceof Inet6Address){
                            ipv6Addresses.add(inetAddress.getHostAddress() + " (" + prefix + " )");
                        }
                    }

                    if(!ipv4Addresses.isEmpty()){
                        result.append("IPv4: ").append(ipv4Addresses).append("\n");
                    }
                    if(!ipv6Addresses.isEmpty()){
                        result.append("IPv6: ").append(ipv6Addresses).append("\n");
                    }

                    if(!subnetInfo.isEmpty()){
                        result.append("Subnet prefix and mask: ").append(subnetInfo).append("\n");
                    }




                }
            }






        } catch (SocketException e) {
            return "Error retrieving network information: " + e.getMessage();
        }


        return result.toString();
    }
    private String formatMacAddress(byte[] mac) {
        if (mac == null || mac.length == 0) {
            return "N/A";
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < mac.length; i++) {
            sb.append(String.format("%02X", mac[i]));
            if (i < mac.length - 1) {
                sb.append(":");
            }
        }
        return sb.toString();
    }
    private String prefixToSubnetMask(int prefixLength) {
        if (prefixLength < 0 || prefixLength > 32) {
            return "N/A";
        }
        int mask = prefixLength == 0 ? 0 : (0xFFFFFFFF << (32 - prefixLength));
        return String.format("%d.%d.%d.%d",
                (mask >>> 24) & 0xFF,
                (mask >>> 16) & 0xFF,
                (mask >>> 8) & 0xFF,
                mask & 0xFF);
    }
}