import java.io.*;
import java.net.*;
import java.util.Scanner;
public class MediaClient
{
    public static void main(String[] args)
    {
        int port = 5004;
        try (Scanner sc = new Scanner(System.in))
        {
            System.out.print("Enter server IP (127.0.0.1 for same PC): ");
            String serverIP = sc.nextLine().trim();
            System.out.print("Enter audio or video file path: ");
            File file = new File(sc.nextLine().trim());
            if (!file.isFile())
            {
                System.out.println("File not found.");
                return;
            }
            try (Socket socket = new Socket(serverIP, port);
                 DataOutputStream out = new DataOutputStream(socket.getOutputStream());
                 FileInputStream fileIn = new FileInputStream(file))
            {
                out.writeUTF(file.getName());
                out.writeLong(file.length());
                byte[] buffer = new byte[4096];
                int count;
                while ((count = fileIn.read(buffer)) != -1)
                    out.write(buffer, 0, count);
                out.flush();
                System.out.println("File sent successfully.");
                System.out.println("File name: " + file.getName());
                System.out.println("File size: " + file.length() + " bytes");
            }
        }
        catch (IOException e)
        {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
