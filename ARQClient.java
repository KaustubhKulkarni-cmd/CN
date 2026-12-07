import java.net.*;
import java.util.Scanner;

public class ARQClient {
    public static void main(String args[]) throws Exception {
        DatagramSocket socket = new DatagramSocket();
        // INCREASED TIMEOUT: Gives you 10 seconds to manually type the ACK in the server
        socket.setSoTimeout(10000);
//        InetAddress address = InetAddress.getByName("10.20.26.212");
        InetAddress address = InetAddress.getByName("127.0.0.1");
        Scanner scanner = new Scanner(System.in);

        System.out.println("Client ready.");

        while (true) {
            System.out.print("Enter a bit sequence (e.g., 1010101): ");
            String userInput = scanner.nextLine().trim();

            if (!userInput.matches("[01]+")) {
                System.out.println("Invalid input. Please enter only 0s and 1s.\n");
                continue;
            }

            for (int i = 0; i < userInput.length(); i++) {
                String currentBit = String.valueOf(userInput.charAt(i));
                byte[] sendData = currentBit.getBytes();
                DatagramPacket sendPacket = new DatagramPacket(sendData, sendData.length, address, 3333);

                boolean ackReceived = false;

                while (!ackReceived) {
                    socket.send(sendPacket);
                    System.out.println("Sent bit: " + currentBit);

                    try {
                        byte[] receiveData = new byte[1024];
                        DatagramPacket receivePacket = new DatagramPacket(receiveData, receiveData.length);

                        socket.receive(receivePacket);

                        String ackMessage = new String(receivePacket.getData()).trim();
                        int ackNum = Integer.parseInt(ackMessage.split(":")[1]);
                        int sentBit = Integer.parseInt(currentBit);

                        if (ackNum == (1 - sentBit)) {
                            System.out.println("Received " + ackMessage + ". Moving to next bit.\n");
                            ackReceived = true;
                        } else {
                            System.out.println("Duplicate/Wrong ACK. Ignoring...");
                        }

                    } catch (SocketTimeoutException e) {
                        System.out.println("Timeout! Resending bit " + currentBit + "...\n");
                    }
                }
            }
            System.out.println("--- Finished sending the entire sequence ---\n");
        }
    }
}