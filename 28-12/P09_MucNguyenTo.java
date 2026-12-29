/**
 * Mức nguyên tố — Sàng Eratosthenes + Ternary Search
 *
 * n pin, năng lượng a[i]. Đưa về cùng mức p (nguyên tố ≤ m).
 * Chi phí: p < a[i] → 2*(a[i]-p)², p ≥ a[i] → (p-a[i])²
 *
 * Tổng chi phí unimodal trên dãy nguyên tố tăng dần.
 * Ternary Search trên CHỈ SỐ nguyên tố, không phải giá trị.
 *
 * Độ phức tạp: O(M log log M) sàng + O(n log(numPrimes)) mỗi test
 */
import java.util.*;

public class P09_MucNguyenTo {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        // Sàng Eratosthenes
        final int MAX_VAL = 1_000_000;
        boolean[] isPrime = new boolean[MAX_VAL + 1];
        Arrays.fill(isPrime, true);
        isPrime[0] = isPrime[1] = false;
        for (int i = 2; (long) i * i <= MAX_VAL; i++) {
            if (isPrime[i]) {
                for (int j = i * i; j <= MAX_VAL; j += i) {
                    isPrime[j] = false;
                }
            }
        }
        List<Integer> primes = new ArrayList<>();
        for (int i = 2; i <= MAX_VAL; i++) {
            if (isPrime[i]) primes.add(i);
        }

        int numTest = sc.nextInt();
        while (numTest-- > 0) {
            int n = sc.nextInt();
            int m = sc.nextInt();
            long[] a = new long[n];
            for (int i = 0; i < n; i++) a[i] = sc.nextLong();

            // Tìm số nguyên tố cuối cùng ≤ m
            int numPrime = upperBound(primes, m);

            // Ternary Search trên chỉ số nguyên tố
            long lo = 0, hi = numPrime - 1;
            while (hi - lo > 3) {
                long mid1 = lo + (hi - lo) / 3;
                long mid2 = hi - (hi - lo) / 3;
                if (calc(a, primes.get((int) mid1)) <= calc(a, primes.get((int) mid2))) {
                    hi = mid2 - 1;
                } else {
                    lo = mid1 + 1;
                }
            }

            long ans = Long.MAX_VALUE;
            for (long x = lo; x <= hi; x++) {
                ans = Math.min(ans, calc(a, primes.get((int) x)));
            }

            System.out.println(ans);
        }
    }

    static long calc(long[] a, int p) {
        long cost = 0;
        for (long ai : a) {
            long d = ai - p;
            if (d > 0) {
                cost += 2 * d * d; // giảm năng lượng → phạt gấp đôi
            } else {
                cost += d * d;
            }
        }
        return cost;
    }

    static int upperBound(List<Integer> list, int val) {
        int lo = 0, hi = list.size();
        while (lo < hi) {
            int mid = (lo + hi) / 2;
            if (list.get(mid) <= val) lo = mid + 1;
            else hi = mid;
        }
        return lo;
    }
}
