package com.hhp227.knu_minigroup.data;

import com.hhp227.knu_minigroup.data.remote.SeatRemoteDataSource;
import com.hhp227.knu_minigroup.helper.Callback;

public class SeatRepository {
    private final SeatRemoteDataSource mSeatRemoteDataSource = new SeatRemoteDataSource();

    public void getSeatList(String campusId, Callback callback) {
        mSeatRemoteDataSource.getSeatList(campusId, callback);
    }
}
