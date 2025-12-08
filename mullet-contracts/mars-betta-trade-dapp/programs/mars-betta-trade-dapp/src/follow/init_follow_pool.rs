use anchor_lang::prelude::*;
use crate::constants::*;
use crate::states::*;
use crate::errors;
use std::collections::BTreeMap;
use anchor_lang::system_program;
use anchor_spl::{
    associated_token::AssociatedToken,
    token_interface::{self, Mint, MintTo, TokenAccount, TokenInterface, TransferChecked},
};

// 初始化跟单池
pub fn init_follow_pool(
    ctx: Context<InitFollowPool>,
    follow_account_id: String,   // 跟单金库账户ID
    main_account_id: String,    // 跟单主账户ID
    follow_pool_name: String,   // 跟单池名称
    initial_amount: u64,        // 初始数量
    follow_create_fee: u64,     // 跟单创建费用
) -> Result<()> {
    let main_account = &mut ctx.accounts.main_account;
    msg!("跟单池初始化!");

    // 判断用户资金PDA余额是否充足
    require!(main_account.amount > initial_amount + follow_create_fee, errors::ErrorCode::AccountMoneyLack);
    // 从跟单主账户转移创建跟单费用到协议金库
    let decimals = ctx.accounts.mint.decimals;
    let cpi_accounts = TransferChecked {
        mint: ctx.accounts.mint.to_account_info(),
        from: main_account.to_account_info(),
        to: ctx.accounts.protocol_vault.to_account_info(),
        authority: main_account.to_account_info(),
    };
    let cpi_program = ctx.accounts.token_program.to_account_info();
    let signer_seeds: &[&[&[u8]]] = &[&[b"token-tradeAccount", main_account_id.as_bytes(), &[ctx.bumps.main_account]]];
    let cpi_context = CpiContext::new(cpi_program, cpi_accounts).with_signer(signer_seeds);
    token_interface::transfer_checked(cpi_context, follow_create_fee, decimals)?;
    msg!("mainAccount transfer protocolVault to {}", follow_create_fee);
    // 从跟单主账户转移创建初始金额到跟单账户
    let decimals = ctx.accounts.mint.decimals;
    let cpi_accounts = TransferChecked {
        mint: ctx.accounts.mint.to_account_info(),
        from: main_account.to_account_info(),
        to: ctx.accounts.follow_account.to_account_info(),
        authority: main_account.to_account_info(),
    };
    let cpi_program = ctx.accounts.token_program.to_account_info();
    let signer_seeds: &[&[&[u8]]] = &[&[b"token-tradeAccount", main_account_id.as_bytes(), &[ctx.bumps.main_account]]];
    let cpi_context = CpiContext::new(cpi_program, cpi_accounts).with_signer(signer_seeds);
    token_interface::transfer_checked(cpi_context, initial_amount, decimals)?;
    msg!("mainAccount transfer followAccount to {}", initial_amount);
    
    msg!("跟单池初始化成功!");
    Ok(())
}

#[derive(Accounts)]
#[instruction(follow_account_id: String, main_account_id: String)]
pub struct InitFollowPool<'info> { 
    pub mint: InterfaceAccount<'info, Mint>,
    
    pub protocol_vault: InterfaceAccount<'info, TokenAccount>,  // 协议金库

    #[account(
        mut,
        seeds = [b"token-tradeAccount", main_account_id.as_bytes()],
        bump
    )]
    pub main_account: InterfaceAccount<'info, TokenAccount>, // 用户资金 PDA
    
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
pub fn init_follow_pool_check(ctx: &Context<InitFollowPool>) -> Result<()> {
    require_keys_eq!(
        ctx.accounts.signer.key(),
        OWNER.parse::<Pubkey>().unwrap(),
        errors::ErrorCode::NotOwner
    );
    Ok(())
}