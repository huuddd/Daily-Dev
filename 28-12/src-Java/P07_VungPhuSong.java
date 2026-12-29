/**
 * Vùng phủ sóng — Ternary Search + Two Pointers
 *
 * n thiết bị tại a[i]. Đặt trạm ở x.
 * Chi phí = tổng k khoảng cách lớn nhất.
 * f(x) unimodal → Ternary Search trên x.
 * Tính f(x) bằng two pointers từ 2 đầu mảng đã sort.
 *
 * Độ phức tạp: O(N log N + k log(max_a - min_a))
 */
import java.util.Arrays;
import java.util.Scanner;

public class P07_VungPhuSong {
    static int n, k;
    static long[] a;

    static long f(long x) {
        // Lấy k khoảng cách lớn nhất bằng two pointers
        int lo = 0, hi = n - 1;
        long total = 0;
        int count = 0;
        while (count < k) {
            long distLo = Math.abs(a[lo] - x);
            long distHi = Math.abs(a[hi] - x);
            if (distHi >= distLo) {
                total += distHi;
                hi--;
            } else {
                total += distLo;
                lo++;
            }
            count++;
        }
        return total;
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int numTest = sc.nextInt();

        while (numTest-- > 0) {
            n = sc.nextInt();
            k = sc.nextInt();
            a = new long[n];
            for (int i = 0; i < n; i++) {
                a[i] = sc.nextLong();
            }
            Arrays.sort(a);

            long lo = a[0], hi = a[n - 1];
            long ans = Long.MAX_VALUE;

            while (lo <= hi) {
                if (hi - lo < 5) {
                    for (long x = lo; x <= hi; x++) {
                        ans = Math.min(ans, f(x));
                    }
                    break;
                }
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
