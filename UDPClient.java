
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class UDPClient {
    public static void main(String[] args) {
        String host = args.length > 0 ? args[0] : "127.0.0.1";
        int port = 5001;

        try (DatagramSocket socket = new DatagramSocket()) {
            InetAddress serverAddress = InetAddress.getByName(host);

            // Register with the server.
            sendMessage(socket, serverAddress, port, "[JOIN]");

            System.out.println("Connected to UDP chat.");
            System.out.println("Type /quit to exit.");

            // Thread for receiving messages.
            Thread receiver = new Thread(() -> {
                byte[] buffer = new byte[4096];

                try {
                    while (!socket.isClosed()) {
                        DatagramPacket packet =
                                new DatagramPacket(
                                        buffer, buffer.length
                                );

                        socket.receive(packet);

                        String message = new String(
                                packet.getData(),
                                packet.getOffset(),
                                packet.getLength(),
                                StandardCharsets.UTF_8
                        );

                        System.out.println("\n" + message);
                    }
                } catch (SocketException e) {
                    // Socket closed during client shutdown.
                } catch (IOException e) {
                    System.out.println("Receive error.");
                }
            });

            receiver.setDaemon(true);
            receiver.start();

            // Main thread sends messages.
            BufferedReader keyboard = new BufferedReader(
                    new InputStreamReader(System.in)
            );

            String message;
            while ((message = keyboard.readLine()) != null) {
                if (message.equalsIgnoreCase("/quit")) {
                    break;
                }

                sendMessage(socket, serverAddress, port, message);
            }

        } catch (Exception e) {
            System.out.println("Client error: " + e.getMessage());
        }
    }

    private static void sendMessage(
            DatagramSocket socket,
            InetAddress address,
            int port,
            String message) throws IOException {

        byte[] data = message.getBytes(StandardCharsets.UTF_8);

        DatagramPacket packet = new DatagramPacket(
                data, data.length, address, port
        );

        socket.send(packet);
    }
}
