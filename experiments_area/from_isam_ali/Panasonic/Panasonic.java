import java.util.Scanner;

public class PanasonicRemote {

    public static void main(String[] args) {

        boolean isRemoteOn = false;

        int currentTemp = 24;

        boolean running = true;

        Scanner scanner = new Scanner(System.in);

        while (running && scanner.hasNextLine()) {

            System.out.println("1) on   2) off   3) temp   4) exit");

            String choice = scanner.nextLine().trim().toLowerCase();

            if (choice.isEmpty()) {

                System.out.println("Please type a choice.");
            } else {

                switch (choice) {
                    case "1", "on" -> {
                        isRemoteOn = true;
                        System.out.println("Remote is now ON");
                    }
                    case "2", "off" -> {
                        isRemoteOn = false;
                        System.out.println("Remote is now OFF");
                    }
                    case "3", "temp" -> {
                        System.out.println("Current temperature: " + currentTemp + "\u00b0C");
                    }
                    case "4", "exit" -> {
                        running = false;
                    }
                    default -> {
                        System.out.println("Invalid choice");
                    }
                }
            }
        }
        scanner.close();
    }
}