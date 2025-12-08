use anchor_lang::prelude::*;
use anchor_spl::{
    associated_token::AssociatedToken,
    token_interface::{ self, BurnChecked, Mint, MintTo, TokenAccount, TokenInterface, TransferChecked },
};

use crate::errors;
use crate::RedeemRecord;
use crate::MxlpManage;

// 赎回审核触发
pub fn redeem_audit(
    ctx: Context<RedeemAudit>,
    redeem_address: Pubkey,
    audit: bool
) -> Result<()> {
    let decimals_usdc = ctx.accounts.usdc_mint.decimals;
    let decimals_mxlp = ctx.accounts.mxlp_mint.decimals;

    let mxlpManage = &mut ctx.accounts.mxlp_manage;
    let usdcPool = &mut ctx.accounts.usdc_pool;
    let lpVault = &mut ctx.accounts.lp_vault;
    let redeemRecord = &mut ctx.accounts.redeem_record;

    let mxlpTotal: u64 = mxlpManage.total_minted - mxlpManage.total_burned;
    let lpVaultTotal: u64 = lpVault.amount + usdcPool.amount;

    // 计算MXLP单价
    let mxlp_price: f64 = if mxlpTotal != 0 { lpVaultTotal as f64 / mxlpTotal as f64 } else { 1.0 };
    msg!("mxlp_price: {:?} / {:?} = {:?}, {:?}", lpVaultTotal, mxlpTotal, mxlp_price, mxlpTotal != 0);

    let mxlp_amount: u64 = redeemRecord.mxlp_amount;
    let usdc_amount_f64: f64 = redeemRecord.mxlp_amount as f64 * mxlp_price;
    let usdc_amount: u64 = usdc_amount_f64 as u64;

    if audit {
        // 审核成功,转移USDC销毁MXLP

        // 转移USDC
        let signer_seeds_usdc: &[&[&[u8]]] = &[&[b"usdc-pool", &[ctx.bumps.usdc_pool]]];
        let cpi_accounts_usdc = TransferChecked {
            mint: ctx.accounts.usdc_mint.to_account_info(),
            from: ctx.accounts.usdc_pool.to_account_info(),
            to: ctx.accounts.redeem_usdc_account.to_account_info(),
            authority: ctx.accounts.usdc_pool.to_account_info(),
        };
        let cpi_program_usdc = ctx.accounts.token_program.to_account_info();
        let cpi_context_usdc = CpiContext::new(cpi_program_usdc, cpi_accounts_usdc).with_signer(signer_seeds_usdc);
        token_interface::transfer_checked(cpi_context_usdc, usdc_amount, decimals_usdc)?;
        msg!("转移USDC到用户账户: {:?}", usdc_amount);

        // 销毁MXLP
        let signer_seeds_mxlp: &[&[&[u8]]] = &[&[b"mxlp-pool", &[ctx.bumps.mxlp_pool]]];
        let cpi_ctx_mxlp = CpiContext::new(
            ctx.accounts.token_program.to_account_info(),
            BurnChecked {
                mint: ctx.accounts.mxlp_mint.to_account_info(),
                from: ctx.accounts.mxlp_pool.to_account_info(),
                authority: ctx.accounts.mxlp_pool.to_account_info(), // 程序的PDA是授权者
            },
        ).with_signer(signer_seeds_mxlp);
        token_interface::burn_checked(cpi_ctx_mxlp, mxlp_amount, decimals_mxlp)?;
        mxlpManage.total_burned += mxlp_amount;
    
        msg!("赎回成功! 销毁MXLP: {}, 赎回USDC: {}, 赎回MXLP价格：{}", mxlp_amount, usdc_amount, mxlp_price);
    } else {
        // 审核失败,退回MXLP
        let signer_seeds_mxlp: &[&[&[u8]]] = &[&[b"mxlp-pool", &[ctx.bumps.mxlp_pool]]];
        let cpi_accounts_mxlp = TransferChecked {
            mint: ctx.accounts.mxlp_mint.to_account_info(),
            from: ctx.accounts.mxlp_pool.to_account_info(),
            to: ctx.accounts.redeem_mxlp_account.to_account_info(),
            authority: ctx.accounts.mxlp_pool.to_account_info(),
        };
        let cpi_program_mxlp = ctx.accounts.token_program.to_account_info();
        let cpi_context_mxlp = CpiContext::new(cpi_program_mxlp, cpi_accounts_mxlp).with_signer(signer_seeds_mxlp);
        token_interface::transfer_checked(cpi_context_mxlp, mxlp_amount, decimals_mxlp)?;
        msg!("转移MXLP到用户账户: {:?}", mxlp_amount);

        msg!("赎回失败! 退回MXLP: {}", mxlp_amount);
    }
    Ok(())
}

// 赎回审核触发
#[derive(Accounts)]
#[instruction(redeem_address: Pubkey)]
pub struct RedeemAudit<'info> {
    
    // USDC 代币
    #[account(mut)]
    pub usdc_mint: InterfaceAccount<'info, Mint>,

    // MXLP 代币
    #[account(mut, seeds = [b"mxlp-mint"], bump)]
    pub mxlp_mint: InterfaceAccount<'info, Mint>,

    // MXLP 代币管理
    #[account(mut, seeds = [b"mxlp-manage"], bump)]
    pub mxlp_manage: Account<'info, MxlpManage>,

    // USDC 赎回流动性池
    #[account(mut, seeds = [b"usdc-pool"], bump)]
    pub usdc_pool: InterfaceAccount<'info, TokenAccount>,

    // MXLP 赎回流动性池
    #[account(mut, seeds = [b"mxlp-pool"], bump)]
    pub mxlp_pool: InterfaceAccount<'info, TokenAccount>, 

    // 赎回USDC代币账户
    #[account(mut)]
    pub redeem_usdc_account: InterfaceAccount<'info, TokenAccount>,

    // 赎回MXLP代币账户
    #[account(mut)]
    pub redeem_mxlp_account: InterfaceAccount<'info, TokenAccount>,

    // 赎回记录PDA
    #[account(mut, close = signer, seeds=[b"redeem-record", redeem_address.as_ref()], bump)]
    pub redeem_record: Account<'info, RedeemRecord>,

    // LP池金库
    #[account(mut)]
    pub lp_vault: InterfaceAccount<'info, TokenAccount>,
    
    // 签名账户
    #[account(mut)]
    pub signer: Signer<'info>,
    
    pub token_program: Interface<'info, TokenInterface>,
    pub system_program: Program<'info, System>,
}

pub const OWNER: &str = "36LtzERPXcPR7JvNX49JcxGaCVWBGvVw4YQsZxiwrysd";     // 限制仅限合约所有者调用
// 限制仅限合约所有者调用
pub fn redeem_audit_check(ctx: &Context<RedeemAudit>) -> Result<()> {
    require_keys_eq!(
        ctx.accounts.signer.key(),
        OWNER.parse::<Pubkey>().unwrap(),
        errors::ErrorCode::NotOwner
    );
    Ok(())
}