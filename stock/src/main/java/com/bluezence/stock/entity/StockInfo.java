package com.bluezence.stock.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * <p>
 * 
 * </p>
 *
 * @author xuzhenyu
 * @since 2022-11-27
 */
@TableName("stock_info")
@Data
public class StockInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId
    private String code;

    private String name;

    private int market;

    private Boolean off;

}
