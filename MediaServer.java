import java.io.*;
import java.net.*;
public class MediaServer
{
    public static void main(String[] args)
    {
        int port = 5004;
        try (ServerSocket server = new ServerSocket(port))
        {
            System.out.println("Media server started on port " + port + ".");
            System.out.println("Waiting for client...");
            try (Socket socket = server.accept();
                 DataInputStream in = new DataInputStream(socket.getInputStream()))
            {
                String fileName = new File(in.readUTF()).getName();
                long fileSize = in.readLong();
                File outputFile = new File("received_" + fileName);
                try (FileOutputStream fileOut = new FileOutputStream(outputFile))
                {
                    byte[] buffer = new byte[4096];
                    long totalReceived = 0;
                    while (totalReceived < fileSize)
                    {
                        int count = in.read(buffer, 0, (int)Math.min(buffer.length, fileSize - totalReceived));
                        if (count == -1)
                            throw new EOFException("Connection ended before the full file arrived.");
                        fileOut.write(buffer, 0, count);
                        totalReceived += count;
                    }
                    System.out.println("File received successfully.");
                    System.out.println("File name: " + fileName);
                    System.out.println("File size: " + totalReceived + " bytes");
                    System.out.println("Saved as: " + outputFile.getAbsolutePath());
                }
            }
        }
        catch (IOException e)
        {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
