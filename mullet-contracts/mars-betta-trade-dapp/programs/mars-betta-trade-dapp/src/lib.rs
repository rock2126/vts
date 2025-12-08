use anchor_lang::prelude::*;
use anchor_lang::system_program;
use anchor_spl::token_interface::{Mint, TokenAccount, TokenInterface};

pub mod constants;
pub mod errors;
pub mod trade;
pub mod follow;
pub mod states;

use trade::*;
use follow::*;
use states::*;

// 2EAJnpEMMLkCWoH6QerG49XquE6j6gH2XRqSqDqLyDrp
declare_id!("2EAJnpEMMLkCWoH6QerG49XquE6j6gH2XRqSqDqLyDrp");

#[program]
pub mod mars_betta_trade_dapp {
    use super::*;

   // -------------------------------------- 交易 --------------------------------------

    // 初始化LB池
    #[access_control(trade::init_lb_check(&ctx))]
    pub fn init_lb_pool(ctx: Context<InitLbPool>, lbPoolId: String) -> Result<()> {
        trade::init_lb_pool(ctx, lbPoolId);
        Ok(())
    }

    // 初始化StelluX交易账户对应合约账户
    #[access_control(trade::init_account_check(&ctx))]
    pub fn init_account(ctx: Context<InitAccount>, tradeAccountId: String) -> Result<()> {
        trade::init_account(ctx, tradeAccountId);
        Ok(())
    }

    // 初始化持仓单
    #[access_control(trade::init_bag_order_check(&ctx))]
    pub fn init_bag_order(ctx: Context<InitBagOrder>, tradeAccountId: String, bagOrderId: String) -> Result<()> {
        trade::init_bag_order(ctx, tradeAccountId, bagOrderId);
        Ok(())
    }

    // 关闭持仓单
    #[access_control(trade::close_bag_order_check(&ctx))]
    pub fn close_bag_order(ctx: Context<CloseBagOrder>, tradeAccountId: String, bagOrderId: String) -> Result<()> {
        trade::close_bag_order(ctx, tradeAccountId, bagOrderId);
        Ok(())
    }

    // 成交
    #[access_control(trade::tradeing_check(&ctx))]
    pub fn tradeing(ctx: Context<Tradeing>, tradeAccountId: String, bagOrderId: String, lbPoolId: String, 
        trade_record: String,    // 成交记录
        order_mode: String,     // 订单模式
        symbol: String,         // 交易品种
        buy_or_sell: String,    // Buy/Sell
        order_volume: f64,      // 订单手数
        margin_type: String,    // 保证金类型
        base_margin: f64,       // 基础保证金
        order_margin: f64,      // 订单保证金
        start_price: f64,       // 开仓均价
        leverage_multiple: u32, // 杠杆倍数
        transaction_fee: f64,   // 手续费
        inventory_fee: f64,     // 库存费
        profit: i64,            // 盈亏
        margin_old: i64,        // 保证金（旧）
        margin_new: i64,        // 保证金（新）
    ) -> Result<()> {
        trade::tradeing(ctx, tradeAccountId, bagOrderId, lbPoolId,
            trade_record, order_mode, symbol, buy_or_sell, order_volume, margin_type, base_margin, order_margin, start_price, 
            leverage_multiple, transaction_fee, inventory_fee, profit, margin_old, margin_new
        );
        Ok(())
    }

    // 添加/减少保证金
    #[access_control(trade::add_sub_margin_check(&ctx))]
    pub fn add_sub_margin(ctx: Context<AddSubMargin>, tradeAccountId: String, bagOrderId: String, lbPoolId: String, margin: i64) -> Result<()> {
        trade::add_sub_margin(ctx, tradeAccountId, bagOrderId, lbPoolId, margin);
        Ok(())
    }

    // 充值
    #[access_control(trade::recharge_check(&ctx))]
    pub fn recharge(ctx: Context<Recharge>, amount: u64) -> Result<()> {
        trade::recharge(ctx, amount);
        Ok(())
    }

    // 出金
    #[access_control(trade::withdraw_check(&ctx))]
    pub fn withdraw(ctx: Context<Withdraw>, tradeAccountId: String, amount: u64) -> Result<()> {
        trade::withdraw(ctx, tradeAccountId, amount);
        Ok(())
    }

    // -------------------------------------- 跟单 --------------------------------------

    // 初始化跟单池
    #[access_control(follow::init_follow_pool_check(&ctx))]
    pub fn init_follow_pool(
        ctx: Context<InitFollowPool>,
        follow_account_id: String,   // 跟单金库账户ID
        main_account_id: String,    // 创建跟单账户ID
        follow_pool_name: String,   // 跟单池名称
        initial_amount: u64,        // 初始数量
        follow_create_fee: u64,     // 跟单创建费用
    ) -> Result<()> {
        follow::init_follow_pool(ctx, follow_account_id, main_account_id, follow_pool_name, initial_amount, follow_create_fee);
        Ok(())
    }

    // 申购功能 - 用户购买份额
    #[access_control(follow::purchase_shares_check(&ctx))]
    pub fn purchase_shares(
        ctx: Context<PurchaseShares>,
        follow_account_id: String, 
        trade_account_id: String, 
        money_amount: u64,
        share_price: u64,
    ) -> Result<()> {
        follow::purchase_shares(ctx, follow_account_id, trade_account_id, money_amount, share_price);
        Ok(())
    }

    // 赎回功能 - 用户用份额换回
    #[access_control(follow::redeem_shares_check(&ctx))]
    pub fn redeem_shares(
        ctx: Context<RedeemShares>,
        main_account_id: String, 
        follow_account_id: String, 
        trade_account_id: String, 
        money_amount: u64,
        share_price: u64,
        profit_sharing: u64,
    ) -> Result<()> {
        follow::redeem_shares(ctx, main_account_id, follow_account_id, trade_account_id, money_amount, share_price, profit_sharing);
        Ok(())
    }
}

