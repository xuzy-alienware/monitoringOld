package com.bluezence.stock.enums;

import lombok.Getter;

@Getter
public enum RemindType {
    MorningStar(1, "早晨之星"),
    MorningStarTwo(2, "早晨二颗星"),
    Dawn(3, "曙光初现"),
    RisingSun(4, "旭日东升"),
    GoodFriends(5, "好友反攻"),
    CrossHeadAndFoot(6, "穿头破脚"),
    PlierBottom(7, "钳子底"),
    TowerBottom(8, "塔形底"),
    CycleBottom(9, "圆底"),
    LowSideYang(10, "低位并排阳线"),
    LowFiveYang(11, "低位五阳线"),
    ThreeRedSoldiers(12, "红三兵"),
    RiseTwoStar(13, "上涨二颗星"),
    RiseThreeStar(14, "上涨三颗星"),
    RedBlackRed(15, "两红夹一黑"),
    Persistent(16, "持续上涨"),
    Amount(17, "成交量放量"),
    OneCrossThree(18, "一阳穿三线");

    private final int type;

    private final String name;

    RemindType(int type, String name) {
        this.type = type;
        this.name = name;
    }
}
