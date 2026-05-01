package util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class DateUtil {

    private static final Locale ID = new Locale("id", "ID");

    public static final DateTimeFormatter FMT_ISO    = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    public static final DateTimeFormatter FMT_DISPLAY= DateTimeFormatter.ofPattern("dd MMM yyyy", ID);
    public static final DateTimeFormatter FMT_MONTH  = DateTimeFormatter.ofPattern("MMMM yyyy", ID);
    public static final DateTimeFormatter FMT_SHORT  = DateTimeFormatter.ofPattern("dd/MM/yy");

    public static String toDisplay(LocalDate d)  { return d == null ? "-" : d.format(FMT_DISPLAY); }
    public static String toIso(LocalDate d)      { return d == null ? "" : d.format(FMT_ISO); }
    public static String toMonthYear(LocalDate d){ return d == null ? "" : d.format(FMT_MONTH); }

    public static LocalDate parseIso(String s)   { return LocalDate.parse(s, FMT_ISO); }

    /** Hitung sisa hari di bulan ini dari tanggal tertentu */
    public static long sisaHariBulanIni(LocalDate from) {
        LocalDate lastDay = from.withDayOfMonth(from.lengthOfMonth());
        return java.time.temporal.ChronoUnit.DAYS.between(from, lastDay) + 1;
    }
}