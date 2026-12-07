import java.net.*;
import java.util.Scanner;

public class ARQServer {
    public static void main(String args[]) throws Exception {
        DatagramSocket socket = new DatagramSocket(3333);
        int expectedSeq = -1;
        Scanner scanner = new Scanner(System.in);

        System.out.println("Receiver waiting on port 3333...\n");

        while (true) {
            byte[] receiveData = new byte[1024];
            DatagramPacket receivePacket = new DatagramPacket(receiveData, receiveData.length);
            socket.receive(receivePacket); // Waits for the bit to arrive

            String message = new String(receivePacket.getData()).trim();
            int receivedSeq = Integer.parseInt(message);

            if (expectedSeq == -1) {
                expectedSeq = receivedSeq;
            }

            System.out.println("------------------------------------------------");
            if (receivedSeq == expectedSeq) {
                System.out.println("Sequence bit received: " + receivedSeq);
                expectedSeq = 1 - expectedSeq;
            } else {
                System.out.println("Duplicate bit " + receivedSeq + " received. Discarding.");
            }

            // MANUAL INPUT LOGIC UPDATED HERE
            System.out.print("Type 'yes' to acknowledge, or 'no' to drop the packet: ");
            String userInput = scanner.nextLine().trim();

            if (userInput.equalsIgnoreCase("yes")) {
                String ackMessage = "ACK:" + expectedSeq;
                byte[] sendData = ackMessage.getBytes();
                DatagramPacket sendPacket = new DatagramPacket(
                        sendData, sendData.length, receivePacket.getAddress(), receivePacket.getPort());

                socket.send(sendPacket);
                System.out.println("Sent " + ackMessage + "\n");
            } else {
                System.out.println("[SIMULATED LOSS] ACK dropped. Waiting for client timeout...\n");
            }
        }
    }
}