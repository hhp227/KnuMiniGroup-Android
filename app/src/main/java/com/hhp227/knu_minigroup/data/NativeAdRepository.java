package com.hhp227.knu_minigroup.data;

import com.hhp227.knu_minigroup.data.remote.NativeAdRemoteDataSource;
import com.hhp227.knu_minigroup.helper.Callback;

public class NativeAdRepository {
    private final NativeAdRemoteDataSource mNativeAdRemoteDataSource = new NativeAdRemoteDataSource();

    public void getNativeAd(Callback callback) {
        mNativeAdRemoteDataSource.getNativeAd(callback);
    }
}
