package com.hhp227.knu_minigroup.data.remote;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.hhp227.knu_minigroup.app.AppController;
import com.hhp227.knu_minigroup.app.EndPoint;
import com.hhp227.knu_minigroup.dto.SeatItem;
import com.hhp227.knu_minigroup.helper.Callback;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class SeatRemoteDataSource {
    /**
     * 도서관 열람실별 좌석 현황.
     *
     * @param campusId 1이면 대구, 2면 상주
     */
    public void getSeatList(String campusId, Callback callback) {
        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.GET, EndPoint.URL_KNULIBRARY_SEAT.replace("{ID}", campusId), null, new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {
                try {
                    callback.onSuccess(parseSeatList(response));
                } catch (JSONException e) {
                    callback.onFailure(e);
                }
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                callback.onFailure(error);
            }
        });

        callback.onLoading();
        AppController.getInstance().addToRequestQueue(jsonObjectRequest);
    }

    private List<SeatItem> parseSeatList(JSONObject response) throws JSONException {
        List<SeatItem> seatItemList = new ArrayList<>();
        JSONArray jsonArray = response.getJSONObject("data").getJSONArray("list");

        for (int i = 0; i < jsonArray.length(); i++) {
            JSONObject data = jsonArray.getJSONObject(i);
            int id = data.getInt("id");
            String name = data.getString("name");
            int total = data.getInt("total");
            int occupied = data.getInt("occupied");
            boolean isActive = data.optBoolean("isActive", true);

            seatItemList.add(new SeatItem(id, name, total, occupied, isActive));
        }
        return seatItemList;
    }
}
