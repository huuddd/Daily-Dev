/**
 * Devu and his Brother — Ternary Search trên số nguyên
 *
 * Hai dãy a[] và b[], mỗi thao tác ±1.
 * Tìm min số thao tác để min(a) >= max(b).
 * Đặt ngưỡng x: cost(x) = Σmax(0, x-a[i]) + Σmax(0, b[j]-x)
 * Hàm cost(x) lồi → Ternary Search
 *
 * Độ phức tạp: O((N+M) * log(maxVal))
 */
import java.util.Scanner;

public class P02_DevuAndHisBrother {
    static int n, m;
    static int[] a, b;

    static long cost(long x) {
        long ret = 0;
        for (int i = 0; i < n; i++) {
            if (a[i] < x) ret += x - a[i];
        }
        for (int i = 0; i < m; i++) {
            if (b[i] > x) ret += b[i] - x;
        }
        return ret;
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        n = sc.nextInt();
        m = sc.nextInt();
        a = new int[n];
        b = new int[m];
        for (int i = 0; i < n; i++) a[i] = sc.nextInt();
        for (int i = 0; i < m; i++) b[i] = sc.nextInt();

        long lo = 1, hi = 1_000_000_000L;
        long ans = Long.MAX_VALUE;

        while (lo <= hi) {
            if (hi - lo < 5) {
                for (long i = lo; i <= hi; i++) {
                    ans = Math.min(ans, cost(i));
                }
                break;
            }
            long u = lo + (hi - lo) / 3;
            long v = hi - (hi - lo) / 3;
            long fu = cost(u), fv = cost(v);
            if (fu > fv) {
                ans = Math.min(ans, fv);
                lo = u + 1;
            } else {
                ans = Math.min(ans, fu);
                hi = v - 1;
            }
        }

        System.out.println(ans);
    }
}
