import java.io.*;
import java.net.*;

public class TCP_Server {

    public static void main(String[] args) throws Exception {

        ServerSocket serverSocket =
                new ServerSocket(3333);

        System.out.println(
                "Server started..."
        );

        System.out.println(
                "Waiting for client..."
        );

        Socket socket =
                serverSocket.accept();

        System.out.println(
                "Client connected."
        );

        DataInputStream in =
                new DataInputStream(
                        socket.getInputStream()
                );

        DataOutputStream out =
                new DataOutputStream(
                        socket.getOutputStream()
                );

        while (true) {

            int choice =
                    in.readInt();

            /*
             * ==========================================
             * 1. SAY HELLO
             * ==========================================
             */

            if (choice == 1) {

                String clientMessage =
                        in.readUTF();

                System.out.println(
                        "Client: " +
                                clientMessage
                );

                out.writeUTF(
                        "Hello Client! Nice to connect."
                );

                out.flush();
            }

            /*
             * ==========================================
             * 2. TEXT FILE TRANSFER
             * ==========================================
             */

            else if (choice == 2) {

                String fileName =
                        in.readUTF();

                long fileSize =
                        in.readLong();

                System.out.println(
                        "\nReceiving file: " +
                                fileName
                );

                FileOutputStream fileOut =
                        new FileOutputStream(
                                "received_" + fileName
                        );

                byte[] buffer =
                        new byte[4096];

                long remaining =
                        fileSize;

                while (remaining > 0) {

                    int bytesToRead =
                            (int) Math.min(
                                    buffer.length,
                                    remaining
                            );

                    int bytesRead =
                            in.read(
                                    buffer,
                                    0,
                                    bytesToRead
                            );

                    if (bytesRead == -1) {
                        break;
                    }

                    fileOut.write(
                            buffer,
                            0,
                            bytesRead
                    );

                    remaining -= bytesRead;
                }

                fileOut.close();

                System.out.println(
                        "File received successfully."
                );

                out.writeUTF(
                        "File received successfully."
                );

                out.flush();
            }

            /*
             * ==========================================
             * 3. ARITHMETIC CALCULATOR
             * ==========================================
             */

            else if (choice == 3) {
                System.out.println("Server recieved request of Arithmetic calculation of ");
                double num1 =
                        in.readDouble();

                double num2 =
                        in.readDouble();

                String operator =
                        in.readUTF();
                System.out.println(num1 + operator + num2);
                double result = 0;

                boolean valid = true;

                switch (operator) {

                    case "+":
                        result =
                                num1 + num2;
                        break;

                    case "-":
                        result =
                                num1 - num2;
                        break;

                    case "*":
                        result =
                                num1 * num2;
                        break;

                    case "/":

                        if (num2 == 0) {

                            out.writeUTF(
                                    "Error: Division by zero."
                            );

                            out.flush();

                            valid = false;

                        } else {

                            result =
                                    num1 / num2;
                        }

                        break;

                    case "%":

                        if (num2 == 0) {

                            out.writeUTF(
                                    "Error: Modulo by zero."
                            );

                            out.flush();

                            valid = false;

                        } else {

                            result =
                                    num1 % num2;
                        }

                        break;

                    default:

                        out.writeUTF(
                                "Invalid operator."
                        );

                        out.flush();

                        valid = false;
                }

                if (valid) {

                    out.writeUTF(
                            "Result = " +
                                    result
                    );

                    out.flush();
                }
            }

            /*
             * ==========================================
             * 4. TRIGONOMETRIC CALCULATOR
             * ==========================================
             */

            else if (choice == 4) {
                System.out.println("Client requested trignometric calculation of ");
                String operation =
                        in.readUTF();

                double angle =
                        in.readDouble();
                System.out.println(operation + angle);
                /*
                 * Java Math.sin(), cos(), tan()
                 * use radians.
                 *
                 * Convert degrees to radians.
                 */
                double radians =
                        Math.toRadians(angle);

                double result = 0;

                boolean valid = true;

                switch (operation) {

                    case "sin":
                        result =
                                Math.sin(radians);
                        break;

                    case "cos":
                        result =
                                Math.cos(radians);
                        break;

                    case "tan":

                        /*
                         * tan(90), tan(270), ...
                         * is undefined.
                         */
                        if (Math.abs(
                                Math.cos(radians)
                        ) < 1e-10) {

                            out.writeUTF(
                                    "Error: tan is undefined for this angle."
                            );

                            out.flush();

                            valid = false;

                        } else {

                            result =
                                    Math.tan(radians);
                        }

                        break;

                    default:

                        out.writeUTF(
                                "Invalid trigonometric operation."
                        );

                        out.flush();

                        valid = false;
                }

                if (valid) {

                    out.writeUTF(
                            "Result = " +
                                    result
                    );

                    out.flush();
                }
            }

            /*
             * ==========================================
             * EXIT
             * ==========================================
             */

            else if (choice == 5) {

                System.out.println(
                        "Client disconnected."
                );

                break;
            }

            else {

                out.writeUTF(
                        "Invalid choice."
                );

                out.flush();
            }
        }

        in.close();
        out.close();
        socket.close();
        serverSocket.close();
    }
}