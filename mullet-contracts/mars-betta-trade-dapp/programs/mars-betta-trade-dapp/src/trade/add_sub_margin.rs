use anchor_lang::prelude::*;
use crate::constants::*;
use crate::states::*;
use crate::errors;
use anchor_spl::{
    token_interface::{self, Mint, MintTo, TokenAccount, TokenInterface, TransferChecked},
};

// 添加/减少保证金
pub fn add_sub_margin(ctx: Context<AddSubMargin>, tradeAccountId: String, bagOrderId: String, lbPoolId: String, margin: i64) -> Result<()> {
    // 获取账户信息
    let tradeAccount = &mut ctx.accounts.trade_account;
    let lbPool = &mut ctx.accounts.lb_pool;
    let bagOrder = &mut ctx.accounts.bag_order;

    // 计算收取退回保证金
    let decimals = ctx.accounts.mint.decimals;
    let orderMargin = bagOrder.order_margin;
    let marginUpdate = margin as f64 / 10f64.powi(decimals.into());

    if margin > 0 {   // 添加保证金
        // 判断用户资金PDA余额是否充足
        let money_u64: u64 = margin as u64;
        require!(tradeAccount.amount > money_u64, errors::ErrorCode::AccountMoneyLack);
        // 扣除用户资金PDA保证金到保证金池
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
        // 更新订单及其他信息
        bagOrder.order_margin += marginUpdate;
    } else if margin < 0 {    // 提取保证金
        // 判断最大可提取金额
        require!((bagOrder.order_margin - bagOrder.base_margin) >= -marginUpdate, errors::ErrorCode::AccountMoneyLack);
        let sub_money_u64: u64 = margin.unsigned_abs();
        // 保证金池划拨保证金+盈亏到用户资金PDA
        let cpi_accounts = TransferChecked {
            mint: ctx.accounts.mint.to_account_info(),
            from: ctx.accounts.lb_pool.to_account_info(),
            to: ctx.accounts.trade_account.to_account_info(),
            authority: ctx.accounts.lb_pool.to_account_info(),
        };
        let cpi_program = ctx.accounts.token_program.to_account_info();
        let signer_seeds: &[&[&[u8]]] = &[&[b"token-margin", &[ctx.bumps.lb_pool]]];
        let cpi_context = CpiContext::new(cpi_program, cpi_accounts).with_signer(signer_seeds);
        token_interface::transfer_checked(cpi_context, sub_money_u64, decimals)?;
        // 更新订单及其他信息
        bagOrder.order_margin += marginUpdate;
    }
	msg!("BagOrder OrderMargin Change {:?} => {:?}", orderMargin, bagOrder.order_margin);

    Ok(())
}

#[derive(Accounts)]
#[instruction(tradeAccountId: String, bagOrderId: String, lbPoolId: String)]
pub struct AddSubMargin<'info> {
    #[account(mut)]
    pub mint: InterfaceAccount<'info, Mint>,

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
    pub trade_account: InterfaceAccount<'info, TokenAccount>, // 用户资金 PDA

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
pub fn add_sub_margin_check(ctx: &Context<AddSubMargin>) -> Result<()> {
    require_keys_eq!(
        ctx.accounts.signer.key(),
        OWNER.parse::<Pubkey>().unwrap(),
        errors::ErrorCode::NotOwner
    );
    Ok(())
}