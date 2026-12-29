/**
 * Consecutive Snakes — Ternary Search trên tọa độ bắt đầu
 *
 * N rắn dài L, ban đầu ở S[i]. Xếp liên tiếp trong [A, B].
 * Rắn i (sau sort) đến vị trí X + i*L.
 * f(X) = Σ|S[i] - (X + i*L)| → hàm lồi → Ternary Search
 *
 * Độ phức tạp: O(N log N + N log(B-A))
 */
import java.util.Arrays;
import java.util.Scanner;

public class P05_ConsecutiveSnakes {
    static int n;
    static long l;
    static long[] s;

    static long f(long x) {
        long ret = 0;
        long pos = x;
        for (int i = 0; i < n; i++) {
            ret += Math.abs(s[i] - pos);
            pos += l;
        }
        return ret;
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int numTest = sc.nextInt();

        while (numTest-- > 0) {
            n = sc.nextInt();
            l = sc.nextLong();
            long a = sc.nextLong();
            long b = sc.nextLong();
            s = new long[n];
            for (int i = 0; i < n; i++) {
                s[i] = sc.nextLong();
            }
            Arrays.sort(s);

            long lo = a;
            long hi = b - (long) n * l;
            long ans = Long.MAX_VALUE;

            while (lo <= hi) {
                long u = lo + (hi - lo) / 3;
                long v = hi - (hi - lo) / 3;
                long fu = f(u), fv = f(v);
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
}
