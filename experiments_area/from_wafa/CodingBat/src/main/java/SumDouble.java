public class SumDouble {

    public static void main(String[] args) {
        SumDouble obj = new SumDouble();

        System.out.println(obj.sumDouble(1, 2));
         System.out.println(obj.sumDouble(3, 2));
        System.out.println(obj.sumDouble(2, 2));
    }

    public int sumDouble(int a, int b) {
          int sum = a + b;

        if (a == b) {
            sum = sum * 2;
        }
         return sum;

    }

}