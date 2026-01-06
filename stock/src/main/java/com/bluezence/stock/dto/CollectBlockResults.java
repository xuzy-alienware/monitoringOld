package com.bluezence.stock.dto;

import com.bluezence.stock.entity.StockBlock;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class CollectBlockResults {

    private int total;

    @JsonProperty("diff")
    private List<StockBlock> diff;

}
