use anchor_lang::prelude::*;
use crate::constants::*;
use crate::states::*;
use crate::errors;
use anchor_lang::system_program;
use anchor_spl::{
    associated_token::AssociatedToken,
    token_interface::{self, Mint, MintTo, TokenAccount, TokenInterface, TransferChecked},
};

// 成交记录
// 更新库存费
// 更新止盈止损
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
    mut profit: i64,        // 盈亏
    mut margin: i64,        // 保证金
    trade_fee: i64,         // 交易费(手续费+库存费)
) -> Result<()> {
    // 获取信息
    let bagOrder = &mut ctx.accounts.bag_order;

    // 打印成交记录
    let tradeRecord: Vec<&str> = trade_record.split(';').collect(); // 按逗号分割
    for i in tradeRecord.iter() {
        msg!("{}", i);
    }

    if margin < 0 { // 扣除保证金
        let money_u64: u64 = margin.unsigned_abs();
        // 判断用户资金PDA余额是否充足
        require!(ctx.accounts.trade_account.amount > money_u64, errors::ErrorCode::AccountMoneyLack);
        // 扣除用户资金PDA保证金到LB池
        let decimals = ctx.accounts.mint.decimals;
        let cpi_accounts = TransferChecked {
            mint: ctx.accounts.mint.to_account_info(),
            from: ctx.accounts.trade_account.to_account_info(),
            to: ctx.accounts.lb_pool.to_account_info(),
            authority: ctx.accounts.trade_account.to_account_info(),
        };
        let cpi_program = ctx.accounts.token_program.to_account_info();
        let signer_seeds: &[&[&[u8]]] = &[&[b"token-tradeAccount", tradeAccountId.as_bytes(), &[ctx.bumps.trade_account]]];
        let cpi_context = CpiContext::new(cpi_program, cpi_accounts).with_signer(signer_seeds);
        token_interface::transfer_checked(cpi_context, money_u64, decimals)?;
        msg!("tradeAccount transfer lbPool to {}", money_u64);
        margin = 0;
    }

    // 定义扣款变量
    let mut marginToProtocol: i64 = 0;      // 交易费: 保证金池 -> 协议金库
    let mut lbToProtocol: i64 = 0;          // 交易费: LB池 -> 协议金库 (保证金不足交易费的情况)
    let mut accountToProtocol: i64 = 0;     // 交易费: 交易账户 -> 协议金库 (保证金和盈亏都不足交易费的情况)
    let mut marginBalance: i64 = margin;    // 保证金余额
    let mut lbToAccount: i64 = 0;           // LB池 -> 交易账户（交易账户盈利）
    let mut marginToLb: i64 = 0;            // 保证金池 -> LB池（交易账户亏损）
    let mut accountToLb: i64 = 0;           // 【全仓】保证金亏损不足时，交易账户 -> LB池

    // 交易费分配
    let mut protocolFee: i64 = 0;        // 转入协议金库交易费
    let mut lbFee: i64 = trade_fee;     // 转入LB池交易费
    if trade_fee < 0 {
        protocolFee = (trade_fee * 50) / 100;
        lbFee = trade_fee - protocolFee;
        
        protocolFee = protocolFee.saturating_neg();
        if marginBalance >= protocolFee { 
            // 保证金池转移协议金库交易费
            marginToProtocol = protocolFee;
            marginBalance -= protocolFee;
        } else {
            marginToProtocol = marginBalance;
            marginBalance = 0;
            let mut surplus = protocolFee - marginToProtocol;
            // 保证金不足交易费转协议金库，从盈亏扣除
            if profit > 0 {
                if profit >= surplus { 
                    lbToProtocol = surplus;
                    profit -= surplus;
                } else {
                    lbToProtocol = profit;
                    profit = 0;
                    // 盈亏不足交易费转协议金库，从交易账户扣除
                    accountToProtocol = surplus - profit;
                }
            } else {
                accountToProtocol = surplus;
            }
        }
    }
    // 计算保证金池、LB池、交易账户资金划转
    let mut profitFee = profit + lbFee;     // 盈亏+费用
    if profitFee > 0 { // 盈亏+费用 大于0，交易账户盈利
        lbToAccount = profitFee;           // LB池 -> 交易账户（交易账户盈利）
    } else if profitFee < 0 { // 盈亏+费用 小于0，交易账户亏损
        let marginProfit: i64 = marginBalance + profitFee;      // 保证金 - 盈亏 
        let marginSurplus: i64 = if marginProfit <= 0 { 0 } else { marginProfit };  // 剩余保证金
        
        if marginSurplus > 0 { marginToLb = marginBalance - marginSurplus; }          // 保证金池 -> LB池（交易账户亏损）
        // 【全仓】保证金亏损不足时，交易账户 -> LB池
        accountToLb = if marginProfit < 0 && bagOrder.margin_type == "CROSS_MARGIN" { marginProfit.saturating_neg() } else { 0 };
        // 保证金余额
        marginBalance = marginSurplus;
    }
    msg!("marginToProtocol: {}, lbToProtocol: {}, accountToProtocol: {}, marginBalance: {}, lbToAccount: {}, marginToLb: {}, accountToLb: {}", 
            marginToProtocol, lbToProtocol, accountToProtocol, marginBalance, lbToAccount, marginToLb, accountToLb);

    // 交易费: 【保证金池 -> 协议金库】 与 【LB池 -> 协议金库 (保证金不足交易费的情况)】 合并从LB池扣除
    let marginLbToProtocol: i64 = marginToProtocol + lbToProtocol;
    if marginLbToProtocol > 0 {
        let money_u64: u64 = lbToProtocol as u64;
        let decimals = ctx.accounts.mint.decimals;
        let cpi_accounts = TransferChecked {
            mint: ctx.accounts.mint.to_account_info(),
            from: ctx.accounts.lb_pool.to_account_info(),
            to: ctx.accounts.protocol_vault.to_account_info(),
            authority: ctx.accounts.lb_pool.to_account_info(),
        };
        let cpi_program = ctx.accounts.token_program.to_account_info();
        let signer_seeds: &[&[&[u8]]] = &[&[b"token-LB", lbPoolId.as_bytes(), &[ctx.bumps.lb_pool]]];
        let cpi_context = CpiContext::new(cpi_program, cpi_accounts).with_signer(signer_seeds);
        token_interface::transfer_checked(cpi_context, money_u64, decimals)?;
        msg!("lbPool transfer protocolVault to {}", money_u64);
    }
    // 交易费: 交易账户 -> 协议金库 (保证金和盈亏都不足交易费的情况)
    if accountToProtocol > 0 {
        let money_u64: u64 = accountToProtocol as u64;
        let decimals = ctx.accounts.mint.decimals;
        let cpi_accounts = TransferChecked {
            mint: ctx.accounts.mint.to_account_info(),
            from: ctx.accounts.trade_account.to_account_info(),
            to: ctx.accounts.protocol_vault.to_account_info(),
            authority: ctx.accounts.trade_account.to_account_info(),
        };
        let cpi_program = ctx.accounts.token_program.to_account_info();
        let signer_seeds: &[&[&[u8]]] = &[&[b"token-tradeAccount", tradeAccountId.as_bytes(), &[ctx.bumps.trade_account]]];
        let cpi_context = CpiContext::new(cpi_program, cpi_accounts).with_signer(signer_seeds);
        token_interface::transfer_checked(cpi_context, money_u64, decimals)?;
        msg!("tradeAccount transfer protocolVault to {}", money_u64);
    }
    // 【LB池退回交易账户保证金】 与 【LB池 -> 交易账户（交易账户盈利）】 合并
    let marginLbToAccount: i64 = marginBalance + lbToAccount;
    if marginLbToAccount > 0 {
        let money_u64: u64 = marginLbToAccount as u64;
        let decimals = ctx.accounts.mint.decimals;
        let cpi_accounts = TransferChecked {
            mint: ctx.accounts.mint.to_account_info(),
            from: ctx.accounts.lb_pool.to_account_info(),
            to: ctx.accounts.trade_account.to_account_info(),
            authority: ctx.accounts.lb_pool.to_account_info(),
        };
        let cpi_program = ctx.accounts.token_program.to_account_info();
        let signer_seeds: &[&[&[u8]]] = &[&[b"token-LB", lbPoolId.as_bytes(), &[ctx.bumps.lb_pool]]];
        let cpi_context = CpiContext::new(cpi_program, cpi_accounts).with_signer(signer_seeds);
        token_interface::transfer_checked(cpi_context, money_u64, decimals)?;
        msg!("lbPool transfer tradeAccount to {}", money_u64);
    }
    // 【全仓】保证金亏损不足时，交易账户 -> LB池。亏损过大交易账户不足时失败
    if accountToLb > 0 {
        let money_u64: u64 = accountToLb as u64;
        let decimals = ctx.accounts.mint.decimals;
        let cpi_accounts = TransferChecked {
            mint: ctx.accounts.mint.to_account_info(),
            from: ctx.accounts.trade_account.to_account_info(),
            to: ctx.accounts.lb_pool.to_account_info(),
            authority: ctx.accounts.trade_account.to_account_info(),
        };
        let cpi_program = ctx.accounts.token_program.to_account_info();
        let signer_seeds: &[&[&[u8]]] = &[&[b"token-tradeAccount", tradeAccountId.as_bytes(), &[ctx.bumps.trade_account]]];
        let cpi_context = CpiContext::new(cpi_program, cpi_accounts).with_signer(signer_seeds);
        token_interface::transfer_checked(cpi_context, money_u64, decimals)?;
        msg!("tradeAccount transfer lbPool to {}", money_u64);
    }

    // 更新持仓单信息
    if bagOrder.id == "" {
        msg!("Create new bagOrder!");

        bagOrder.id = bagOrderId;                // ID
        bagOrder.owner = ctx.accounts.trade_account.key();          // 交易钱包
        bagOrder.symbol = symbol;         // 交易品种
        bagOrder.order_mode = order_mode;     // 订单模式
        bagOrder.buy_or_sell = buy_or_sell;    // Buy/Sell
        bagOrder.margin_type = margin_type;    // 保证金类型
        bagOrder.base_margin = base_margin;       // 基础保证金
        bagOrder.order_margin = order_margin;      // 订单保证金
        bagOrder.order_volume = order_volume;      // 订单手数
        bagOrder.start_price = start_price;       // 开仓均价
        bagOrder.leverage_multiple = leverage_multiple; // 杠杆倍数
        bagOrder.transaction_fee = transaction_fee;   // 手续费
        bagOrder.inventory_fee = inventory_fee;      // 库存费

        msg!("BagOrderInfo: {:?}", bagOrder);
    } else {
        msg!("Update bagOrder!");
        if buy_or_sell != bagOrder.buy_or_sell {
            msg!("===> buy_or_sell: {:?} -> {:?}", bagOrder.buy_or_sell, buy_or_sell);
            bagOrder.buy_or_sell = buy_or_sell
        }
        if order_volume != bagOrder.order_volume {
            msg!("===> order_volume: {:?} -> {:?}", bagOrder.order_volume, order_volume);
            bagOrder.order_volume = order_volume
        }
        if base_margin != bagOrder.base_margin {
            msg!("===> base_margin: {:?} -> {:?}", bagOrder.base_margin, base_margin);
            bagOrder.base_margin = base_margin
        }
        if order_margin != bagOrder.order_margin {
            msg!("===> order_margin: {:?} -> {:?}", bagOrder.order_margin, order_margin);
            bagOrder.order_margin = order_margin
        }
        if start_price != bagOrder.start_price {
            msg!("===> start_price: {:?} -> {:?}", bagOrder.start_price, start_price);
            bagOrder.start_price = start_price
        }
        if leverage_multiple != bagOrder.leverage_multiple {
            msg!("===> leverage_multiple: {:?} -> {:?}", bagOrder.leverage_multiple, leverage_multiple);
            bagOrder.leverage_multiple = leverage_multiple
        }
        if transaction_fee != bagOrder.transaction_fee {
            msg!("===> transaction_fee: {:?} -> {:?}", bagOrder.transaction_fee, transaction_fee);
            bagOrder.transaction_fee = transaction_fee
        }
        if inventory_fee != bagOrder.inventory_fee {
            msg!("===> inventory_fee: {:?} -> {:?}", bagOrder.inventory_fee, inventory_fee);
            bagOrder.inventory_fee = inventory_fee
        }
    }

    msg!("Tradeing Success!");
    Ok(())
}

#[derive(Accounts)]
#[instruction(tradeAccountId: String, bagOrderId: String, lbPoolId: String)]
pub struct Tradeing<'info> {
    #[account(mut)]
    pub mint: InterfaceAccount<'info, Mint>,
    
    #[account(mut)]
    pub protocol_vault: InterfaceAccount<'info, TokenAccount>,  // 协议金库

    #[account(
        mut,
        seeds = [b"token-LB", lbPoolId.as_bytes()],
        bump
    )]
    pub lb_pool: InterfaceAccount<'info, TokenAccount>, // LB池 PDA

    #[account(
        mut,
        seeds = [b"token-tradeAccount", tradeAccountId.as_bytes()],
        bump
    )]
    pub trade_account: InterfaceAccount<'info, TokenAccount>, // 交易账户 PDA

    #[account(
        mut, 
        seeds = [b"bagOrder", tradeAccountId.as_bytes(), bagOrderId.as_bytes()],
        bump
    )]
    pub bag_order: Account<'info, BagOrder>, // 持仓单 PDA

    #[account(mut)]
    pub signer: Signer<'info>,

    pub token_program: Interface<'info, TokenInterface>,
    pub system_program: Program<'info, System>,
}

// 限制仅限合约所有者调用
pub fn tradeing_check(ctx: &Context<Tradeing>) -> Result<()> {
    require_keys_eq!(
        ctx.accounts.signer.key(),
        OWNER.parse::<Pubkey>().unwrap(),
        errors::ErrorCode::NotOwner
    );
    Ok(())
}