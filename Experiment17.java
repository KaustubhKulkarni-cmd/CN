
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;

public class Experiment17 {
    public static void main(String[] args) {
        // Pass the capture filename as a command-line argument.
        if (args.length == 0) {
            System.out.println(
                    "Usage: java Experiment17 capture.pcap"
            );
            return;
        }

        try {
            ProcessBuilder pb = new ProcessBuilder(
                    "C:\\Program Files\\Wireshark\\tshark.exe",
                    "-r", args[0],
                    "-Y", "eth || ip || tcp || udp",
                    "-V"
            );

            pb.redirectErrorStream(true);
            Process process = pb.start();

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream())
            );

            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }

            int exitCode = process.waitFor();
            if (exitCode != 0) {
                System.out.println(
                        "Analysis failed. Check tshark installation "
                                + "and capture filename."
                );
            }

        } catch (IOException e) {
            System.out.println(
                    "Could not start tshark. Install Wireshark and "
                            + "add tshark to your PATH."
            );
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Analysis interrupted.");
        }
    }
}
