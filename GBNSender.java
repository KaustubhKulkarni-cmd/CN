import java.net.*;
import java.util.Scanner;

public class GBNSender {

    public static void main(String[] args) throws Exception {

        Scanner scanner = new Scanner(System.in);

        DatagramSocket socket = new DatagramSocket();

        InetAddress receiverAddress =
                InetAddress.getByName("127.0.0.1");

        int receiverPort = 3333;

        // Timeout for GBN
        socket.setSoTimeout(5000);

        // --------------------------------------------------
        // INPUT
        // --------------------------------------------------

        System.out.print("Enter number of bits (n): ");
        int n = scanner.nextInt();

        if (n <= 0 || n > 16) {
            System.out.println("Invalid value of n.");
            socket.close();
            scanner.close();
            return;
        }

        int sequenceSpace = 1 << n;

        // GBN maximum window size
        int windowSize = sequenceSpace - 1;

        System.out.println();
        System.out.println("Sequence Number Space : " + sequenceSpace);
        System.out.println(
                "Sequence Numbers      : 0 to "
                        + (sequenceSpace - 1)
        );
        System.out.println(
                "GBN Window Size       : "
                        + windowSize
        );

        System.out.print(
                "\nEnter total number of frames: "
        );

        int totalFrames = scanner.nextInt();

        if (totalFrames <= 0) {
            System.out.println("Invalid number of frames.");
            socket.close();
            scanner.close();
            return;
        }

        // --------------------------------------------------
        // GBN VARIABLES
        // --------------------------------------------------

        /*
         * base:
         * Absolute number of the oldest unacknowledged frame.
         *
         * nextFrame:
         * Absolute number of the next frame that can be sent.
         *
         * IMPORTANT:
         * These are absolute frame numbers.
         * Actual n-bit sequence number is:
         *
         * sequence = frameNumber % sequenceSpace
         */

        int base = 0;
        int nextFrame = 0;

        System.out.println();
        System.out.println("==============================================");
        System.out.println("        GO-BACK-N SENDER STARTED");
        System.out.println("==============================================");

        // --------------------------------------------------
        // MAIN GBN LOOP
        // --------------------------------------------------

        while (base < totalFrames) {

            // --------------------------------------------------
            // SEND WINDOW
            // --------------------------------------------------

            System.out.println();
            System.out.println(
                    "[WINDOW] Base = " + base
                            + ", Next Frame = " + nextFrame
            );

            System.out.println(
                    "[WINDOW] Sending frames from "
                            + base
                            + " to "
                            + Math.min(
                            base + windowSize - 1,
                            totalFrames - 1
                    )
            );

            while (
                    nextFrame < base + windowSize
                            && nextFrame < totalFrames
            ) {

                // Convert absolute frame number
                // into n-bit sequence number
                int seqNo =
                        nextFrame % sequenceSpace;

                String message =
                        nextFrame + ":" + seqNo;

                byte[] data =
                        message.getBytes();

                DatagramPacket packet =
                        new DatagramPacket(
                                data,
                                data.length,
                                receiverAddress,
                                receiverPort
                        );

                socket.send(packet);

                System.out.println(
                        "Sent Frame "
                                + nextFrame
                                + " [Seq = "
                                + seqNo
                                + "]"
                );

                nextFrame++;
            }

            // --------------------------------------------------
            // WAIT FOR ACK
            // --------------------------------------------------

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
                                ackPacket.getLength()
                        ).trim();

                /*
                 * ACK format:
                 *
                 * ACK:sequenceNumber
                 */

                if (!ackMessage.startsWith("ACK:")) {

                    System.out.println(
                            "[WARNING] Invalid ACK received: "
                                    + ackMessage
                    );

                    continue;
                }

                int ackSeq =
                        Integer.parseInt(
                                ackMessage.substring(4)
                        );

                System.out.println(
                        "\nReceived ACK [Seq = "
                                + ackSeq
                                + "]"
                );

                // --------------------------------------------------
                // FIND ABSOLUTE FRAME CORRESPONDING TO ACK
                // --------------------------------------------------

                int acknowledgedFrame = -1;

                /*
                 * Because GBN window size is at most
                 * sequenceSpace - 1, there can never be
                 * two identical sequence numbers inside
                 * the current window.
                 */

                for (
                        int frame = base;
                        frame < nextFrame;
                        frame++
                ) {

                    int frameSeq =
                            frame % sequenceSpace;

                    if (frameSeq == ackSeq) {

                        acknowledgedFrame = frame;
                        break;
                    }
                }

                // --------------------------------------------------
                // PROCESS ACK
                // --------------------------------------------------

                if (acknowledgedFrame >= base) {

                    /*
                     * Cumulative ACK:
                     *
                     * ACK for frame X means all frames
                     * up to X have been received.
                     */

                    base =
                            acknowledgedFrame + 1;

                    System.out.println(
                            "Cumulative ACK received for Frame "
                                    + acknowledgedFrame
                    );

                    System.out.println(
                            "Window slides."
                    );

                    System.out.println(
                            "New Base = " + base
                    );

                } else {

                    /*
                     * Duplicate/old ACK.
                     */

                    System.out.println(
                            "[DUPLICATE ACK] Ignoring ACK "
                                    + ackSeq
                    );
                }

            } catch (SocketTimeoutException e) {

                // --------------------------------------------------
                // GO-BACK-N TIMEOUT
                // --------------------------------------------------

                System.out.println();
                System.out.println(
                        "=============================================="
                );

                System.out.println(
                        "[TIMEOUT]"
                );

                System.out.println(
                        "ACK for Frame "
                                + base
                                + " [Seq = "
                                + (base % sequenceSpace)
                                + "] was not received."
                );

                System.out.println(
                        "GO-BACK-N: Retransmitting from Frame "
                                + base
                );

                System.out.println(
                        "=============================================="
                );

                /*
                 * Go back to oldest unacknowledged frame.
                 */

                nextFrame = base;
            }
        }

        // --------------------------------------------------
        // COMPLETE
        // --------------------------------------------------

        System.out.println();
        System.out.println("==============================================");
        System.out.println(" ALL FRAMES SUCCESSFULLY TRANSMITTED ");
        System.out.println("==============================================");

        socket.close();
        scanner.close();
    }
}