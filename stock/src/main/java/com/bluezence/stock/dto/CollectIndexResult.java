package com.bluezence.stock.dto;

import lombok.Data;

import java.util.Map;

@Data
public class CollectIndexResult {

    private Integer rc;

    private Integer rt;

    private Long svr;

    private Integer lt;

    private Integer full;

    private String dlmkts;

    private Map<String, Object> data;

}
