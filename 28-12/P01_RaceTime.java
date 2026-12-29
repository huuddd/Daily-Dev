/**
 * Race Time — Ternary Search trên số thực
 *
 * N vận động viên, VĐV i: vị trí P_i(T) = S_i * T + D_i
 * f(T) = max(P_i(T)) - min(P_i(T))
 * Tìm min f(T) với T trong [0, K]
 *
 * Nhận xét: f(T) unimodal (giảm rồi tăng) → Ternary Search
 * Độ phức tạp: O(100 * N)
 */
import java.util.Scanner;

public class P01_RaceTime {
    static int n;
    static double[] speed, dist;

    static double f(double t) {
        double minVal = speed[0] * t + dist[0];
        double maxVal = minVal;
        for (int i = 1; i < n; i++) {
            double pos = speed[i] * t + dist[i];
            minVal = Math.min(minVal, pos);
            maxVal = Math.max(maxVal, pos);
        }
        return maxVal - minVal;
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        n = sc.nextInt();
        double K = sc.nextDouble();
        speed = new double[n];
        dist = new double[n];
        for (int i = 0; i < n; i++) {
            speed[i] = sc.nextDouble();
            dist[i] = sc.nextDouble();
        }

        double lo = 0.0, hi = K;
        for (int step = 0; step < 100; step++) {
            double u = (2.0 * lo + hi) / 3.0;
            double v = (lo + 2.0 * hi) / 3.0;
            if (f(u) > f(v)) {
                lo = u;
            } else {
                hi = v;
            }
        }

        System.out.printf("%.6f%n", f(lo));
    }
}
