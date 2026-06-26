package com.meupet.app.util;
import android.app.DatePickerDialog;
import android.content.Context;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
public class DateUtils {
    private static final String DATE_FORMAT = "dd/MM/yyyy";
    public static String formatDate(long timestamp) {
        if (timestamp == 0L)
            return "";
        SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT, Locale.getDefault());
        return sdf.format(new Date(timestamp));
    }
    public static long parseDate(String dateStr) {
        if (dateStr == null || dateStr.isEmpty())
            return 0L;
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT, Locale.getDefault());
            Date date = sdf.parse(dateStr);
            return date != null ? date.getTime() : 0L;
        } catch (Exception e) {
            return 0L;
        }
    }
    public static boolean isDateInFuture(long timestamp) {
        return timestamp > System.currentTimeMillis();
    }
    public interface OnDateSelectedListener {
        void onDateSelected(long timestamp);
    }
    public static void showDatePicker(Context context, OnDateSelectedListener listener) {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(
                context,
                (view, year, month, dayOfMonth) -> {
                    Calendar selected = Calendar.getInstance();
                    selected.set(year, month, dayOfMonth, 0, 0, 0);
                    selected.set(Calendar.MILLISECOND, 0);
                    listener.onDateSelected(selected.getTimeInMillis());
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH));
        dialog.show();
    }
}
