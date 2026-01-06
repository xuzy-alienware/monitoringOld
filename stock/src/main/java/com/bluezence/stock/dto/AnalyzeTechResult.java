package com.bluezence.stock.dto;

import lombok.Data;

@Data
public class AnalyzeTechResult {

    private String code;
    private String name;
    private Integer trade_day;

    public AnalyzeTechResult() {}

    public AnalyzeTechResult(String code, String name, Integer trade_day) {
        this.code = code;
        this.name = name;
        this.trade_day = trade_day;
    }

    @Override
    public String toString() {
        return code + "_" + name + "_" + trade_day;
    }
}
