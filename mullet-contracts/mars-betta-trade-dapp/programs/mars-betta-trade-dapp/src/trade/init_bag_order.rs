use anchor_lang::prelude::*;
use crate::constants::*;
use crate::states::*;
use crate::errors;

// 初始化持仓单
pub fn init_bag_order(ctx: Context<InitBagOrder>, tradeAccountId: String, bagOrderId: String) -> Result<()> {
    let bag_order = &mut ctx.accounts.bag_order;
    msg!("BagOrder from: {:?}", bag_order);
    Ok(())
}

#[derive(Accounts)]
#[instruction(tradeAccountId: String, bagOrderId: String)]
pub struct InitBagOrder<'info> {
    #[account(
        init_if_needed,
        payer = signer,
        space = ANCHOR_DISCRIMINATOR_SIZE + BagOrder::INIT_SPACE, // 基础空间
        seeds = [b"bagOrder", tradeAccountId.as_bytes(), bagOrderId.as_bytes()],
        bump
    )]
    pub bag_order: Account<'info, BagOrder>, // 持仓单 PDA

    #[account(mut)]
    pub signer: Signer<'info>,

    pub system_program: Program<'info, System>,
}

// 限制仅限合约所有者调用
pub fn init_bag_order_check(ctx: &Context<InitBagOrder>) -> Result<()> {
    require_keys_eq!(
        ctx.accounts.signer.key(),
        OWNER.parse::<Pubkey>().unwrap(),
        errors::ErrorCode::NotOwner
    );
    Ok(())
}