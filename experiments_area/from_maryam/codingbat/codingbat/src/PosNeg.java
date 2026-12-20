public class PosNeg {

    public static void main(String[] args) {

        PosNeg obj = new PosNeg();
        System.out.println(obj.posNeg(-1, 1, false));

    }

    public boolean posNeg( int a, int b , boolean nagative)
    {
        if (nagative){
            return a < 0 && b < 0;

        }
        else {
            return ((a < 0 && b < 0) || (a > 0 && b > 0));


        }

    }
}