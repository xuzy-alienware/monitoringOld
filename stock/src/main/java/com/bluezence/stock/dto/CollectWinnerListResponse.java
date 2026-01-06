package com.bluezence.stock.dto;

import lombok.Data;

@Data
public class CollectWinnerListResponse {

    private Integer code;

    private String message;

    private CollectWinnerListResult result;

    private Boolean success;

    private String version;

}
