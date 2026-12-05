package com.studentspend.util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

import org.springframework.stereotype.Component;

/**
 * Formats BDT values consistently across Thymeleaf templates. Whole amounts are
 * shown without decimals; paisa values keep two decimal places.
 */
@Component("money")
public class MoneyFormatter {

    public String format(Double amount) {
        return "৳" + plain(amount);
    }

    public String plain(Double amount) {
        if (amount == null) {
            return "0";
        }
        double rounded = Math.round(amount * 100.0) / 100.0;
        boolean whole = Math.abs(rounded - Math.rint(rounded)) < 0.0001;
        DecimalFormatSymbols symbols = DecimalFormatSymbols.getInstance(Locale.US);
        DecimalFormat formatter = new DecimalFormat(whole ? "#,##0" : "#,##0.00", symbols);
        return formatter.format(rounded);
    }
}
