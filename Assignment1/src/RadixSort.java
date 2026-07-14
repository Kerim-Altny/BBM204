public class RadixSort {
    public static int[] radixSort(int[] A, int d) {
        for (int pos = 1; pos <= d; pos++) {
            A = countingSort(A, pos);
        }
        return A;
    }
    private static int[] countingSort(int[] A, int pos) {
        int[] count = new int[10];
        int size = A.length;
        int[] output = new int[size];
        for (int i = 0; i < size; i++) {
            int digit = getDigit(A[i], pos);
            count[digit]++;
        }
        for (int i = 1; i < 10; i++) {
            count[i] = count[i] + count[i - 1];
        }
        for (int i = size - 1; i >= 0; i--) {
            int digit = getDigit(A[i], pos);
            count[digit]--;
            output[count[digit]] = A[i];
        }
        return output;
    }
    private static int getDigit(int number, int pos) {
        return (number / (int) Math.pow(10, pos - 1)) % 10;
    }
    public static int getMax(int[] A) {
        int max = 0;
        for (int val : A) {
            if (val > max) {
                max = val;
            }
        }
        return String.valueOf(max).length();
    }
}
