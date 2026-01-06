package com.bluezence.stock.enums;

import lombok.Getter;

@Getter
public enum ReferenceEnum {

    COMPANY_CODE("f12"),
    COMPANY_MARKET("f13"),
    COMPANY_NAME("f14");

    String alias;

    ReferenceEnum(String alias) {
        this.alias = alias;
    }



}
