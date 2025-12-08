use anchor_lang::prelude::*;
use anchor_spl::{
    associated_token::AssociatedToken,
    token_interface::{self, Mint, MintTo, TokenAccount, TokenInterface, TransferChecked},
};

use crate::MxlpManage;

// 使用USDC申购MXLP代币
pub fn purchase_mxlp(
    ctx: Context<PurchaseMxlp>,
    usdc_amount: u64
) -> Result<()> {
    let decimals_usdc: u8 = ctx.accounts.usdc_mint.decimals;

    let mxlpManage = &mut ctx.accounts.mxlp_manage;
    let usdcPool = &mut ctx.accounts.usdc_pool;
    let lpVault = &mut ctx.accounts.lp_vault;

    let mxlpTotal: u64 = mxlpManage.total_minted - mxlpManage.total_burned;
    let lpVaultTotal: u64 = lpVault.amount + usdcPool.amount;

    // 验证LP池地址

    // 计算MXLP单价
    let mxlp_price: f64 = if mxlpTotal != 0 { lpVaultTotal as f64 / mxlpTotal as f64 } else { 1.0 };
    msg!("mxlp_price: {:?} / {:?} = {:?}, {:?}", lpVaultTotal, mxlpTotal, mxlp_price, mxlpTotal != 0);

    // 计算MXLP数量
    let mxlp_amount_f64: f64 = usdc_amount as f64 / mxlp_price;
    let mxlp_amount: u64 = mxlp_amount_f64 as u64;
    msg!("mxlp_amount: {:?}, mxlp_amount_f64: {:?}", mxlp_amount, mxlp_amount_f64);

    // 转移USDC到LP池
    let cpi_accounts_usdc = TransferChecked {
        mint: ctx.accounts.usdc_mint.to_account_info(),
        from: ctx.accounts.purchase_usdc_account.to_account_info(),
        to: ctx.accounts.lp_vault.to_account_info(),
        authority: ctx.accounts.signer.to_account_info(),
    };
    let cpi_program_usdc = ctx.accounts.token_program.to_account_info();
    let cpi_context_usdc = CpiContext::new(cpi_program_usdc, cpi_accounts_usdc);
    token_interface::transfer_checked(cpi_context_usdc, usdc_amount, decimals_usdc)?;
    msg!("转移USDC到LP池: {:?}", usdc_amount);

    // 铸造MXLP代币
    let signer_seeds_mxlp: &[&[&[u8]]] = &[&[b"mxlp-mint", &[ctx.bumps.mxlp_mint]]];
    let cpi_accounts_mxlp = MintTo {
        mint: ctx.accounts.mxlp_mint.to_account_info(),
        to: ctx.accounts.purchase_mxlp_account.to_account_info(),
        authority: ctx.accounts.mxlp_mint.to_account_info(),
    };
    let cpi_program_mxlp = ctx.accounts.token_program.to_account_info();
    let cpi_context_mxlp = CpiContext::new(cpi_program_mxlp, cpi_accounts_mxlp).with_signer(signer_seeds_mxlp);
    token_interface::mint_to(cpi_context_mxlp, mxlp_amount)?;
    mxlpManage.total_minted += mxlp_amount;

    msg!("申购成功! 购买MXLP: {}, 支付USDC: {}, 当前MXLP价格：{}", mxlp_amount, usdc_amount, mxlp_price);
    Ok(())
}

// 申购MXLP代币
#[derive(Accounts)]
pub struct PurchaseMxlp<'info> {

    // USDC 代币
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

    // LP池金库
    #[account(mut)]
    pub lp_vault: InterfaceAccount<'info, TokenAccount>,
    
    // 申购USDC代币账户
    #[account(mut)]
    pub purchase_usdc_account: InterfaceAccount<'info, TokenAccount>,

    // 申购MXLP代币账户
    #[account(
        init_if_needed,
        payer = signer,
        associated_token::mint = mxlp_mint,
        associated_token::authority = signer,
        associated_token::token_program = token_program,
    )]
    pub purchase_mxlp_account: InterfaceAccount<'info, TokenAccount>,

    // 签名账户
    #[account(mut)]
    pub signer: Signer<'info>,
    
    pub token_program: Interface<'info, TokenInterface>,
    pub associated_token_program: Program<'info, AssociatedToken>,
    pub system_program: Program<'info, System>,
}
