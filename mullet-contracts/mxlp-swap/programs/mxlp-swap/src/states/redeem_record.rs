use anchor_lang::prelude::*;

// 赎回记录PDA
#[account]
#[derive(InitSpace, Debug)]
pub struct RedeemRecord {

    // 绑定赎回地址
    pub redeem_address: Pubkey,

    // MXLP数量
    pub mxlp_amount: u64,
    
}
