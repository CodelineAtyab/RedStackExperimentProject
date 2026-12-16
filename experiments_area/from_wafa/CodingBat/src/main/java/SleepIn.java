public class SleepIn {

    public static void main(String[] args) {

        SleepIn obj = new SleepIn();
        System.out.println(obj.sleepIn(false, false));
        System.out.println(obj.sleepIn(true, false));
        System.out.println(obj.sleepIn(false, true));

    }

    public boolean sleepIn(boolean weekday, boolean vacation) {

        if (!weekday || vacation) {
            return true;
        } else {
            return false;
        }

    }

}