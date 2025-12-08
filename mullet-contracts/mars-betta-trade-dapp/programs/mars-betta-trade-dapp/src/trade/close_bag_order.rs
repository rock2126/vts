use anchor_lang::prelude::*;
use crate::constants::*;
use crate::states::*;
use crate::errors;

// 关闭持仓单
pub fn close_bag_order(ctx: Context<CloseBagOrder>, tradeAccountId: String, bagOrderId: String) -> Result<()> {
    let bag_order = &mut ctx.accounts.bag_order;
    msg!("BagOrder from: {:?}", bag_order);
    Ok(())
}

#[derive(Accounts)]
#[instruction(tradeAccountId: String, bagOrderId: String)]
pub struct CloseBagOrder<'info> {
    #[account(
        mut, 
        seeds = [b"bagOrder", tradeAccountId.as_bytes(), bagOrderId.as_bytes()],
        close = signer,
        bump
    )]
    pub bag_order: Account<'info, BagOrder>, // 持仓单 PDA

    #[account(mut)]
    pub signer: Signer<'info>,
}

// 限制仅限合约所有者调用
pub fn close_bag_order_check(ctx: &Context<CloseBagOrder>) -> Result<()> {
    require_keys_eq!(
        ctx.accounts.signer.key(),
        OWNER.parse::<Pubkey>().unwrap(),
        errors::ErrorCode::NotOwner
    );
    Ok(())
}