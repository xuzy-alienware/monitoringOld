package com.bluezence.stock.utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class DateUtil {

    public static final String DATE_CN = "yyyy-MM-dd HH:mm:ss";
    public static final String DATE_SIMPLE_CN = "yyyyMMdd HHmmss";
    public static final String DATE_YYYYMMDD = "yyyyMMdd";
    public static final String DATE_YYYYMMDD2 = "yyyy-MM-dd";
    public static final String DATE_TIME = "HHmmss";

    public static List<Integer> tradeDays = null;

    public static String getDateCN() {
        SimpleDateFormat sdf = new SimpleDateFormat(DATE_CN);
        return sdf.format(new Date());
    }

    public static String getCurrentDateStr() {
        SimpleDateFormat sdf = new SimpleDateFormat(DATE_YYYYMMDD);
        return sdf.format(new Date());
    }

    public static String getCurrentDateStr2() {
        SimpleDateFormat sdf = new SimpleDateFormat(DATE_YYYYMMDD2);
        return sdf.format(new Date());
    }

    public static String getCurrentDateStr2(String tradeDay, String sourceFormat, String targetFormat) throws ParseException {
        SimpleDateFormat source = new SimpleDateFormat(sourceFormat);
        SimpleDateFormat targer = new SimpleDateFormat(targetFormat);
        return targer.format(source.parse(tradeDay));
    }

    public static boolean betweenCalendar(String begin, String end) {
        SimpleDateFormat df = new SimpleDateFormat("HH:mm");
        Date nowTime;
        Date beginTime;
        Date endTime;
        try {
            nowTime = df.parse(df.format(new Date()));;
            beginTime = df.parse(begin);
            endTime = df.parse(end);
        } catch (Exception e) {
            return false;
        }
        if (nowTime.getTime() == beginTime.getTime() || nowTime.getTime() == endTime.getTime()) {
            return true;
        }

        Calendar date = Calendar.getInstance();
        date.setTime(nowTime);

        Calendar beginCalendar = Calendar.getInstance();
        beginCalendar.setTime(beginTime);

        Calendar endCalendar = Calendar.getInstance();
        endCalendar.setTime(endTime);

        if (date.after(beginCalendar) && date.before(endCalendar)) {
            return true;
        } else {
            return false;
        }
    }

}
