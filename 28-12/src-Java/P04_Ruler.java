/**
 * G2. Ruler (hard version) — Interactive + Binary Search
 *
 * Thước bí mật thiếu số x (2 ≤ x ≤ 999).
 * Query "? a b" → measured area = (a + [a>=x]) * (b + [b>=x])
 * Tìm x trong ≤ 7 queries.
 *
 * Ý tưởng: Query "? a b" với a < b cho 3 trường hợp:
 *   - x > b: result = a*b
 *   - a < x ≤ b: result = a*(b+1)
 *   - x ≤ a: result = (a+1)*(b+1)
 * → Mỗi query chia thành 3 phần → Ternary Search!
 * 3^7 = 2187 > 998 → đủ
 *
 * Độ phức tạp: O(7) queries mỗi test
 */
import java.util.Scanner;

public class P04_Ruler {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int t = sc.nextInt();

        while (t-- > 0) {
            int lo = 2, hi = 999;

            while (lo < hi) {
                // Chia [lo, hi] thành 3 phần
                int len = hi - lo + 1;
                int a = lo + len / 3 - 1;        // ranh giới 1/3
                int b = lo + 2 * len / 3 - 1;    // ranh giới 2/3
                if (a < 1) a = 1;
                if (b <= a) b = a + 1;
                if (b > 999) b = 999;

                System.out.println("? " + a + " " + b);
                System.out.flush();
                int result = sc.nextInt();
                if (result == -1) return;

                if (result == a * b) {
                    // x > b
                    lo = b + 1;
                } else if (result == (a + 1) * (b + 1)) {
                    // x ≤ a
                    hi = a;
                } else {
                    // a < x ≤ b
                    lo = a + 1;
                    hi = b;
                }
            }

            System.out.println("! " + lo);
            System.out.flush();
        }
    }
}
