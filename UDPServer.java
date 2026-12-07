
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class UDPServer {
    private static final int PORT = 5001;

    private static final Set<SocketAddress> clients =
            ConcurrentHashMap.newKeySet();

    public static void main(String[] args) {
        System.out.println("UDP Chat Server on port " + PORT);

        try (DatagramSocket server = new DatagramSocket(PORT)) {
            byte[] buffer = new byte[4096];

            while (true) {
                DatagramPacket packet =
                        new DatagramPacket(buffer, buffer.length);

                server.receive(packet);

                SocketAddress sender = packet.getSocketAddress();
                String message = new String(
                        packet.getData(),
                        packet.getOffset(),
                        packet.getLength(),
                        StandardCharsets.UTF_8
                );

                // Register each client address.
                clients.add(sender);

                System.out.println(sender + ": " + message);

                // Forward the message to all other clients.
                byte[] data = message.getBytes(
                        StandardCharsets.UTF_8
                );

                for (SocketAddress address : clients) {
                    if (!address.equals(sender)) {
                        DatagramPacket outgoing =
                                new DatagramPacket(
                                        data, data.length, address
                                );

                        try {
                            server.send(outgoing);
                        } catch (Exception e) {
                            System.out.println(
                                    "Send failed: " + e.getMessage()
                            );
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }
}
