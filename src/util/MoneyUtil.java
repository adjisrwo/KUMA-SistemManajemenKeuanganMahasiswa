package util;

public class MoneyUtil {

    /** Format angka jadi "Rp 1.250.000" */
    public static String rupiah(long n) {
        if (n < 0) {
            return "- Rp " + String.format("%,d", -n).replace(',', '.');
        }
        return "Rp " + String.format("%,d", n).replace(',', '.');
    }

    /** Format singkat: 1250000 -> "1,25 jt" */
    public static String rupiahShort(long n) {
        if (n >= 1_000_000_000) return String.format("%.1f M", n / 1_000_000_000.0);
        if (n >= 1_000_000)     return String.format("%.2f jt", n / 1_000_000.0);
        if (n >= 1_000)         return String.format("%.0f rb", n / 1_000.0);
        return String.valueOf(n);
    }

    /**
     * Parse input user -> angka.
     * "10000", "10.000", "Rp 10.000" -> 10000
     */
    public static long parse(String s) {
        if (s == null || s.isBlank()) throw new IllegalArgumentException("Nominal tidak boleh kosong");
        String clean = s.trim()
                .replaceAll("(?i)rp", "")
                .replace(".", "")
                .replace(",", "")
                .replace(" ", "");
        if (clean.isEmpty()) throw new IllegalArgumentException("Nominal tidak valid");
        try {
            return Long.parseLong(clean);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Nominal harus berupa angka. Contoh: 50000");
        }
    }
}