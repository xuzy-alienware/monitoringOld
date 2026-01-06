package com.bluezence.stock.dto;

import com.bluezence.stock.entity.StockDivideDetail;
import lombok.Data;

import java.util.List;

@Data
public class CollectDivideDetailRequest {

    private String code;

    private List<StockDivideDetail> divideDetail;


}
