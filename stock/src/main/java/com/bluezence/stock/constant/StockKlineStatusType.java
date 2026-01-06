package com.bluezence.stock.constant;

public enum StockKlineStatusType {

    MorningCross(1, "早晨十字星"),
    MorningStar(2, "早晨之星"),
    GoodFriends(3, "好友反攻"),
    Dawn(4, "曙光初现"),
    RisingSun(5, "旭日东升");

    private Integer code;

    private String name;

    StockKlineStatusType(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
