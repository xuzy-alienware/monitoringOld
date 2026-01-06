package com.bluezence.stock.dto;

import lombok.Data;

import java.util.List;

@Data
public class CollectKlineResults {

    private String code;

    private String name;

    private int market;

    private int dktotal;

    private int decimal;

    private double preKPrice;

    private double prePrice;

    private int qtMiscType;

    private List<String> klines;

}
