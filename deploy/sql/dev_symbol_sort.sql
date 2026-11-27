-- Run from the repository root with the mysql client after importing trade_symbols.
SET @ddl = IF(EXISTS(SELECT 1 FROM information_schema.columns
  WHERE table_schema = DATABASE() AND table_name = 'trade_symbols' AND column_name = 'sort_num'),
  'DO 0', 'ALTER TABLE trade_symbols ADD COLUMN sort_num INT DEFAULT 0');
PREPARE add_sort_num FROM @ddl;
EXECUTE add_sort_num;
DEALLOCATE PREPARE add_sort_num;
SOURCE deploy/sql/vts_view_symbol_path.sql
