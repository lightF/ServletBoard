package com.board.dto;

public class PageDTO {
    public static final int SIZE = 10;
    private final int total, last, number;

    // 마지막 페이지의 유일한 글을 삭제하면 이전 페이지로 돌아간다.
    public PageDTO(int requested, int total) {
        this.total = total;
        last = Math.max(1, (int) Math.ceil(total / (double) SIZE));
        number = Math.min(requested, last);
    }

    public int getTotal() { return total; }
    public int getLast() { return last; }
    public int getNumber() { return number; }
    public int getOffset() { return (number - 1) * SIZE; }
    public int getStart() { return (number - 1) / 10 * 10 + 1; }
    public int getEnd() { return Math.min(last, getStart() + 9); }
}
