import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class UDPFileReceiver {

    static final int PORT = 4444;

    // Packet types
    static final byte FILENAME = 1;
    static final byte DATA = 2;
    static final byte END = 3;

    public static void main(String[] args) throws Exception {

        Scanner scanner = new Scanner(System.in);

        DatagramSocket socket =
                new DatagramSocket(PORT);

        System.out.println();
        System.out.println("================================");
        System.out.println("      UDP FILE RECEIVER");
        System.out.println("================================");

        System.out.println(
                "Waiting for sender..."
        );

        // ------------------------------------------
        // RECEIVE FILE NAME
        // ------------------------------------------

        byte[] receiveBuffer =
                new byte[2048];

        DatagramPacket packet =
                new DatagramPacket(
                        receiveBuffer,
                        receiveBuffer.length
                );

        socket.receive(packet);

        DataInputStream input =
                new DataInputStream(
                        new ByteArrayInputStream(
                                packet.getData(),
                                0,
                                packet.getLength()
                        )
                );

        byte packetType =
                input.readByte();

        if (packetType != FILENAME) {

            System.out.println(
                    "Expected filename packet."
            );

            socket.close();
            scanner.close();

            return;
        }

        int fileNameLength =
                input.readInt();

        byte[] fileNameBytes =
                new byte[fileNameLength];

        input.readFully(fileNameBytes);

        String fileName =
                new String(
                        fileNameBytes,
                        StandardCharsets.UTF_8
                );

        System.out.println();
        System.out.println(
                "Incoming file: "
                        + fileName
        );

        // ------------------------------------------
        // CHECK TXT FILE
        // ------------------------------------------

        if (!fileName.toLowerCase().endsWith(".txt")) {

            System.out.println(
                    "Only TXT files are allowed."
            );

            socket.close();
            scanner.close();

            return;
        }

        // ------------------------------------------
        // OUTPUT FILE
        // ------------------------------------------

        System.out.print(
                "Enter output file name: "
        );

        String outputFile =
                scanner.nextLine();

        if (!outputFile
                .toLowerCase()
                .endsWith(".txt")) {

            outputFile += ".txt";
        }

        FileOutputStream fos =
                new FileOutputStream(
                        outputFile
                );

        // ------------------------------------------
        // SEND READY
        // ------------------------------------------

        sendReady(
                socket,
                packet.getAddress(),
                packet.getPort()
        );

        System.out.println(
                "READY sent to sender."
        );

        // ------------------------------------------
        // EXPECTED PACKET
        // ------------------------------------------

        int expectedSequence = 0;

        // ------------------------------------------
        // RECEIVE DATA
        // ------------------------------------------

        while (true) {

            byte[] dataBuffer =
                    new byte[1200];

            DatagramPacket dataPacket =
                    new DatagramPacket(
                            dataBuffer,
                            dataBuffer.length
                    );

            socket.receive(dataPacket);

            DataInputStream dataInput =
                    new DataInputStream(
                            new ByteArrayInputStream(
                                    dataPacket.getData(),
                                    0,
                                    dataPacket.getLength()
                            )
                    );

            byte type =
                    dataInput.readByte();

            // --------------------------------------
            // RETRANSMITTED FILENAME
            // --------------------------------------

            if (type == FILENAME) {

                System.out.println();
                System.out.println(
                        "[HANDSHAKE] Filename received again."
                );

                System.out.println(
                        "Resending READY..."
                );

                sendReady(
                        socket,
                        dataPacket.getAddress(),
                        dataPacket.getPort()
                );

                continue;
            }

            // --------------------------------------
            // END OF FILE
            // --------------------------------------

            if (type == END) {

                System.out.println();
                System.out.println(
                        "END packet received."
                );

                break;
            }

            // --------------------------------------
            // CHECK DATA TYPE
            // --------------------------------------

            if (type != DATA) {

                System.out.println(
                        "Unknown packet received."
                );

                continue;
            }

            // --------------------------------------
            // READ DATA PACKET
            // --------------------------------------

            int sequenceNumber =
                    dataInput.readInt();

            int dataLength =
                    dataInput.readInt();

            byte[] fileData =
                    new byte[dataLength];

            dataInput.readFully(fileData);

            System.out.println();
            System.out.println(
                    "--------------------------------"
            );

            System.out.println(
                    "Received Packet: "
                            + sequenceNumber
            );

            System.out.println(
                    "Expected Packet: "
                            + expectedSequence
            );

            System.out.println(
                    "Data Size: "
                            + dataLength
                            + " bytes"
            );

            // --------------------------------------
            // CORRECT PACKET
            // --------------------------------------

            if (sequenceNumber ==
                    expectedSequence) {

                System.out.print(
                        "Enter 'yes' to accept "
                                + "or 'no' to simulate loss: "
                );

                String choice =
                        scanner.nextLine().trim();

                if (choice.equalsIgnoreCase(
                        "yes"
                )) {

                    // ------------------------------
                    // WRITE DATA TO FILE
                    // ------------------------------

                    fos.write(
                            fileData,
                            0,
                            dataLength
                    );

                    fos.flush();

                    System.out.println(
                            "Packet "
                                    + sequenceNumber
                                    + " written to file."
                    );

                    // ------------------------------
                    // SEND ACK
                    // ------------------------------

                    String ack =
                            "ACK:"
                                    + sequenceNumber;

                    byte[] ackData =
                            ack.getBytes(
                                    StandardCharsets.UTF_8
                            );

                    DatagramPacket ackPacket =
                            new DatagramPacket(
                                    ackData,
                                    ackData.length,
                                    dataPacket.getAddress(),
                                    dataPacket.getPort()
                            );

                    socket.send(ackPacket);

                    System.out.println(
                            "Sent " + ack
                    );

                    expectedSequence++;

                } else {

                    System.out.println(
                            "[SIMULATED LOSS]"
                    );

                    System.out.println(
                            "Packet "
                                    + sequenceNumber
                                    + " dropped."
                    );

                    System.out.println(
                            "No ACK sent."
                    );
                }
            }

            // --------------------------------------
            // DUPLICATE PACKET
            // --------------------------------------

            else if (
                    sequenceNumber <
                            expectedSequence
            ) {

                System.out.println(
                        "Duplicate Packet "
                                + sequenceNumber
                );

                String ack =
                        "ACK:" + sequenceNumber;

                byte[] ackData =
                        ack.getBytes(
                                StandardCharsets.UTF_8
                        );

                DatagramPacket ackPacket =
                        new DatagramPacket(
                                ackData,
                                ackData.length,
                                dataPacket.getAddress(),
                                dataPacket.getPort()
                        );

                socket.send(ackPacket);

                System.out.println(
                        "Resent " + ack
                );
            }

            // --------------------------------------
            // OUT OF ORDER
            // --------------------------------------

            else {

                System.out.println(
                        "[OUT OF ORDER]"
                );

                System.out.println(
                        "Expected Packet: "
                                + expectedSequence
                );

                System.out.println(
                        "Received Packet: "
                                + sequenceNumber
                );

                System.out.println(
                        "Packet discarded."
                );
            }
        }

        // ------------------------------------------
        // CLOSE FILE
        // ------------------------------------------

        fos.close();

        System.out.println();
        System.out.println(
                "================================"
        );

        System.out.println(
                "FILE RECEIVED SUCCESSFULLY"
        );

        System.out.println(
                "Saved as: "
                        + outputFile
        );

        System.out.println(
                "================================"
        );

        socket.close();
        scanner.close();
    }

    // ----------------------------------------------
    // SEND READY
    // ----------------------------------------------

    static void sendReady(
            DatagramSocket socket,
            InetAddress address,
            int port
    ) throws IOException {

        byte[] readyData =
                "READY".getBytes(
                        StandardCharsets.UTF_8
                );

        DatagramPacket readyPacket =
                new DatagramPacket(
                        readyData,
                        readyData.length,
                        address,
                        port
                );

        socket.send(readyPacket);
    }
}