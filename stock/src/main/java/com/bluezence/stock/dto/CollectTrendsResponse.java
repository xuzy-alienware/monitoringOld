package com.bluezence.stock.dto;

import lombok.Data;

@Data
public class CollectTrendsResponse {

    private int full;

    private int lt;

    private int rc;

    private int rt;

    private long svr;

    private String dlmrks;

    private CollectTrendsResults data;
}
