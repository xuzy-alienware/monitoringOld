package com.bluezence.stock.dto;

import lombok.Data;

import java.util.Map;

@Data
public class CollectInfoResult {

    private Integer rc;

    private Integer rt;

    private Long svr;

    private Integer lt;

    private String dlmkts;

    private Map<String, Object> data;

}
