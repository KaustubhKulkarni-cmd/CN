import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Scanner;
public class DNSLookup
{
    public static void main(String[] args)
    {
        Scanner sc = new Scanner(System.in);
        System.out.println("DNS LOOKUP");
        System.out.println("1. IP Address to Hostname");
        System.out.println("2. Hostname to IP Address");
        System.out.print("Enter your choice: ");
        int choice = sc.nextInt();
        sc.nextLine();
        try
        {
            if (choice == 1)
            {
                System.out.print("Enter IP address: ");
                String ip = sc.nextLine().trim();
                InetAddress address = InetAddress.getByName(ip);
                System.out.println("Hostname: " + address.getHostName());
            }
            else if (choice == 2)
            {
                System.out.print("Enter hostname: ");
                String hostname = sc.nextLine().trim();
                InetAddress address = InetAddress.getByName(hostname);
                System.out.println("IP Address: " + address.getHostAddress());
            }
            else
                System.out.println("Invalid choice.");
        }
        catch (UnknownHostException e)
        {
            System.out.println("Unable to resolve the given address.");
        }
        sc.close();
    }
}
