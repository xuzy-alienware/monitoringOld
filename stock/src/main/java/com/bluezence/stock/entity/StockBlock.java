package com.bluezence.stock.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@TableName("stock_business")
public class StockBlock {

    @JsonProperty("f1")
    private int f1; // 2

    @JsonProperty("f2")
    private double priceLast; // 最新价

    @JsonProperty("f3")
    private double increasePercent; // 涨幅

    @JsonProperty("f4")
    private double increaseAmount; // 涨跌额

    @JsonProperty("f5")
    private long tradeVolume; // 成交量

    @JsonProperty("f6")
    private double tradeAmount; // 成交额

    @JsonProperty("f7")
    private int f7;

    @JsonProperty("f8")
    private int turnoverRate; // 换手率

    @JsonProperty("f9")
    private double f9;  //

    @JsonProperty("f10")
    private double amountPercent; // 量比

    @JsonProperty("f11")
    private double f11; //

    @JsonProperty("f12")
    private String code;

    @JsonProperty("f13")
    private int f13;  // 90

    @JsonProperty("f14")
    private String name; // 板块名称

    @JsonProperty("f15")
    private double priceMax; // 最高价

    @JsonProperty("f16")
    private double priceMin; // 最低价

    @JsonProperty("f17")
    private double priceOpen; // 今开

    @JsonProperty("f18")
    private double priceClose; // 今收

    @JsonProperty("f20")
    private long marketValueClose;  // 总市值

    @JsonProperty("f21")
    private long flowValue; // 流值

    @JsonProperty("f22")
    private String f22; //

    @JsonProperty("f23")
    private String f23;

    @JsonProperty("f24")
    private String f24;

    @JsonProperty("f25")
    private double f25;

    @JsonProperty("f26")
    private long f26;

    @JsonProperty("f33")
    private int f33; // 0

    @JsonProperty("f62")
    private long mainFlowIn; // 主力净流入

    @JsonProperty("f104")
    private int upCount; // 上涨家数

    @JsonProperty("f105")
    private int downCount; // 下跌家数

    @JsonProperty("f107")
    private int f107; // 5

    @JsonProperty("f115")
    private String f115; // -

    @JsonProperty("f124")
    private long f124; //

    @JsonProperty("f128")
    private String upFirstName; // 领涨股票名称

    @JsonProperty("f140")
    private String upFirstCode; // 领涨股票代码

    @JsonProperty("f141")
    private int upFirstMarket; // 领涨股票市场

    @JsonProperty("f136")
    private double upFirstIncreasePercent; // 领涨股票涨幅

    @JsonProperty("f152")
    private int f152;  // 2

    @JsonProperty("f207")
    private String downFirstName; // 涨幅最低股票名称

    @JsonProperty("f208")
    private String downFirstCode; // 涨幅最低股票代码

    @JsonProperty("f209")
    private int downFirstMarket; // 涨幅最低股票市场

    @JsonProperty("f222")
    private double downFirstIncreasePercent; // 涨幅最低股票涨幅

}
