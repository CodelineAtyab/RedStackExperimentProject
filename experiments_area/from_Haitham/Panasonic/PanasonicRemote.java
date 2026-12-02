import java.util.Scanner;

public class PanasonicRemote {
    public static void main(String[] args) {
        boolean isRemoteOn = false;
        int currentTemp = 24;
        boolean running = true;
        Scanner scanner = new Scanner(System.in);

        while (running) {
            System.out.println("1) on   2) off   3) temp   4) exit");
            System.out.print("Enter choice: ");

            if (!scanner.hasNextLine()) {
                break;
            }

            String choice = scanner.nextLine().trim().toLowerCase();

            switch (choice) {
                case "1", "on", "2", "off":
                    if (choice.equals("1") || choice.equals("on")) {
                        isRemoteOn = true;
                    } else {
                        isRemoteOn = false;
                    }

                    if (isRemoteOn) {
                        System.out.println("Remote is now ON");
                    } else {
                        System.out.println("Remote is now OFF");
                    }
                    break;

                case "3", "temp":
                    System.out.println("Current temperature: " + currentTemp + "\u00B0C");
                    break;

                case "4", "exit":
                    running = false;
                    break;

                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }
    }
}
