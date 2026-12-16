package ro.ase.ie.g1097.data.local;

import androidx.room.TypeConverter;

import java.util.Date;

/**
 * SQLite has no date type. Room uses these two methods to store a Date as a number
 * (milliseconds since 1970) and to turn the number back into a Date when reading.
 */
public class Converters {

    @TypeConverter
    public static Long fromDate(Date date) {
        return date == null ? null : date.getTime();
    }

    @TypeConverter
    public static Date toDate(Long millis) {
        return millis == null ? null : new Date(millis);
    }
}
