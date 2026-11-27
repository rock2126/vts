CREATE OR REPLACE VIEW view_symbol_path
AS
select s.*,
concat_ws('/',sg10.group_name,sg9.group_name,sg8.group_name,sg7.group_name,sg6.group_name,
sg5.group_name,sg4.group_name,sg3.group_name,sg2.group_name,sg1.group_name,s.symbol) AS symbol_path
from trade_symbols s
left join trade_symbol_group sg1 on s.symbol_group_id = sg1.id
left join trade_symbol_group sg2 on sg1.parent_id = sg2.id
left join trade_symbol_group sg3 on sg2.parent_id = sg3.id
left join trade_symbol_group sg4 on sg3.parent_id = sg4.id
left join trade_symbol_group sg5 on sg4.parent_id = sg5.id
left join trade_symbol_group sg6 on sg5.parent_id = sg6.id
left join trade_symbol_group sg7 on sg6.parent_id = sg7.id
left join trade_symbol_group sg8 on sg7.parent_id = sg8.id
left join trade_symbol_group sg9 on sg8.parent_id = sg9.id
left join trade_symbol_group sg10 on sg9.parent_id = sg10.id;
