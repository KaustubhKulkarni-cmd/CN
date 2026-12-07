import java.net.*;
import java.util.Scanner;

public class GBNReceiver {

    public static void main(String[] args) throws Exception {

        Scanner scanner = new Scanner(System.in);

        DatagramSocket socket =
                new DatagramSocket(3333);

        // --------------------------------------------------
        // INPUT
        // --------------------------------------------------

        System.out.print("Enter number of bits (n): ");
        int n = scanner.nextInt();
        scanner.nextLine();

        if (n <= 0 || n > 16) {

            System.out.println(
                    "Invalid value of n."
            );

            socket.close();
            scanner.close();

            return;
        }

        int sequenceSpace = 1 << n;

        System.out.println();
        System.out.println(
                "Sequence Number Space : "
                        + sequenceSpace
        );

        System.out.println(
                "Sequence Numbers      : 0 to "
                        + (sequenceSpace - 1)
        );

        System.out.println();
        System.out.println(
                "=============================================="
        );

        System.out.println(
                "        GO-BACK-N RECEIVER STARTED"
        );

        System.out.println(
                "        Listening on port 3333"
        );

        System.out.println(
                "=============================================="
        );

        // --------------------------------------------------
        // RECEIVER STATE
        // --------------------------------------------------

        /*
         * expectedSeq contains the next n-bit sequence
         * number that the receiver expects.
         */

        int expectedSeq = 0;

        while (true) {

            // --------------------------------------------------
            // RECEIVE PACKET
            // --------------------------------------------------

            byte[] receiveBuffer =
                    new byte[1024];

            DatagramPacket receivePacket =
                    new DatagramPacket(
                            receiveBuffer,
                            receiveBuffer.length
                    );

            socket.receive(receivePacket);

            String message =
                    new String(
                            receivePacket.getData(),
                            0,
                            receivePacket.getLength()
                    ).trim();

            /*
             * Sender sends:
             *
             * absoluteFrame:sequenceNumber
             *
             * Example:
             *
             * 8:0
             */

            String[] parts =
                    message.split(":");

            if (parts.length != 2) {

                System.out.println(
                        "[ERROR] Invalid packet received: "
                                + message
                );

                continue;
            }

            int frameNumber =
                    Integer.parseInt(parts[0]);

            int receivedSeq =
                    Integer.parseInt(parts[1]);

            System.out.println();
            System.out.println(
                    "----------------------------------------------"
            );

            System.out.println(
                    "Received Frame "
                            + frameNumber
                            + " [Seq = "
                            + receivedSeq
                            + "]"
            );

            System.out.println(
                    "Expected Seq = "
                            + expectedSeq
            );

            // --------------------------------------------------
            // CORRECT SEQUENCE NUMBER
            // --------------------------------------------------

            if (receivedSeq == expectedSeq) {

                System.out.println(
                        "Frame is IN ORDER."
                );

                // --------------------------------------------------
                // MANUAL SIMULATION
                // --------------------------------------------------

                System.out.print(
                        "\nEnter 'yes' to ACK this frame "
                                + "or 'no' to simulate loss: "
                );

                String input =
                        scanner.nextLine()
                                .trim();

                // --------------------------------------------------
                // ACK
                // --------------------------------------------------

                if (input.equalsIgnoreCase("yes")) {

                    String ackMessage =
                            "ACK:" + receivedSeq;

                    byte[] ackData =
                            ackMessage.getBytes();

                    DatagramPacket ackPacket =
                            new DatagramPacket(
                                    ackData,
                                    ackData.length,
                                    receivePacket.getAddress(),
                                    receivePacket.getPort()
                            );

                    socket.send(ackPacket);

                    System.out.println(
                            "Sent "
                                    + ackMessage
                    );

                    /*
                     * Move expected sequence number.
                     *
                     * IMPORTANT:
                     * Sequence numbers wrap around.
                     */

                    expectedSeq =
                            (expectedSeq + 1)
                                    % sequenceSpace;

                    System.out.println(
                            "Next Expected Seq = "
                                    + expectedSeq
                    );

                }

                // --------------------------------------------------
                // SIMULATE PACKET LOSS
                // --------------------------------------------------

                else {

                    System.out.println();
                    System.out.println(
                            "[SIMULATED LOSS]"
                    );

                    System.out.println(
                            "Frame "
                                    + frameNumber
                                    + " was NOT ACKed."
                    );

                    System.out.println(
                            "Expected Seq remains "
                                    + expectedSeq
                    );

                    System.out.println(
                            "Sender will eventually timeout."
                    );
                }

            }

            // --------------------------------------------------
            // OUT-OF-ORDER FRAME
            // --------------------------------------------------

            else {

                System.out.println();
                System.out.println(
                        "[OUT-OF-ORDER]"
                );

                System.out.println(
                        "Expected Seq = "
                                + expectedSeq
                );

                System.out.println(
                        "Received Seq = "
                                + receivedSeq
                );

                System.out.println(
                        "Discarding Frame "
                                + frameNumber
                );

                /*
                 * GBN receiver sends the ACK for the
                 * last correctly received frame.
                 *
                 * Example:
                 *
                 * Expected = 4
                 *
                 * Last correct = 3
                 */

                int lastCorrectSeq =
                        (expectedSeq - 1
                                + sequenceSpace)
                                % sequenceSpace;

                /*
                 * If expectedSeq == 0, then we do not
                 * have a previous frame yet.
                 */

                if (expectedSeq != 0) {

                    String ackMessage =
                            "ACK:" + lastCorrectSeq;

                    byte[] ackData =
                            ackMessage.getBytes();

                    DatagramPacket ackPacket =
                            new DatagramPacket(
                                    ackData,
                                    ackData.length,
                                    receivePacket.getAddress(),
                                    receivePacket.getPort()
                            );

                    socket.send(ackPacket);

                    System.out.println(
                            "Sent duplicate "
                                    + ackMessage
                    );

                } else {

                    System.out.println(
                            "No previous ACK available."
                    );
                }
            }
        }
    }
}