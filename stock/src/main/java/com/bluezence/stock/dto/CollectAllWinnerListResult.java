package com.bluezence.stock.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class CollectAllWinnerListResult {

    private Integer count;

    private List<Map<String, Object>> data;

    private Integer pages;

}
