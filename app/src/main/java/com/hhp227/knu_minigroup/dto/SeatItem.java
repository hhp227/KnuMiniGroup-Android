package com.hhp227.knu_minigroup.dto;

public class SeatItem {
    public int id;

    public String name;

    public int total;

    public int occupied;

    // 지금 이용할 수 있는 열람실인지
    public boolean isActive;

    public SeatItem(int id, String name, int total, int occupied, boolean isActive) {
        this.id = id;
        this.name = name;
        this.total = total;
        this.occupied = occupied;
        this.isActive = isActive;
    }
}
