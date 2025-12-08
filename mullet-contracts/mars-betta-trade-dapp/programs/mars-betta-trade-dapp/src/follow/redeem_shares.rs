use anchor_lang::prelude::*;
use crate::constants::*;
use crate::states::*;
use crate::errors;
use anchor_lang::system_program;
use anchor_spl::{
    associated_token::AssociatedToken,
    token_interface::{self, Mint, MintTo, TokenAccount, TokenInterface, TransferChecked},
};

// 赎回功能 - 用户用份额换回
pub fn redeem_shares(
    ctx: Context<RedeemShares>,
    main_account_id: String, 
    follow_account_id: String, 
    trade_account_id: String, 
    money_amount: u64,
    share_price: u64,
    profit_sharing: u64,
) -> Result<()> {
    let follow_account = &mut ctx.accounts.follow_account;
    require!(money_amount > 0, errors::ErrorCode::InvalidAmount);
    
    // 判断跟单金库资金PDA余额是否充足
    require!(follow_account.amount >= money_amount + profit_sharing, errors::ErrorCode::AccountMoneyLack);

    // 从跟单池转移盈亏分润到带单主账户PDA
    if profit_sharing > 0 {
        let decimals = ctx.accounts.mint.decimals;
        let cpi_accounts = TransferChecked {
            mint: ctx.accounts.mint.to_account_info(),
            from: follow_account.to_account_info(),
            to: ctx.accounts.main_account.to_account_info(),
            authority: follow_account.to_account_info(),
        };
        let cpi_program = ctx.accounts.token_program.to_account_info();
        let signer_seeds: &[&[&[u8]]] = &[&[b"token-tradeAccount", follow_account_id.as_bytes(), &[ctx.bumps.follow_account]]];
        let cpi_context = CpiContext::new(cpi_program, cpi_accounts).with_signer(signer_seeds);
        token_interface::transfer_checked(cpi_context, profit_sharing, decimals)?;
        msg!("followPool transfer mainAccount to {}", profit_sharing);
    }

    // 从跟单池转移赎回金额到用户PDA
    if money_amount > 0 {
        let decimals = ctx.accounts.mint.decimals;
        let cpi_accounts = TransferChecked {
            mint: ctx.accounts.mint.to_account_info(),
            from: follow_account.to_account_info(),
            to: ctx.accounts.trade_account.to_account_info(),
            authority: follow_account.to_account_info(),
        };
        let cpi_program = ctx.accounts.token_program.to_account_info();
        let signer_seeds: &[&[&[u8]]] = &[&[b"token-tradeAccount", follow_account_id.as_bytes(), &[ctx.bumps.follow_account]]];
        let cpi_context = CpiContext::new(cpi_program, cpi_accounts).with_signer(signer_seeds);
        token_interface::transfer_checked(cpi_context, money_amount, decimals)?;
        msg!("followPool transfer tradeAccount to {}", money_amount);
    }
    
    msg!("赎回成功! 用户: {}, 赎回USDC: {}, 当前份额价格：{}", trade_account_id, money_amount, share_price);
    Ok(())
}

// 赎回份额
#[derive(Accounts)]
#[instruction(main_account_id: String, follow_account_id: String, trade_account_id: String)]
pub struct RedeemShares<'info> {
    pub mint: InterfaceAccount<'info, Mint>,
    
    #[account(
        mut,
        seeds = [b"token-tradeAccount", main_account_id.as_bytes()],
        bump
    )]
    pub main_account: InterfaceAccount<'info, TokenAccount>, // 跟单主账户资金 PDA
    
    #[account(
        mut,
        seeds = [b"token-tradeAccount", follow_account_id.as_bytes()],
        bump
    )]
    pub follow_account: InterfaceAccount<'info, TokenAccount>, // 跟单金库资金 PDA

    #[account(
        mut,
        seeds = [b"token-tradeAccount", trade_account_id.as_bytes()],
        bump
    )]
    pub trade_account: InterfaceAccount<'info, TokenAccount>, // 用户资金 PDA
    
    #[account(mut)]
    pub signer: Signer<'info>,
    
    pub token_program: Interface<'info, TokenInterface>,
    pub system_program: Program<'info, System>,
}

// 限制仅限合约所有者调用
pub fn redeem_shares_check(ctx: &Context<RedeemShares>) -> Result<()> {
    require_keys_eq!(
        ctx.accounts.signer.key(),
        OWNER.parse::<Pubkey>().unwrap(),
        errors::ErrorCode::NotOwner
    );
    Ok(())
}