use anchor_lang::prelude::*;

// MXLP代币管理PDA
#[account]
#[derive(InitSpace, Debug)]
pub struct MxlpManage {

    // 累计铸造数量
    pub total_minted: u64,

    // 累计销毁数量
    pub total_burned: u64,
    
}