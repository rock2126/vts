use anchor_lang::prelude::*;
use crate::constants::*;
use crate::states::*;
use crate::errors;
use anchor_spl::token_interface::{Mint, TokenAccount, TokenInterface};

// 初始化LB
pub fn init_lb_pool(ctx: Context<InitLbPool>, lbPoolId: String) -> Result<()> {
    msg!("Created Token LB Account: {:?}", ctx.accounts.lb_token_pool.key());
    Ok(())
}

#[derive(Accounts)]
#[instruction(lbPoolId: String)]
pub struct InitLbPool<'info> {
    #[account(
        init_if_needed,
        payer = signer,
        token::mint = mint,
        token::authority = lb_token_pool,
        token::token_program = token_program,
        seeds = [b"token-LB", lbPoolId.as_bytes()],
        bump
    )]
    pub lb_token_pool: InterfaceAccount<'info, TokenAccount>, // LB池 PDA
    pub mint: InterfaceAccount<'info, Mint>,
    pub token_program: Interface<'info, TokenInterface>,
    
    #[account(mut)]
    pub signer: Signer<'info>,

    pub system_program: Program<'info, System>,
}

// 限制仅限合约所有者调用
pub fn init_lb_check(ctx: &Context<InitLbPool>) -> Result<()> {
    require_keys_eq!(
        ctx.accounts.signer.key(),
        OWNER.parse::<Pubkey>().unwrap(),
        errors::ErrorCode::NotOwner
    );
    Ok(())
}