/**
 * Chia tải — Ternary Search trên số nguyên
 *
 * n kiện hàng chia cho 2 máy.
 * f(x) = a*x² + b*(n-x)², x ∈ [0, n]
 * f(x+1) - f(x) tăng theo x → f lồi → Ternary Search
 *
 * Độ phức tạp: O(log n) mỗi test
 */
import java.util.Scanner;

public class P08_ChiaTai {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int numTest = sc.nextInt();

        while (numTest-- > 0) {
            long n = sc.nextLong();
            long a = sc.nextLong();
            long b = sc.nextLong();

            long lo = 0, hi = n;

            while (hi - lo > 3) {
                long u = lo + (hi - lo) / 3;
                long v = hi - (hi - lo) / 3;
                long fu = a * u * u + b * (n - u) * (n - u);
                long fv = a * v * v + b * (n - v) * (n - v);
                if (fu <= fv) {
                    hi = v - 1;
                } else {
                    lo = u + 1;
                }
            }

            long ans = Long.MAX_VALUE;
            for (long x = lo; x <= hi; x++) {
                long cost = a * x * x + b * (n - x) * (n - x);
                ans = Math.min(ans, cost);
            }

            System.out.println(ans);
        }
    }
}
