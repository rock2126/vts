use anchor_lang::prelude::*;
use crate::constants::*;
use crate::errors;
use anchor_spl::{
    token_interface::{self, Mint, MintTo, TokenAccount, TokenInterface, TransferChecked},
};

// 充值
pub fn recharge(ctx: Context<Recharge>, amount: u64) -> Result<()> {
    // 充值
    let decimals = ctx.accounts.mint.decimals;
    let cpi_accounts = TransferChecked {
        mint: ctx.accounts.mint.to_account_info(),
        from: ctx.accounts.from.to_account_info(),
        to: ctx.accounts.to.to_account_info(),
        authority: ctx.accounts.signer.to_account_info(),
    };
    let cpi_program = ctx.accounts.token_program.to_account_info();
    let cpi_context = CpiContext::new(cpi_program, cpi_accounts);
    token_interface::transfer_checked(cpi_context, amount, decimals)?;

    Ok(())
}

#[derive(Accounts)]
pub struct Recharge<'info> {
    #[account(mut)]
    pub signer: Signer<'info>,

    #[account(mut)]
    pub mint: InterfaceAccount<'info, Mint>,
    #[account(mut)]
    pub from: InterfaceAccount<'info, TokenAccount>,
    #[account(mut)]
    pub to: InterfaceAccount<'info, TokenAccount>,

    pub token_program: Interface<'info, TokenInterface>,
}

// 限制仅限合约所有者调用
pub fn recharge_check(ctx: &Context<Recharge>) -> Result<()> {
    require_keys_eq!(
        ctx.accounts.signer.key(),
        OWNER.parse::<Pubkey>().unwrap(),
        errors::ErrorCode::NotOwner
    );
    Ok(())
}
