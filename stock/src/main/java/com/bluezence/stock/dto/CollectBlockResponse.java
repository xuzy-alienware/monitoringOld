package com.bluezence.stock.dto;

import lombok.Data;

@Data
public class CollectBlockResponse {

    private int rc;

    private int rt;

    private long svr;

    private int lt;

    private int full;

    private String dlmkts;

    private CollectBlockResults data;

}
