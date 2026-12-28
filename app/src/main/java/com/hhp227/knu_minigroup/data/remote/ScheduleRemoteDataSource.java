package com.hhp227.knu_minigroup.data.remote;

import android.text.TextUtils;
import android.util.Log;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.hhp227.knu_minigroup.app.AppController;
import com.hhp227.knu_minigroup.app.EndPoint;
import com.hhp227.knu_minigroup.helper.Callback;
import net.htmlparser.jericho.Element;
import net.htmlparser.jericho.HTMLElementName;
import net.htmlparser.jericho.Source;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ScheduleRemoteDataSource {
    // 일정 문구에 적힌 날짜 (예: "정시모집 원서접수 (1.4.~1.7.)"의 1.4와 1.7)
    private static final Pattern DATE_PATTERN = Pattern.compile("(\\d{1,2})\\.\\s*(\\d{1,2})");

    public void getDCShuttleSchedule(Callback callback) {
        StringRequest stringRequest = new StringRequest(Request.Method.GET, EndPoint.URL_SHUTTLE.replace("{SHUTTLE}", "map03"), new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                List<Map<String, String>> shuttleList = new ArrayList<>();
                Source source = new Source(response);

                for (int a = 0; a < 3; a++) {
                    Element table = source.getAllElements(HTMLElementName.TABLE).get(a);
                    List<Element> trs = table.getAllElements(HTMLElementName.TR);

                    for (int i = 0, j = -1; i < trs.size(); i++, j++) {
                        try {
                            Map<String, String> map1 = new HashMap<>();
                            Map<String, String> map2 = new HashMap<>();
                            Element col1 = trs.get(i).getAllElements(HTMLElementName.TH).get(0);

                            map1.put("col1", col1.getTextExtractor().toString());
                            if (i != 0) {
                                Element col2 = trs.get(i).getAllElements(HTMLElementName.TD).get(0);
                                map1.put("col2", col2.getTextExtractor().toString());
                                shuttleList.add(a == 0 ? j : shuttleList.size(), map1);
                                col1 = trs.get(i).getAllElements(HTMLElementName.TH).get(1);
                                col2 = trs.get(i).getAllElements(HTMLElementName.TD).get(1);
                                map2.put("col1", col1.getTextExtractor().toString());
                                map2.put("col2", col2.getTextExtractor().toString());
                                if (!TextUtils.isEmpty(col1.getTextExtractor().toString()) || !TextUtils.isEmpty(col2.getTextExtractor().toString()))
                                    shuttleList.add(shuttleList.size(), map2);
                            } else
                                shuttleList.add(a == 0 ? i : shuttleList.size(), map1);
                        } catch (Exception e) {
                            callback.onFailure(e);
                        }
                    }
                }
                callback.onSuccess(shuttleList);
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                callback.onFailure(error);
            }
        });

        callback.onLoading();
        AppController.getInstance().addToRequestQueue(stringRequest);
    }

    public void getSCShuttleSchedule(Callback callback) {
        StringRequest stringRequest = new StringRequest(Request.Method.GET, EndPoint.URL_SHUTTLE.replace("{SHUTTLE}", "map03_02"), new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                ArrayList<HashMap<String, String>> shuttleList = new ArrayList<>();
                Source source = new Source(response);
                Element table = source.getAllElements(HTMLElementName.TABLE).get(0);
                List<Element> thList = table.getFirstElement(HTMLElementName.TR).getAllElements(HTMLElementName.TH);
                List<String> result = new ArrayList<>();

                for (int i = 1; i < table.getAllElements(HTMLElementName.TR).size(); i++) {
                    Element TR = table.getAllElements(HTMLElementName.TR).get(i);
                    HashMap<String, String> map = new HashMap<>();
                    Element Col1 = TR.getAllElements(HTMLElementName.TD).get(0);
                    Element Col2 = TR.getAllElements(HTMLElementName.TD).get(1);
                    Element Col3 = TR.getAllElements(HTMLElementName.TD).get(2);
                    Element Col4 = TR.getAllElements(HTMLElementName.TD).get(3);
                    Element Col5 = TR.getAllElements(HTMLElementName.TD).get(4);
                    Element Col6 = TR.getAllElements(HTMLElementName.TD).get(5);

                    map.put("col1", String.valueOf(i));
                    map.put("col2", (Col1).getContent().toString());
                    map.put("col3", (Col2).getContent().toString());
                    map.put("col4", (Col3).getContent().toString());
                    map.put("col5", (Col4).getContent().toString());
                    map.put("col6", (Col5).getContent().toString());
                    map.put("col7", (Col6).getContent().toString());
                    shuttleList.add(map);
                }
                for (Element element : thList) {
                    result.add(element.getTextExtractor().toString());
                }
                callback.onSuccess(new AbstractMap.SimpleEntry<>(shuttleList, result));
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                callback.onFailure(error);
            }
        });

        callback.onLoading();
        AppController.getInstance().addToRequestQueue(stringRequest);
    }

    // 선택한 달에 걸쳐 있는 학사일정을 가져온다
    public void getAcademicSchedule(int year, int month, Callback callback) {
        String endPoint = EndPoint.URL_SCHEDULE.replace("{YEAR}", String.valueOf(year));
        StringRequest stringRequest = new StringRequest(Request.Method.GET, endPoint, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                try {
                    callback.onSuccess(parseSchedule(response, month));
                } catch (Exception e) {
                    Log.e("ScheduleRemoteDataSource", "학사일정 형식 오류: " + endPoint, e);
                    callback.onFailure(new Exception("학사일정을 불러오지 못했습니다."));
                }
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                callback.onFailure(error);
            }
        });

        callback.onLoading();
        AppController.getInstance().addToRequestQueue(stringRequest);
    }

    // 1년치 일정이 <li><span class="day">01.04(월)</span>시무식 (1.4.)</li> 형태로 내려온다. 이 중 선택한 달에 걸쳐 있는 일정만 고른다
    private static List<Map<String, String>> parseSchedule(String response, int month) {
        List<Map<String, String>> list = new ArrayList<>();
        Element calendar = new Source(response.substring(response.indexOf("<div id=\"calendar\""))).getElementById("calendar");

        for (Element li : calendar.getAllElements(HTMLElementName.LI)) {
            Element day = li.getFirstElementByClass("day");

            if (day != null) {
                String start = day.getTextExtractor().toString().substring(0, 5);
                String content = new Source(li.getSource().subSequence(day.getEnd(), li.getEndTag().getBegin())).getTextExtractor().toString();
                String end = getEndDate(start, content);
                int startMonth = Integer.parseInt(start.substring(0, 2));
                int endMonth = Integer.parseInt(end.substring(0, 2));

                // 해를 넘기는 일정(12.28 ~ 01.04)은 끝나는 달이 더 작다
                if (startMonth == month || startMonth < month && month <= endMonth) {
                    Map<String, String> map = new HashMap<>();

                    map.put("date", start.equals(end) ? start : start + " ~ " + end);
                    map.put("content", content);
                    list.add(map);
                }
            }
        }
        return list;
    }

    // 끝나는 날은 따로 내려오지 않으므로 기간(~)이 적힌 문구의 마지막 날짜를 쓴다
    private static String getEndDate(String start, String content) {
        String end = start;

        if (content.contains("~")) {
            Matcher matcher = DATE_PATTERN.matcher(content);

            while (matcher.find()) {
                end = String.format(Locale.US, "%02d.%02d", Integer.parseInt(matcher.group(1)), Integer.parseInt(matcher.group(2)));
            }
        }
        return end;
    }
}
