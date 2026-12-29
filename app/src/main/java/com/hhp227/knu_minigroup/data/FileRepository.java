package com.hhp227.knu_minigroup.data;

import android.net.Uri;

import com.hhp227.knu_minigroup.data.local.FileLocalDataSource;
import com.hhp227.knu_minigroup.helper.Callback;

public class FileRepository {
    private final FileLocalDataSource mFileLocalDataSource = new FileLocalDataSource();

    public void getFile(Uri uri, Callback callback) {
        mFileLocalDataSource.getFile(uri, callback);
    }
}
