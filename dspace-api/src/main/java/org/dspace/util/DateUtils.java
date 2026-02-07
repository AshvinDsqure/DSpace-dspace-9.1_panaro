/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.util;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;

public class DateUtils {
    private static String startOfWeek;
    private static String endOfWeek;
    private static String startOfMonth;
    private static String endOfMonth;
    private static String startOfYear;
    private static String endOfYear;

    public DateUtils() {
        LocalDate today = LocalDate.now();
        LocalDate startOfWeek = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate endOfWeek = today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));

        this.startOfWeek = startOfWeek.toString();
        this.endOfWeek = endOfWeek.toString();
        LocalDate startOfMonth = today.with(TemporalAdjusters.firstDayOfMonth());
        LocalDate endOfMonth = today.with(TemporalAdjusters.lastDayOfMonth());
        this.startOfMonth = startOfMonth.toString();
        this.endOfMonth = endOfMonth.toString();
        LocalDate startOfYear = today.with(TemporalAdjusters.firstDayOfYear());
        LocalDate endOfYear = today.with(TemporalAdjusters.lastDayOfYear());
        this.startOfYear = startOfYear.toString();
        this.endOfYear = endOfYear.toString();
    }

    public static void main(String[] args) {
        System.out.println(" getStartDateOFWeek:::::" + DateUtils.getStartDateOFWeek());
        System.out.println(" getEndDateOFWeek:::" + DateUtils.getEndDateOFWeek());
        System.out.println(" getStartDateOFMonth::" + getStartDateOFMonth());
        System.out.println(" getEndDateOFMonth::::::w::::" + getEndDateOFMonth());
        System.out.println(" getStartDateOFYears::::" + DateUtils.getStartDateOFYears());
        System.out.println(" getEndDateOFYears::" + DateUtils.getEndDateOFYears());

        //   System.out.println(" start date:::::y:::::"+DateUtils.getWeekDates(0));
        // System.out.println(" start date:::::y:::::"+DateUtils.getMonthDates(1));
        // System.out.println(" start date:::::y:::::"+DateUtils.getYearDates(2));

    }

    public static String getStartDateOFWeek() {
        LocalDate today = LocalDate.now();
        LocalDate oneWeekBefore = today.minusWeeks(1);
        return oneWeekBefore.toString();
    }

    public static String getEndDateOFWeek() {
        LocalDate today = LocalDate.now();
        return today.toString();
    }

    public static String getStartDateOFMonth() {
        LocalDate today = LocalDate.now();
        LocalDate oneMonthBefore = today.minusMonths(1);
        return oneMonthBefore.toString();
    }

    public static String getEndDateOFMonth() {
        LocalDate today = LocalDate.now();
        return today.toString();
    }

    public static String getStartDateOFYears() {
        LocalDate today = LocalDate.now();
        LocalDate oneYearBefore = today.minusYears(1);
        return oneYearBefore.toString();
    }

    public static String getEndDateOFYears() {
        LocalDate today = LocalDate.now();
        return today.toString();
    }

    public static List<String> getWeekDates(int offset) {
        List<String> weekDates = new ArrayList<>();

        // Formatter to get the desired date format
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd yyyy");

        // Get the current date and move it 7 days back (offset should typically be 0 to get the previous 7 days)
        LocalDate startDate = LocalDate.now().plusDays(offset - 7);

        // Add 8 days starting from the 7th day before the current date
        for (int i = 0; i < 8; i++) {
            weekDates.add(startDate.plusDays(i).format(formatter));
        }

        return weekDates;
    }


    public static List<String> getMonthDates(int offset) {
        List<String> monthDates = new ArrayList<>();

        // Formatter to get the desired date format
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd yyyy");

        // Get the current date
        LocalDate startDate = LocalDate.now().plusMonths(-1 * offset); // Adjust based on the offset (1 month ago)

        // Add dates for a full month
        while (!startDate.isAfter(LocalDate.now())) {
            monthDates.add(startDate.format(formatter));

            // Skipping some dates by adding a varying number of days, e.g., 2-day intervals
            startDate = startDate.plusDays(1 + (startDate.getDayOfMonth() % 2));
        }

        return monthDates;
    }

    public static List<String> getYearDates(int offset) {
        List<String> dateList = new ArrayList<>();

        // Formatter to get the desired date format
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd yyyy");

        LocalDate startDate;

        // Check if the offset is 2 to generate year-long data
        if (offset == 2) {
            // Get the date one year before today
            startDate = LocalDate.now().minusYears(1);
        } else if (offset == 1) {
            // Get the date one month before today
            startDate = LocalDate.now().minusMonths(1);
        } else {
            // Get the date one week before today
            startDate = LocalDate.now().minusDays(7);
        }

        // Add dates up to the current date
        while (!startDate.isAfter(LocalDate.now())) {
            dateList.add(startDate.format(formatter));

            // Here, you can choose the interval for adding dates
            // For example, add every day: startDate = startDate.plusDays(1);
            // Or for custom intervals, add some logic like this
            startDate = startDate.plusDays(1);  // Use 1 to include every date, or modify for skipping
        }

        return dateList;
    }
    public static  String getDateRange(Integer datetype){
        try {
            if(datetype==0) {
                String modifiedDate = getStartDateOFWeek().replace("-", "_");
                String modifiedDate2 = getEndDateOFWeek().replace("-", "_");
                String date = modifiedDate + "_To_" + modifiedDate2;
                return date;
            }else if(datetype==1){
                String modifiedDate = getStartDateOFMonth().replace("-", "_");
                String modifiedDate2 = getEndDateOFMonth().replace("-", "_");
                String date = modifiedDate + "_To_" + modifiedDate2;
                return date;
            }else if(datetype==2){
                String modifiedDate = getStartDateOFYears().replace("-", "_");
                String modifiedDate2 = getEndDateOFYears().replace("-", "_");
                String date = modifiedDate + "_To_" + modifiedDate2;
                return date;
            }else{
                return "noDate";
            }
        }catch (Exception e){
            e.printStackTrace();
            return null;
        }
    }

    public static List<String> getLableDate(int offset) {

        if (offset == 0) {
            return getWeekDates(offset);
        } else if (offset == 1) {
            return getMonthDates(offset);
        } else if (offset == 2) {
            return getYearDates(offset);
        } else {
            return getWeekDates(0);
        }
    }
}
