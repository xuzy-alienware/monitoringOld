create table stock_current(
  code char(6) not null,
  trade_day int(11) not null,
  trade_time int(11) not null,
  price1 decimal(6, 2) not null,
  price2 decimal(6, 2) not null,
  price3 decimal(6, 2) not null,
  price4 decimal(6, 2) not null,
  volume int(11) not null,
  amount decimal(13, 2) not null,
  average decimal(7, 3) not null,
  create_time timestamp default CURRENT_TIMESTAMP,
  UNIQUE KEY `code_day_time` (`code`,`trade_day`, `trade_time`)
)