import java.net.*;
import java.util.Scanner;

public class SRReceiver {

    public static void main(String[] args) throws Exception {

        Scanner scanner = new Scanner(System.in);

        DatagramSocket socket =
                new DatagramSocket(3333);

        // ---------------------------------------------
        // INPUT
        // ---------------------------------------------

        System.out.print("Enter sequence bits: ");
        int n = scanner.nextInt();
        int windowSize = (int)Math.pow(2,n);
        windowSize--;
        System.out.print("Enter Total Number of Frames: ");
        int totalFrames = scanner.nextInt();

        scanner.nextLine();

        if (windowSize <= 0 || totalFrames <= 0) {

            System.out.println("Invalid input.");

            socket.close();
            scanner.close();

            return;
        }

        // ---------------------------------------------
        // RECEIVER VARIABLES
        // ---------------------------------------------

        int base = 0;

        /*
         * received[i] tells whether Frame i has already
         * been successfully received and buffered.
         */

        boolean[] received =
                new boolean[totalFrames];

        System.out.println();
        System.out.println(
                "=========================================="
        );

        System.out.println(
                "       SELECTIVE REPEAT RECEIVER"
        );

        System.out.println(
                "       Listening on port 3333"
        );

        System.out.println(
                "=========================================="
        );

        // ---------------------------------------------
        // MAIN LOOP
        // ---------------------------------------------

        while (base < totalFrames) {

            byte[] receiveData =
                    new byte[1024];

            DatagramPacket receivePacket =
                    new DatagramPacket(
                            receiveData,
                            receiveData.length
                    );

            socket.receive(receivePacket);

            String message =
                    new String(
                            receivePacket.getData(),
                            0,
                            receivePacket.getLength()
                    ).trim();

            int receivedSeq =
                    Integer.parseInt(message);

            System.out.println();
            System.out.println(
                    "------------------------------------------"
            );

            System.out.println(
                    "Received Frame: "
                            + receivedSeq
            );

            System.out.println(
                    "Current Receiver Base: "
                            + base
            );

            // -----------------------------------------
            // CHECK FRAME NUMBER
            // -----------------------------------------

            if (
                    receivedSeq < 0
                            || receivedSeq >= totalFrames
            ) {

                System.out.println(
                        "Invalid frame number. Ignoring."
                );

                continue;
            }

            // -----------------------------------------
            // FRAME INSIDE CURRENT WINDOW
            // -----------------------------------------

            if (
                    receivedSeq >= base
                            && receivedSeq < base + windowSize
            ) {

                // -------------------------------------
                // DUPLICATE FRAME
                // -------------------------------------

                if (received[receivedSeq]) {

                    System.out.println(
                            "Frame "
                                    + receivedSeq
                                    + " already received."
                    );

                    // Resend ACK
                    sendAck(
                            socket,
                            receivePacket,
                            receivedSeq
                    );

                    continue;
                }

                // -------------------------------------
                // MANUAL SIMULATION
                // -------------------------------------

                System.out.print(
                        "Type 'yes' to ACK, "
                                + "or 'no' to simulate loss: "
                );

                String input =
                        scanner.nextLine().trim();

                // -------------------------------------
                // ACK FRAME
                // -------------------------------------

                if (input.equalsIgnoreCase("yes")) {

                    received[receivedSeq] = true;

                    System.out.println(
                            "Frame "
                                    + receivedSeq
                                    + " accepted and buffered."
                    );

                    // Send individual ACK
                    sendAck(
                            socket,
                            receivePacket,
                            receivedSeq
                    );

                    System.out.println(
                            "Sent ACK:"
                                    + receivedSeq
                    );

                    // ---------------------------------
                    // SLIDE RECEIVER WINDOW
                    // ---------------------------------

                    if (receivedSeq == base) {

                        int oldBase = base;

                        while (
                                base < totalFrames
                                        && received[base]
                        ) {
                            base++;
                        }

                        System.out.println(
                                "Receiver window slides from "
                                        + oldBase
                                        + " to "
                                        + base
                        );

                    } else {

                        System.out.println(
                                "Frame "
                                        + receivedSeq
                                        + " buffered out-of-order."
                        );

                        System.out.println(
                                "Receiver Base remains "
                                        + base
                        );
                    }

                }

                // -------------------------------------
                // SIMULATED LOSS
                // -------------------------------------

                else {

                    System.out.println();

                    System.out.println(
                            "[SIMULATED LOSS]"
                    );

                    System.out.println(
                            "Frame "
                                    + receivedSeq
                                    + " was NOT ACKed."
                    );

                    System.out.println(
                            "Receiver Base remains "
                                    + base
                    );
                }

            }

            // -----------------------------------------
            // OLD FRAME
            // -----------------------------------------

            else if (receivedSeq < base) {

                /*
                 * The frame was already processed.
                 *
                 * The sender may have retransmitted it
                 * because its ACK was lost.
                 */

                System.out.println(
                        "Received old/duplicate Frame "
                                + receivedSeq
                );

                System.out.println(
                        "Resending ACK."
                );

                sendAck(
                        socket,
                        receivePacket,
                        receivedSeq
                );

                System.out.println(
                        "Sent ACK:"
                                + receivedSeq
                );
            }

            // -----------------------------------------
            // FRAME OUTSIDE CURRENT WINDOW
            // -----------------------------------------

            else {

                System.out.println(
                        "Frame "
                                + receivedSeq
                                + " is outside receiver window."
                );

                System.out.println(
                        "Discarding frame."
                );
            }
        }

        // ---------------------------------------------
        // COMPLETE
        // ---------------------------------------------

        System.out.println();
        System.out.println(
                "=========================================="
        );

        System.out.println(
                "All frames successfully received!"
        );

        System.out.println(
                "=========================================="
        );

        socket.close();
        scanner.close();
    }

    // -------------------------------------------------
    // SEND ACK FUNCTION
    // -------------------------------------------------

    private static void sendAck(
            DatagramSocket socket,
            DatagramPacket receivedPacket,
            int frameNumber
    ) throws Exception {

        String ackMessage =
                "ACK:" + frameNumber;

        byte[] sendData =
                ackMessage.getBytes();

        DatagramPacket ackPacket =
                new DatagramPacket(
                        sendData,
                        sendData.length,
                        receivedPacket.getAddress(),
                        receivedPacket.getPort()
                );

        socket.send(ackPacket);
    }
}