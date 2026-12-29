/**
 * Martian Programmer — Ternary Search tìm max work
 *
 * H giờ/ngày trên Sao Hỏa.
 * Ngủ s giờ → performance piecewise linear:
 *   s=0 → 0%, s=H/6 → A%, s=H/3 → 100%
 * Work = (H - s) * performance(s) / 100
 * Tìm max work.
 *
 * Hàm work(s) là tích của hàm giảm (H-s) và hàm tăng (perf) → unimodal
 * Ternary Search trên [0, H] tìm cực đại.
 *
 * Độ phức tạp: O(200) mỗi test
 */
import java.util.Scanner;

public class P03_MartianProgrammer {
    static double A, H;

    static double performance(double s) {
        if (s <= 0) return 0;
        if (s <= H / 6.0) {
            // Tuyến tính từ 0% đến A% trên [0, H/6]
            return A * s / (H / 6.0);
        }
        if (s <= H / 3.0) {
            // Tuyến tính từ A% đến 100% trên [H/6, H/3]
            return A + (100.0 - A) * (s - H / 6.0) / (H / 6.0);
        }
        return 100.0; // s > H/3 → 100%
    }

    static double work(double s) {
        return (H - s) * performance(s) / 100.0;
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        A = sc.nextInt();
        H = sc.nextInt();

        double lo = 0, hi = H;
        // Tìm cực đại → so sánh ngược lại
        for (int step = 0; step < 200; step++) {
            double u = lo + (hi - lo) / 3.0;
            double v = hi - (hi - lo) / 3.0;
            if (work(u) < work(v)) {
                lo = u; // loại phần có giá trị nhỏ hơn
            } else {
                hi = v;
            }
        }

        System.out.printf("%.8f%n", work(lo));
    }
}
