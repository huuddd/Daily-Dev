/**
 * Chia luồng mạng — Ternary Search trên số thực
 *
 * Hai máy chủ chia sẻ băng thông c.
 * f(x) = a/(x+1) + b/(c-x+1), x ∈ [0, c]
 * Tìm min f(x), làm tròn đến số nguyên gần nhất.
 *
 * f''(x) > 0 → f lồi chặt → Ternary Search
 * Độ phức tạp: O(100) mỗi test
 */
import java.util.Scanner;

public class P06_ChiaLuongMang {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int numTest = sc.nextInt();

        while (numTest-- > 0) {
            double a = sc.nextDouble();
            double b = sc.nextDouble();
            double c = sc.nextDouble();

            double lo = 0.0, hi = c;
            double ans = 0;

            for (int step = 0; step < 100; step++) {
                double u = (lo * 2.0 + hi) / 3.0;
                double v = (lo + 2.0 * hi) / 3.0;
                double fu = a / (u + 1) + b / (c - u + 1);
                double fv = a / (v + 1) + b / (c - v + 1);
                if (fu > fv) {
                    lo = u;
                    ans = fv;
                } else {
                    hi = v;
                    ans = fu;
                }
            }

            System.out.println((long) (ans + 0.5));
        }
    }
}
