package com.hhp227.knu_minigroup.helper;

import android.annotation.SuppressLint;
import android.content.Context;
import android.text.TextUtils;

import com.hhp227.knu_minigroup.R;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

public class DateUtil {
    @SuppressLint("SimpleDateFormat")
    private static final DateFormat dateFormat = new SimpleDateFormat("yyyy.MM.dd a h:mm:ss");

    public static long getTimeStamp(String dateString) throws ParseException {
        Date date = dateFormat.parse(dateString);
        return date != null ? date.getTime() : 0;
    }

    public static String getDateString(long timeStamp) {
        return dateFormat.format(timeStamp);
    }

    // 회원관리 표의 좁은 칸에 맞춘 짧은 형식 (예: 2026.12.25 15:04)
    @SuppressLint("SimpleDateFormat")
    public static String getShortDateTimeString(long timeStamp) {
        return new SimpleDateFormat("yyyy.MM.dd HH:mm").format(timeStamp);
    }

    public static String getCalendarStamp(String dateStr) {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
        String timestamp = "";

        try {
            Date date = format.parse(dateStr);
            format = new SimpleDateFormat("dd");
            String date1 = format.format(date);
            timestamp = date1;
        } catch (ParseException e) {
            e.printStackTrace();
        }

        return timestamp;
    }

    // 타임 제네레이터
    public static String getPeriodTime(Context context, String strDate) {
        DateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        SimpleDateFormat sdf = new SimpleDateFormat(context.getResources().getString(R.string.format_date2));
        Date date;

        df.setTimeZone(TimeZone.getDefault());
        if (TextUtils.isEmpty(strDate))
            return "";
        try {
            date = df.parse(strDate);
        } catch (ParseException e) {
            e.printStackTrace();
            return "";
        }
        assert date != null;
        return sdf.format(date);
    }

    // 알림 목록의 경과 시간 (예: 5분 전). 일주일이 지나면 날짜로 표시한다
    @SuppressLint("SimpleDateFormat")
    public static String getRelativeTime(long timeStamp) {
        long minutes = (System.currentTimeMillis() - timeStamp) / 60000;

        if (minutes < 1) {
            return "방금 전";
        } else if (minutes < 60) {
            return minutes + "분 전";
        } else if (minutes < 60 * 24) {
            return minutes / 60 + "시간 전";
        } else if (minutes < 60 * 24 * 7) {
            return minutes / (60 * 24) + "일 전";
        }
        return new SimpleDateFormat("yyyy.MM.dd").format(timeStamp);
    }
}