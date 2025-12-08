use anchor_lang::prelude::*;

#[account]
#[derive(InitSpace, Debug)]
pub struct BagOrder {
    #[max_len(20)]
    pub id: String,                // ID

    pub owner: Pubkey,          // 交易钱包

    #[max_len(20)]
    pub symbol: String,         // 交易品种

    #[max_len(20)]
    pub order_mode: String,     // 订单模式

    #[max_len(20)]
    pub buy_or_sell: String,    // Buy/Sell

    #[max_len(20)]
    pub margin_type: String,    // 保证金类型

    pub base_margin: f64,       // 基础保证金

    pub order_margin: f64,      // 订单保证金

    pub order_volume: f64,      // 订单手数

    pub start_price: f64,       // 开仓均价

    pub leverage_multiple: u32, // 杠杆倍数

    pub transaction_fee: f64,   // 手续费

    pub inventory_fee: f64,      // 库存费

}