package com.bluezence.stock.constant;

public interface RequestConstant {

    int REQUEST_SUCCESS = NumberConstant.TWO_HUNDRED;

    String STOCK_INDEX = "https://push2his.eastmoney"
            + ".com/api/qt/stock/kline/get?cb=jQuery35108746398808738856_1705224802798&secid=%s"
            + ".%s&ut=fa5fd1943c7b386f172d6893dbfba10b&fields1=f1,f2,f3,f4,f5,f6&fields2=f51,f52,f53,f54,f55,f56,f57,"
            + "f58,f59,f60,f61"
            + "&klt=101&fqt=1&end=20500101&lmt=%s&_=1705224802801";

    String STOCK_COLLECT_HU_SHEN_BEI = "https://push2.eastmoney.com/api/qt/clist/get?np=1&fltt=1&invt=2&cb="
            + "jQuery371015544269359004037_%s&fs=m%%3A0%%2Bt%%3A6%%2Bf%%3A!2%%2Cm%%3A0%%2Bt%%3A80%%2Bf%%3A"
            + "!2%%2Cm%%3A1%%2Bt%%3A2%%2Bf%%3A!2%%2Cm%%3A1%%2Bt%%3A23%%2Bf%%3A!2%%2Cm%%3A0%%2Bt%%3A81%%2Bs%%3A262144%%2Bf%%3A!2&"
            + "fields=f12%%2Cf13%%2Cf14%%2Cf1%%2Cf2%%2Cf4%%2Cf3%%2Cf152%%2Cf5%%2Cf6%%2Cf7%%2Cf15%%2Cf18%%2Cf16%%2Cf17%%2Cf10%%2Cf8%%2Cf9%%2Cf23&fid=f3"
            + "&pn=%s&pz=%s&po=1&dect=1&ut=fa5fd1943c7b386f172d6893dbfba10b&wbp2u=%%7C0%%7C0%%7C0%%7Cweb&_=%s";

    public static void main(String[] args) {
        System.out.println(STOCK_COLLECT_HU_SHEN_BEI);
    }

    // 上证：m:1+t:2,m:1+t:23
    String STOCK_COLLECT_SHANGZHENG = "http://70.push2.eastmoney" +
            ".com/api/qt/clist/get?cb=jQuery1124005220345366839352_1669302117823&pn=%s&pz=%s&po=1&np=1&ut" +
            "=bd1d9ddb04089700cf9c27f6f7426281&fltt=2&invt=2&wbp2u=|0|0|0|web&fid=f3&fs=m:1+t:2,m:1+t:23&fields=f1," +
            "f2,f3,f4,f5,f6,f7,f8,f9,f10,f12,f13,f14,f15,f16,f17,f18,f20,f21,f23,f24,f25,f22,f11,f62,f128,f136,f115," +
            "f152&_=1669302118147";

    // 深证：m:0+t:6,m:0+t:80
    String STOCK_COLLECT_SHENZHENG = "http://70.push2.eastmoney" +
            ".com/api/qt/clist/get?cb=jQuery1124005220345366839352_1669302117823&pn=%s&pz=%s&po=1&np=1&ut" +
            "=bd1d9ddb04089700cf9c27f6f7426281&fltt=2&invt=2&wbp2u=|0|0|0|web&fid=f3&fs=m:0+t:6,m:0+t:80&fields=f1," +
            "f2,f3,f4,f5,f6,f7,f8,f9,f10,f12,f13,f14,f15,f16,f17,f18,f20,f21,f23,f24,f25,f22,f11,f62,f128,f136,f115," +
            "f152&_=1669302118124";

    // 北证：m:0+t:81+s:2048
    String STOCK_COLLECT_BEIZHENG = "http://70.push2.eastmoney" +
            ".com/api/qt/clist/get?cb=jQuery1124005220345366839352_1669302117825&pn=%s&pz=20&po=1&np=1&ut" +
            "=bd1d9ddb04089700cf9c27f6f7426281&fltt=2&invt=2&wbp2u=|0|0|0|web&fid=f3&fs=m:0+t:81+s:2048&fields=f1,f2," +
            "f3,f4,f5,f6,f7,f8,f9,f10,f12,f13,f14,f15,f16,f17,f18,f20,f21,f23,f24,f25,f22,f11,f62,f128,f136,f115," +
            "f152&_=1669302118868";

    /**
     * 单个公司的k线请求
     * {0}:market
     * {1}:code
     */
    String STOCK_KLINE = "http://push2his.eastmoney.com/api/qt/stock/kline/get?fields1=f1,f2,f3,f4,f5,f6,f7,f8,f9," +
            "f10,f11,f12,f13&fields2=f51,f52,f53,f54,f55,f56,f57,f58,f59,f60,f61&beg=0&end=20500101" +
            "&ut=fa5fd1943c7b386f172d6893dbfba10b&rtntype=6&secid=%s.%s&klt=101&fqt=1&cb=jsonp1669567021721";

    /**
     * 实盘
     * {0}:market
     * {1}:code
     */
    String STOCK_CURRENT = "http://push2his.eastmoney.com/api/qt/stock/trends2/get?fields1=f1,f2,f3,f4,f5,f6,f7,f8,f9," +
            "f10,f11,f12,f13&fields2=f51,f52,f53,f54,f55,f56,f57,f58&ut=fa5fd1943c7b386f172d6893dbfba10b" +
            "&secid=%s.%s&ndays=1&iscr=0&iscca=0&cb=jsonp1673179445004";

    /**
     * 采集行业
     * {0}：pageNum
     * {1}：pageSize
     * {2}：orderBy
     */
    String STOCK_COLLECT_BUSINESS = "http://18.push2.eastmoney.com/api/qt/clist/get?cb=jQuery112409469795467727062_" +
            "1673753515522&pn=%s&pz=%s&po=%s&np=1&ut=bd1d9ddb04089700cf9c27f6f7426281&fltt=2&invt=2&wbp2u=|0|0|0|web&" +
            "fid=f3&fs=m:90+t:2+f:!50&fields=f1,f2,f3,f4,f5,f6,f7,f8,f9,f10,f12,f13,f14,f15,f16,f17,f18,f20,f21,f23," +
            "f24,f25,f26,f22,f33,f11,f62,f128,f136,f115,f152,f124,f107,f104,f105,f140,f141,f207,f208,f209,f222&_=1673753515789";

    /**
     * 采集行业
     * {0}：pageNum
     * {1}：pageSize
     * {2}：orderBy
     */
    String STOCK_COLLECT_CONCEPT = "http://72.push2.eastmoney.com/api/qt/clist/get?cb=jQuery1124013811072935373891_" +
            "1673777897748&pn=%s&pz=%s&po=%s&np=1&ut=bd1d9ddb04089700cf9c27f6f7426281&fltt=2&invt=2&wbp2u=|0|0|0|web&" +
            "fid=f3&fs=m:90+t:3+f:!50&fields=f1,f2,f3,f4,f5,f6,f7,f8,f9,f10,f12,f13,f14,f15,f16,f17,f18,f20,f21,f23," +
            "f24,f25,f26,f22,f33,f11,f62,f128,f136,f115,f152,f124,f107,f104,f105,f140,f141,f207,f208,f209,f222&_=1673777897755";

    String STOCK_BLOCK_DETAIL = "https://89.push2.eastmoney.com/api/qt/clist/get?" +
            "cb=jQuery1124032883396628962447_1678476805918&pn=1&pz=5000&po=1&np=1&ut=bd1d9ddb04089700cf9c27f6f7426281" +
            "&fltt=2&invt=2&wbp2u=|0|0|0|web&fid=f3&fs=b:%s+f:!50" +
            "&fields=f1,f2,f3,f4,f5,f6,f7,f8,f9,f10,f12,f13,f14,f15,f16,f17,f18,f20,f21,f23,f24,f25,f22,f11,f62,f128,f136,f115,f152,f45&_=1678476805919";

    String STOCK_COLLECT_BUSINESS_NODES = "https://vip.stock.finance.sina.com.cn/quotes_service/api/json_v2" +
            ".php/Market_Center.getHQNodes";

    String STOCK_DIVIDE_COUNT = "https://vip.stock.finance.sina.com.cn/quotes_service/api/json_v2.php/Market_Center" +
            ".getHQNodeStockCount?node=%s";

    /**
     * {0}：pageNum
     * {1}：pageSize
     * {2}：bkcode
     */
    String STOCK_DIVIDE_DETAIL = "https://vip.stock.finance.sina.com.cn/quotes_service/api/json_v2.php/Market_Center" +
            ".getHQNodeData?page=%s&num=%s&sort=symbol&asc=1&node=%s&symbol=&_s_r_a=page";

    /**
     * 某只股票所有的龙虎榜
     */
    String STOCK_WINNER_LIST_ALL = "https://datacenter-web.eastmoney" +
            ".com/api/data/v1/get?callback=jQuery1123019064248844518739_1700061472567&reportName=RPT_LHB_BOARDDATE" +
            "&columns=SECURITY_CODE,TRADE_DATE,TR_DATE&filter=(SECURITY_CODE=\"%s\")" +
            "&pageNumber=1&pageSize=1000&sortTypes=-1&sortColumns=TRADE_DATE&source=WEB&client=WEB&_=1700061472568";

    /**
     * 龙虎榜买入
     *
     * 日期：2023-11-09
     * code
     */
    String STOCK_WINNER_LIST_BUYER = "https://datacenter-web.eastmoney" +
            ".com/api/data/v1/get?callback=jQuery112306523468495307909_1699550825521&reportName" +
            "=RPT_BILLBOARD_DAILYDETAILSBUY" +
            "&columns=ALL&filter=(TRADE_DATE='%s')(SECURITY_CODE=\"%s\")" +
            "&pageNumber=1&pageSize=50&sortTypes=-1" +
            "&sortColumns=BUY&source=WEB&client=WEB&_=1699550825523";

    /**
     * 龙虎榜卖出
     *
     * 日期：2023-11-09
     * code
     */
    String STOCK_WINNER_LIST_SELLER = "https://datacenter-web.eastmoney" +
            ".com/api/data/v1/get?callback=jQuery112306523468495307909_1699550825519&reportName" +
            "=RPT_BILLBOARD_DAILYDETAILSSELL&columns=ALL&filter=(TRADE_DATE='%s')" +
            "(SECURITY_CODE=\"%s\")&pageNumber=1&pageSize=50&sortTypes=-1&sortColumns=SELL&source=WEB&client" +
            "=WEB&_=1699550825524";

    String STOCK_COLLECT_HU_SHEN_BEI_COMMAND = "sh /home/bi/stock/collectRemind.sh %s %s";

    String STOCK_INDEX_COMMAND = "";

}
