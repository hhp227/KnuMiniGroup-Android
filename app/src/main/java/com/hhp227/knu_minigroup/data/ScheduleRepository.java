package com.hhp227.knu_minigroup.data;

import com.hhp227.knu_minigroup.data.remote.ScheduleRemoteDataSource;
import com.hhp227.knu_minigroup.dto.User;
import com.hhp227.knu_minigroup.helper.Callback;

public class ScheduleRepository {
    private final ScheduleRemoteDataSource mScheduleRemoteDataSource = new ScheduleRemoteDataSource();

    public void getDCShuttleSchedule(Callback callback) {
        mScheduleRemoteDataSource.getDCShuttleSchedule(callback);
    }

    public void getSCShuttleSchedule(Callback callback) {
        mScheduleRemoteDataSource.getSCShuttleSchedule(callback);
    }

    public void getAcademicSchedule(int year, int month, Callback callback) {
        mScheduleRemoteDataSource.getAcademicSchedule(year, month, callback);
    }

    public void getGroupSchedule(String groupKey, int year, int month, Callback callback) {
        mScheduleRemoteDataSource.getGroupSchedule(groupKey, year, month, callback);
    }

    public void addGroupSchedule(String groupKey, User user, String content, String startDate, String endDate, Callback callback) {
        mScheduleRemoteDataSource.addGroupSchedule(groupKey, user, content, startDate, endDate, callback);
    }

    public void removeGroupSchedule(String groupKey, String scheduleKey, Callback callback) {
        mScheduleRemoteDataSource.removeGroupSchedule(groupKey, scheduleKey, callback);
    }
}
