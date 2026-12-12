-- Expand copy-trading ratio precision and contract proof URL capacity.
ALTER TABLE `bladex`.`follow_follower`
  MODIFY COLUMN `guaranteed_amount_ratio` decimal(10,2) DEFAULT NULL COMMENT '保证金比例',
  MODIFY COLUMN `profit_ratio` decimal(10,2) DEFAULT NULL COMMENT '止盈比例',
  MODIFY COLUMN `stop_loss_ratio` decimal(10,2) DEFAULT NULL COMMENT ' 止损比例';

ALTER TABLE `bladex`.`follow_follower_record`
  MODIFY COLUMN `guaranteed_amount_ratio` decimal(10,2) DEFAULT NULL COMMENT '保证金比例',
  MODIFY COLUMN `profit_ratio` decimal(10,2) DEFAULT NULL COMMENT '止盈比例',
  MODIFY COLUMN `stop_loss_ratio` decimal(10,2) DEFAULT NULL COMMENT ' 止损比例';

ALTER TABLE `bladex`.`follow_lead`
  MODIFY COLUMN `contract_proof` varchar(1024) DEFAULT NULL COMMENT '合约证明';
