package com.hhp227.knu_minigroup.viewmodel;

import com.hhp227.knu_minigroup.data.SeatRepository;
import com.hhp227.knu_minigroup.dto.SeatItem;
import com.hhp227.knu_minigroup.helper.Callback;

import java.util.List;

public class SangjuSeatViewModel extends ListViewModel<SeatItem> {
    private static final String CAMPUS_ID = "2";

    private final SeatRepository mSeatRepository;

    public SangjuSeatViewModel(SeatRepository seatRepository) {
        mSeatRepository = seatRepository;

        fetchDataTask(false);
    }

    public void refresh() {
        fetchDataTask(true);
    }

    private void fetchDataTask(boolean isRefresh) {
        mSeatRepository.getSeatList(CAMPUS_ID, new Callback() {
            @Override
            public <T> void onSuccess(T data) {
                setLoading(false);
                setItemList((List<SeatItem>) data);
            }

            @Override
            public void onFailure(Throwable throwable) {
                setLoading(false);
                setMessage(throwable.getMessage());
            }

            @Override
            public void onLoading() {
                setLoading(!isRefresh);
            }
        });
    }
}
