package com.bluezence.stock.dto;

import lombok.Data;

@Data
public class CollectAllWinnerListResponse {

    private Integer code;

    private String message;

    private CollectAllWinnerListResult result;

    private Boolean success;

    private String version;

}
