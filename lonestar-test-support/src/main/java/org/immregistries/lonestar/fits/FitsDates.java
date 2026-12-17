package org.immregistries.lonestar.fits;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

/******************************************************************************/
/* FitsDates.java                                                             */
/*                                                                            */
/* Parses and formats dates used by the FITS test adapter.                    */
/******************************************************************************/
public final class FitsDates {
    /**************************************************************************/
    /* Initializes fits dates state from the supplied values.                 */
    /**************************************************************************/
    private FitsDates() {
    }

    /**************************************************************************/
    /* Parses source text into the component data model.                      */
    /**************************************************************************/
    public static Date parse(String value) {
        try {
            return format().parse(value);
        } catch (ParseException exception) {
            throw new IllegalArgumentException("Not a yyyy-MM-dd date: " + value, exception);
        }
    }

    /**************************************************************************/
    /* Formats a value for output.                                            */
    /**************************************************************************/
    public static String format(Date value) {
        return value == null ? null : format().format(value);
    }

    /**************************************************************************/
    /* Formats a value for output.                                            */
    /**************************************************************************/
    private static SimpleDateFormat format() {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
        format.setLenient(false);
        return format;
    }
}