use anchor_lang::prelude::*;
use crate::constants::*;
use crate::states::*;
use crate::errors;
use anchor_lang::system_program;
use anchor_spl::{
    associated_token::AssociatedToken,
    token_interface::{self, Mint, MintTo, TokenAccount, TokenInterface, TransferChecked},
};

// 申购功能 - 用户购买份额
pub fn purchase_shares(
    ctx: Context<PurchaseShares>,
    follow_account_id: String, 
    trade_account_id: String, 
    money_amount: u64,
    share_price: u64,
) -> Result<()> {
    let trade_account = &mut ctx.accounts.trade_account;
    let follow_account = &mut ctx.accounts.follow_account;
    
    // 计算可购买的份额数量
    let shares_amount = money_amount.checked_div(share_price).unwrap();
    
    // 从用户交易账户转移USDC到跟单池
    require!(trade_account.amount >= money_amount, errors::ErrorCode::AccountMoneyLack);    // 判断用户资金PDA余额是否充足
    // 转移用户账户资金到跟单金库
    let decimals = ctx.accounts.mint.decimals;
    let cpi_accounts = TransferChecked {
        mint: ctx.accounts.mint.to_account_info(),
        from: trade_account.to_account_info(),
        to: follow_account.to_account_info(),
        authority: trade_account.to_account_info(),
    };
    let cpi_program = ctx.accounts.token_program.to_account_info();
    let signer_seeds: &[&[&[u8]]] = &[&[b"token-tradeAccount", trade_account_id.as_bytes(), &[ctx.bumps.trade_account]]];
    let cpi_context = CpiContext::new(cpi_program, cpi_accounts).with_signer(signer_seeds);
    token_interface::transfer_checked(cpi_context, money_amount, decimals)?;
    msg!("tradeAccount transfer followPool to {}", money_amount);
    
    msg!("申购成功! 用户: {}, 购买份额: {}, 支付USDC: {}, 当前份额价格：{}", trade_account_id, shares_amount, money_amount, share_price);
    Ok(())
}

// 申购份额
#[derive(Accounts)]
#[instruction(follow_account_id: String, trade_account_id: String)]
pub struct PurchaseShares<'info> {
    pub mint: InterfaceAccount<'info, Mint>,

    #[account(
        mut,
        seeds = [b"token-tradeAccount", trade_account_id.as_bytes()],
        bump
    )]
    pub trade_account: InterfaceAccount<'info, TokenAccount>, // 用户资金 PDA
    
    #[account(
        mut,
        seeds = [b"token-tradeAccount", follow_account_id.as_bytes()],
        bump
    )]
    pub follow_account: InterfaceAccount<'info, TokenAccount>, // 跟单金库资金 PDA

    #[account(mut)]
    pub signer: Signer<'info>,
    
    pub token_program: Interface<'info, TokenInterface>,
    pub system_program: Program<'info, System>,
}

// 限制仅限合约所有者调用
pub fn purchase_shares_check(ctx: &Context<PurchaseShares>) -> Result<()> {
    require_keys_eq!(
        ctx.accounts.signer.key(),
        OWNER.parse::<Pubkey>().unwrap(),
        errors::ErrorCode::NotOwner
    );
    Ok(())
}