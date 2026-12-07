import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class UDPFileSender {

    static final int PORT = 4444;
    static final int DATA_SIZE = 1024;
    static final int TIMEOUT = 3000;

    // Packet types
    static final byte FILENAME = 1;
    static final byte DATA = 2;
    static final byte END = 3;

    public static void main(String[] args) throws Exception {

        Scanner scanner = new Scanner(System.in);

        // Sender uses a random UDP port
        DatagramSocket socket = new DatagramSocket();

        InetAddress receiverAddress =
                InetAddress.getByName("127.0.0.1");

        socket.setSoTimeout(TIMEOUT);

        // ------------------------------------------
        // ENTER FILE NAME
        // ------------------------------------------

        System.out.print("Enter TXT file name: ");
        String fileName = scanner.nextLine();

        if (!fileName.toLowerCase().endsWith(".txt")) {

            System.out.println(
                    "Only .txt files are allowed."
            );

            socket.close();
            scanner.close();
            return;
        }

        File file = new File(fileName);

        if (!file.exists()) {

            System.out.println(
                    "File not found."
            );

            socket.close();
            scanner.close();
            return;
        }

        // ------------------------------------------
        // DISPLAY FILE INFORMATION
        // ------------------------------------------

        System.out.println();
        System.out.println("================================");
        System.out.println("       UDP FILE SENDER");
        System.out.println("================================");

        System.out.println(
                "File: " + file.getName()
        );

        System.out.println(
                "Size: " + file.length() + " bytes"
        );

        // ------------------------------------------
        // CREATE FILENAME PACKET
        // ------------------------------------------

        byte[] fileNameBytes =
                file.getName().getBytes(
                        StandardCharsets.UTF_8
                );

        ByteArrayOutputStream nameStream =
                new ByteArrayOutputStream();

        DataOutputStream nameOutput =
                new DataOutputStream(nameStream);

        nameOutput.writeByte(FILENAME);
        nameOutput.writeInt(fileNameBytes.length);
        nameOutput.write(fileNameBytes);

        byte[] filenamePacket =
                nameStream.toByteArray();

        // ------------------------------------------
        // SEND FILENAME AND WAIT FOR READY
        // ------------------------------------------

        boolean receiverReady = false;

        while (!receiverReady) {

            // Send filename
            sendPacket(
                    socket,
                    filenamePacket,
                    receiverAddress
            );

            System.out.println(
                    "Sent file name: "
                            + file.getName()
            );

            try {

                byte[] readyBuffer =
                        new byte[1024];

                DatagramPacket readyPacket =
                        new DatagramPacket(
                                readyBuffer,
                                readyBuffer.length
                        );

                System.out.println(
                        "Waiting for receiver..."
                );

                socket.receive(readyPacket);

                String ready =
                        new String(
                                readyPacket.getData(),
                                0,
                                readyPacket.getLength(),
                                StandardCharsets.UTF_8
                        );

                if (ready.equals("READY")) {

                    receiverReady = true;

                    System.out.println(
                            "Receiver is ready."
                    );

                }

            } catch (SocketTimeoutException e) {

                System.out.println();
                System.out.println(
                        "[TIMEOUT] READY not received."
                );

                System.out.println(
                        "Resending file name..."
                );
            }
        }

        // ------------------------------------------
        // SEND FILE DATA
        // ------------------------------------------

        FileInputStream fis =
                new FileInputStream(file);

        byte[] buffer =
                new byte[DATA_SIZE];

        int bytesRead;
        int sequenceNumber = 0;

        while ((bytesRead = fis.read(buffer)) != -1) {

            boolean acknowledged = false;

            while (!acknowledged) {

                // ----------------------------------
                // CREATE DATA PACKET
                // ----------------------------------

                ByteArrayOutputStream stream =
                        new ByteArrayOutputStream();

                DataOutputStream output =
                        new DataOutputStream(stream);

                output.writeByte(DATA);

                output.writeInt(
                        sequenceNumber
                );

                output.writeInt(
                        bytesRead
                );

                output.write(
                        buffer,
                        0,
                        bytesRead
                );

                byte[] packetData =
                        stream.toByteArray();

                // ----------------------------------
                // SEND DATA PACKET
                // ----------------------------------

                sendPacket(
                        socket,
                        packetData,
                        receiverAddress
                );

                System.out.println();
                System.out.println(
                        "Sent Packet "
                                + sequenceNumber
                                + " | "
                                + bytesRead
                                + " bytes"
                );

                // ----------------------------------
                // WAIT FOR ACK
                // ----------------------------------

                try {

                    byte[] ackBuffer =
                            new byte[1024];

                    DatagramPacket ackPacket =
                            new DatagramPacket(
                                    ackBuffer,
                                    ackBuffer.length
                            );

                    socket.receive(ackPacket);

                    String ackMessage =
                            new String(
                                    ackPacket.getData(),
                                    0,
                                    ackPacket.getLength(),
                                    StandardCharsets.UTF_8
                            );

                    if (ackMessage.equals(
                            "ACK:" + sequenceNumber
                    )) {

                        System.out.println(
                                "Received "
                                        + ackMessage
                        );

                        acknowledged = true;
                    }

                } catch (SocketTimeoutException e) {

                    System.out.println(
                            "[TIMEOUT] ACK for Packet "
                                    + sequenceNumber
                                    + " not received."
                    );

                    System.out.println(
                            "Retransmitting Packet "
                                    + sequenceNumber
                    );
                }
            }

            sequenceNumber++;
        }

        fis.close();

        // ------------------------------------------
        // SEND END PACKET
        // ------------------------------------------

        ByteArrayOutputStream endStream =
                new ByteArrayOutputStream();

        DataOutputStream endOutput =
                new DataOutputStream(endStream);

        endOutput.writeByte(END);

        sendPacket(
                socket,
                endStream.toByteArray(),
                receiverAddress
        );

        System.out.println();
        System.out.println(
                "================================"
        );

        System.out.println(
                "File transfer completed!"
        );

        System.out.println(
                "Total packets: "
                        + sequenceNumber
        );

        System.out.println(
                "================================"
        );

        socket.close();
        scanner.close();
    }

    // ----------------------------------------------
    // SEND UDP PACKET
    // ----------------------------------------------

    static void sendPacket(
            DatagramSocket socket,
            byte[] data,
            InetAddress address
    ) throws IOException {

        DatagramPacket packet =
                new DatagramPacket(
                        data,
                        data.length,
                        address,
                        PORT
                );

        socket.send(packet);
    }
}