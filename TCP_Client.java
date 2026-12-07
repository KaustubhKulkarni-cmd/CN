import java.io.*;
import java.net.*;

public class TCP_Client {

    public static void main(String[] args)
            throws Exception {

        Socket socket =
                new Socket(
                        "localhost",
                        3333
                );

        System.out.println(
                "Connected to server."
        );

        DataInputStream in =
                new DataInputStream(
                        socket.getInputStream()
                );

        DataOutputStream out =
                new DataOutputStream(
                        socket.getOutputStream()
                );

        BufferedReader br =
                new BufferedReader(
                        new InputStreamReader(System.in)
                );

        while (true) {

            System.out.println(
                    "\n========== TCP MENU =========="
            );

            System.out.println(
                    "1. Say Hello"
            );

            System.out.println(
                    "2. Text File Transfer"
            );

            System.out.println(
                    "3. Arithmetic Calculator"
            );

            System.out.println(
                    "4. Trigonometric Calculator"
            );

            System.out.println(
                    "5. Exit"
            );

            System.out.print(
                    "Enter your choice: "
            );

            int choice =
                    Integer.parseInt(
                            br.readLine()
                    );

            out.writeInt(choice);
            out.flush();

            /*
             * ==========================================
             * 1. SAY HELLO
             * ==========================================
             */

            if (choice == 1) {

                System.out.print(
                        "Enter message: "
                );

                String message =
                        br.readLine();

                out.writeUTF(message);
                out.flush();

                String response =
                        in.readUTF();

                System.out.println(
                        "Server: " +
                                response
                );
            }

            /*
             * ==========================================
             * 2. TEXT FILE TRANSFER
             * ==========================================
             */

            else if (choice == 2) {

                System.out.print(
                        "Enter text file path: "
                );

                String filePath =
                        br.readLine();

                File file =
                        new File(filePath);

                if (!file.exists()) {

                    System.out.println(
                            "File does not exist."
                    );

                    /*
                     * Tell server that no file
                     * will be transferred.
                     */
                    out.writeUTF("");

                    out.flush();

                    continue;
                }

                if (!file.isFile()) {

                    System.out.println(
                            "Path is not a file."
                    );

                    out.writeUTF("");

                    out.flush();

                    continue;
                }

                /*
                 * Send file name.
                 */
                out.writeUTF(
                        file.getName()
                );

                /*
                 * Send file size.
                 */
                out.writeLong(
                        file.length()
                );

                out.flush();

                FileInputStream fileIn =
                        new FileInputStream(file);

                byte[] buffer =
                        new byte[4096];

                int bytesRead;

                System.out.println(
                        "Sending file..."
                );

                while ((bytesRead =
                        fileIn.read(buffer)) != -1) {

                    out.write(
                            buffer,
                            0,
                            bytesRead
                    );
                }

                out.flush();

                fileIn.close();

                String response =
                        in.readUTF();

                System.out.println(
                        "Server: " +
                                response
                );
            }

            /*
             * ==========================================
             * 3. ARITHMETIC CALCULATOR
             * ==========================================
             */

            else if (choice == 3) {

                System.out.print(
                        "Enter first number: "
                );

                double num1 =
                        Double.parseDouble(
                                br.readLine()
                        );

                System.out.print(
                        "Enter operator (+, -, *, /, %): "
                );

                String operator =
                        br.readLine();

                System.out.print(
                        "Enter second number: "
                );

                double num2 =
                        Double.parseDouble(
                                br.readLine()
                        );

                out.writeDouble(num1);
                out.writeDouble(num2);
                out.writeUTF(operator);

                out.flush();

                String result =
                        in.readUTF();

                System.out.println(
                        "Server: " +
                                result
                );
            }

            /*
             * ==========================================
             * 4. TRIGONOMETRIC CALCULATOR
             * ==========================================
             */

            else if (choice == 4) {

                System.out.println(
                        "\nTrigonometric Operations:"
                );

                System.out.println(
                        "sin"
                );

                System.out.println(
                        "cos"
                );

                System.out.println(
                        "tan"
                );

                System.out.print(
                        "Enter operation: "
                );

                String operation =
                        br.readLine()
                                .toLowerCase();

                System.out.print(
                        "Enter angle in degrees: "
                );

                double angle =
                        Double.parseDouble(
                                br.readLine()
                        );

                out.writeUTF(operation);
                out.writeDouble(angle);

                out.flush();

                String result =
                        in.readUTF();

                System.out.println(
                        "Server: " +
                                result
                );
            }

            /*
             * ==========================================
             * EXIT
             * ==========================================
             */

            else if (choice == 5) {

                System.out.println(
                        "Closing connection..."
                );

                break;
            }

            else {

                String response =
                        in.readUTF();

                System.out.println(
                        "Server: " +
                                response
                );
            }
        }

        in.close();
        out.close();
        socket.close();
    }
}