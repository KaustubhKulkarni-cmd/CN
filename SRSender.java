import java.net.*;
import java.util.Scanner;

public class SRSender {

    public static void main(String[] args) throws Exception {

        Scanner scanner = new Scanner(System.in);

        DatagramSocket socket = new DatagramSocket();

        socket.setSoTimeout(5000);

        InetAddress address =
                InetAddress.getByName("127.0.0.1");

        int receiverPort = 3333;

        // ---------------------------------------------
        // INPUT
        // ---------------------------------------------

        System.out.print("Enter sequence bits: ");
        int n = scanner.nextInt();
        int windowSize = (int)Math.pow(2,n);
        windowSize--;

        System.out.print("Enter Total Number of Frames: ");
        int totalFrames = scanner.nextInt();

        if (windowSize <= 0 || totalFrames <= 0) {
            System.out.println("Invalid input.");
            socket.close();
            scanner.close();
            return;
        }

        // ---------------------------------------------
        // SR VARIABLES
        // ---------------------------------------------

        int base = 0;
        int nextSeq = 0;

        // Stores ACK status of every frame
        boolean[] acked = new boolean[totalFrames];

        System.out.println();
        System.out.println("==========================================");
        System.out.println("       SELECTIVE REPEAT SENDER");
        System.out.println("==========================================");

        // ---------------------------------------------
        // MAIN LOOP
        // ---------------------------------------------

        while (base < totalFrames) {

            // -----------------------------------------
            // SEND NEW FRAMES
            // -----------------------------------------

            while (
                    nextSeq < base + windowSize
                            && nextSeq < totalFrames
            ) {

                if (!acked[nextSeq]) {

                    String message =
                            String.valueOf(nextSeq);

                    byte[] sendData =
                            message.getBytes();

                    DatagramPacket packet =
                            new DatagramPacket(
                                    sendData,
                                    sendData.length,
                                    address,
                                    receiverPort
                            );

                    socket.send(packet);

                    System.out.println(
                            "Sent Frame: " + nextSeq
                    );
                }

                nextSeq++;
            }

            // -----------------------------------------
            // WAIT FOR ACK
            // -----------------------------------------

            try {

                byte[] receiveData =
                        new byte[1024];

                DatagramPacket receivePacket =
                        new DatagramPacket(
                                receiveData,
                                receiveData.length
                        );

                socket.receive(receivePacket);

                String ackMessage =
                        new String(
                                receivePacket.getData(),
                                0,
                                receivePacket.getLength()
                        ).trim();

                if (!ackMessage.startsWith("ACK:")) {

                    System.out.println(
                            "Invalid ACK received."
                    );

                    continue;
                }

                int ackNum =
                        Integer.parseInt(
                                ackMessage.substring(4)
                        );

                System.out.println(
                        "--> Received ACK for Frame: "
                                + ackNum
                );

                // -----------------------------------------
                // MARK FRAME ACKED
                // -----------------------------------------

                if (
                        ackNum >= 0
                                && ackNum < totalFrames
                ) {

                    if (!acked[ackNum]) {

                        acked[ackNum] = true;

                        System.out.println(
                                "Frame "
                                        + ackNum
                                        + " marked as ACKed."
                        );

                    } else {

                        System.out.println(
                                "Duplicate ACK for Frame "
                                        + ackNum
                        );
                    }
                }

                // -----------------------------------------
                // SLIDE WINDOW
                // -----------------------------------------

                /*
                 * SR window moves only over consecutively
                 * acknowledged frames starting from base.
                 */

                int oldBase = base;

                while (
                        base < totalFrames
                                && acked[base]
                ) {
                    base++;
                }

                if (base != oldBase) {

                    System.out.println(
                            "Window slides."
                    );

                    System.out.println(
                            "New Base = " + base
                    );

                } else {

                    System.out.println(
                            "Base remains at "
                                    + base
                    );
                }

                /*
                 * nextSeq is NOT reset here.
                 *
                 * This is important.
                 *
                 * If:
                 *
                 * Window = 3
                 *
                 * Sent:
                 * 0 1 2
                 *
                 * ACK 0
                 *
                 * nextSeq = 3
                 *
                 * So only Frame 3 is sent.
                 */

            } catch (SocketTimeoutException e) {

                // -----------------------------------------
                // TIMEOUT
                // -----------------------------------------

                System.out.println();
                System.out.println(
                        "[TIMEOUT] No ACK received."
                );

                System.out.println(
                        "Retransmitting only unacknowledged "
                                + "frames in current window..."
                );

                // -----------------------------------------
                // RETRANSMIT UNACKNOWLEDGED FRAMES
                // -----------------------------------------

                for (
                        int i = base;
                        i < nextSeq && i < totalFrames;
                        i++
                ) {

                    if (!acked[i]) {

                        String message =
                                String.valueOf(i);

                        byte[] sendData =
                                message.getBytes();

                        DatagramPacket packet =
                                new DatagramPacket(
                                        sendData,
                                        sendData.length,
                                        address,
                                        receiverPort
                                );

                        socket.send(packet);

                        System.out.println(
                                "Resent Frame: " + i
                        );
                    }
                }

                System.out.println();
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
                "All frames successfully ACKed!"
        );

        System.out.println(
                "=========================================="
        );

        socket.close();
        scanner.close();
    }
}