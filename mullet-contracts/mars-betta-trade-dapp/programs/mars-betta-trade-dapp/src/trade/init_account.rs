use anchor_lang::prelude::*;
use crate::constants::*;
use crate::states::*;
use crate::errors;
use anchor_spl::token_interface::{Mint, TokenAccount, TokenInterface};

// 初始化金额账户
pub fn init_account(ctx: Context<InitAccount>, tradeAccountId: String) -> Result<()> {
    msg!("Created Token Trade Account: {:?}", ctx.accounts.trade_token_account.key());
    Ok(())
}

#[derive(Accounts)]
#[instruction(tradeAccountId: String)]
pub struct InitAccount<'info> {
    #[account(
        init_if_needed,
        payer = signer,
        token::mint = mint,
        token::authority = trade_token_account,
        token::token_program = token_program,
        seeds = [b"token-tradeAccount", tradeAccountId.as_bytes()],
        bump
    )]
    pub trade_token_account: InterfaceAccount<'info, TokenAccount>, // 用户资金 PDA
    pub mint: InterfaceAccount<'info, Mint>,
    pub token_program: Interface<'info, TokenInterface>,
    
    #[account(mut)]
    pub signer: Signer<'info>,

    pub system_program: Program<'info, System>,
}

// 限制仅限合约所有者调用
pub fn init_account_check(ctx: &Context<InitAccount>) -> Result<()> {
    require_keys_eq!(
        ctx.accounts.signer.key(),
        OWNER.parse::<Pubkey>().unwrap(),
        errors::ErrorCode::NotOwner
    );
    Ok(())
}