
import java.util.Scanner;

public class PanasonicRemote {

    public static void main(String[] args) {

        // store the remote status and current temperature
        boolean isRemoteOn = false;
        int currentTemp = 24;

        // we must create one scanner to read user input
        Scanner scanner = new Scanner(System.in);

        // keep showing the menu until the user chooses exit
        while (true) {

            // display the remote menu
            System.out.println("\n1) on   2) off   3) temp   4) exit");
            System.out.print("Enter your choice: ");

            // read the user's choice
            String choice = scanner.nextLine().trim().toLowerCase();

            // check if the user wants to exit
            if (choice.equals("4") || choice.equals("exit")) {

                break;

            } else if (choice.isEmpty()) {

                System.out.println("Invalid choice. Please try again.");

            } else {

                // execute the selected remote command
                switch (choice) {

                    case "1":
                    case "on":
                        isRemoteOn = true;
                        System.out.println("Remote is now ON");
                        break;

                    case "2":
                    case "off":
                        isRemoteOn = false;
                        System.out.println("Remote is now OFF");
                        break;

                    case "3":
                    case "temp":
                        // use \u00B0C to become the temp 24C
                        System.out.println("Current temperature: " + currentTemp + "\u00B0C");
                        break;

                    default:
                        System.out.println("Invalid choice. Please try again.");
                }
            }
        }

        // close the Scanner
        scanner.close();
    }
}
