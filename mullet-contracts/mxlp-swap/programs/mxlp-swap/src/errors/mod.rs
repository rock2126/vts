use anchor_lang::prelude::*;

#[error_code]
pub enum ErrorCode {
    
    #[msg("Repeat Apply Redeem")]
    RepeatApplyRedeem,
    
    #[msg("Only owner can call this function!")]
    NotOwner,
}

