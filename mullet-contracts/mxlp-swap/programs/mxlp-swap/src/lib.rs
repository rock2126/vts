pub mod errors;
pub mod instructions;
pub mod states;

use anchor_lang::prelude::*;

pub use instructions::*;
pub use states::*;

// 8KYGPUeMKA8vPfzfzu3qCZYHAqhbY3n31iHPCdHDPgpN
declare_id!("8KYGPUeMKA8vPfzfzu3qCZYHAqhbY3n31iHPCdHDPgpN");

#[program]
pub mod mxlp_swap {
    use super::*;

    // 创建MXLP代币工厂
    pub fn create_mxlp(ctx: Context<CreateMxlp>) -> Result<()> {
        instructions::create_mxlp(ctx)
    }

    // 使用USDC申购MXLP代币
    pub fn purchase_mxlp(ctx: Context<PurchaseMxlp>, usdc_amount: u64) -> Result<()> {
        instructions::purchase_mxlp(ctx, usdc_amount)
    }

    // 销毁MXLP代币赎回USDC
    pub fn redeem_mxlp(ctx: Context<RedeemMxlp>, mxlp_amount: u64) -> Result<()> {
        instructions::redeem_mxlp(ctx, mxlp_amount)
    }

    // 赎回审核触发
    #[access_control(instructions::redeem_audit_check(&ctx))]
    pub fn redeem_audit(ctx: Context<RedeemAudit>, redeem_address: Pubkey, audit: bool) -> Result<()> {
        instructions::redeem_audit(ctx, redeem_address, audit)
    }
}
