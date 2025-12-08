use anchor_lang::prelude::*;
use anchor_spl::{
    associated_token::AssociatedToken,
    token_interface::{self, Mint, MintTo, TokenAccount, TokenInterface, TransferChecked},
};

use crate::errors;
use crate::RedeemRecord;

// Anchor programs always use 8 bits for the discriminator
pub const ANCHOR_DISCRIMINATOR_SIZE: usize = 8;

// 销毁MXLP代币赎回USDC
pub fn redeem_mxlp(
    ctx: Context<RedeemMxlp>,
    mxlp_amount: u64
) -> Result<()> {
    let redeemRecord = &mut ctx.accounts.redeem_record;
    let decimals_mxlp: u8 = ctx.accounts.mxlp_mint.decimals;

    // 校验重复申请赎回
    require!(redeemRecord.mxlp_amount == 0, errors::ErrorCode::RepeatApplyRedeem);

    // 转移MXLP到MXLP赎回流动性池
    let cpi_accounts_mxlp = TransferChecked {
        mint: ctx.accounts.mxlp_mint.to_account_info(),
        from: ctx.accounts.redeem_mxlp_account.to_account_info(),
        to: ctx.accounts.mxlp_pool.to_account_info(),
        authority: ctx.accounts.signer.to_account_info(),
    };
    let cpi_program_mxlp = ctx.accounts.token_program.to_account_info();
    let cpi_context_mxlp = CpiContext::new(cpi_program_mxlp, cpi_accounts_mxlp);
    token_interface::transfer_checked(cpi_context_mxlp, mxlp_amount, decimals_mxlp)?;
    msg!("转移冻结MXLP到MXLP赎回流动性池: {:?}", mxlp_amount);

    // 保存
    redeemRecord.redeem_address = ctx.accounts.signer.key();
    redeemRecord.mxlp_amount = mxlp_amount;

    msg!("赎回申请成功! 冻结MXLP: {}", mxlp_amount);
    Ok(())
}

// 销毁MXLP代币
#[derive(Accounts)]
pub struct RedeemMxlp<'info> {
    
    // MXLP 代币
    #[account(mut, seeds = [b"mxlp-mint"], bump)]
    pub mxlp_mint: InterfaceAccount<'info, Mint>,

    // 赎回MXLP代币账户
    #[account(mut)]
    pub redeem_mxlp_account: InterfaceAccount<'info, TokenAccount>,

    // MXLP赎回流动性池
    #[account(mut, seeds = [b"mxlp-pool"], bump)]
    pub mxlp_pool: InterfaceAccount<'info, TokenAccount>, 

    // 赎回记录PDA
    #[account(
        init_if_needed, 
        payer = signer, 
        space = ANCHOR_DISCRIMINATOR_SIZE + RedeemRecord::INIT_SPACE, 
        seeds=[b"redeem-record", signer.key().as_ref()],
        bump
    )]
    pub redeem_record: Account<'info, RedeemRecord>,
    
    // 签名账户
    #[account(mut)]
    pub signer: Signer<'info>,
    
    pub token_program: Interface<'info, TokenInterface>,
    pub system_program: Program<'info, System>,
}
