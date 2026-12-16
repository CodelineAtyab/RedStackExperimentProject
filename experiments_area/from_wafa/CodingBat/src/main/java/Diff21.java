public class Diff21 {

    public static void main(String[] args) {
        Diff21 obj = new Diff21();
        System.out.println(obj.diff21(19));
        System.out.println(obj.diff21(10));
        System.out.println(obj.diff21(21));
        System.out.println(obj.diff21(25));

    }

    public int diff21(int n) {
         if (n <= 21) {
             return 21 - n;
        }  else {
            return (n - 21) * 2;
        }

    }

}