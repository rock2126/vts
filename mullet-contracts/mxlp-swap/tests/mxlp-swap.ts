import * as anchor from "@coral-xyz/anchor";
import { Program, BN } from "@coral-xyz/anchor";
import { MxlpSwap } from "../target/types/mxlp_swap";
import { PublicKey } from '@solana/web3.js'
import { TOKEN_PROGRAM_ID, TOKEN_2022_PROGRAM_ID, getAssociatedTokenAddress, getAssociatedTokenAddressSync, getAccount, getMint } from "@solana/spl-token";

describe("mxlp-swap", () => {
  // Configure the client to use the local cluster.
  anchor.setProvider(anchor.AnchorProvider.env());

  const program = anchor.workspace.mxlpSwap as Program<MxlpSwap>;
  const usdc_mint = new PublicKey("Gh9ZwEmdLJ8DscKNTkTqPbNwLNNBjuSzaG9Vp2KGtKJr");
  const [mxlp_mint, mxlp_bump] = anchor.web3.PublicKey.findProgramAddressSync(
    [Buffer.from("mxlp-mint")],
    program.programId,
  );

  // // 创建MXLP代币工厂
  // it("Is InitMxlp!", async () => {
  //   const tx = await program.methods
  //     .createMxlp()
  //     .accounts({
  //       usdcMint: usdc_mint,
  //       tokenProgram: TOKEN_PROGRAM_ID,
  //     })
  //     .rpc();
  //   console.log("Your transaction signature", tx);

  //   // > Program logged: "Init MXLP Mint Account: 3PBVLgfQKkpBhVf2YTdn9ivC8RhWJUcPntfqsayFAmEB"
  //   // > Program logged: "Init MXLP Manage Account: 2dhFXoAG5BhE6JvV9GLRBWUJ4ULowq24udbgbTCxDq1f"
  //   // > Program logged: "Init USDC_POOL Account: 8eJHRYCogvikZCBDG8cKPcsqwWjyWedSAFtNwyYBkbac"
  //   // > Program logged: "Init MXLP_POOL Account: GoVRGHvifjG1YiS4hk94AREFkkH1fB1KRin4cUaToErP"
  // });
  
  // // 使用USDC申购MXLP代币
  // it("Is PurchaseMxlp!", async () => {
  //   // 申购USDC代币账户
  //   const purchaseUsdcAccount = await getAssociatedTokenAddress(
  //     usdc_mint,
  //     program.provider.publicKey,
  //     false,
  //     TOKEN_PROGRAM_ID,
  //   );
  //   // 金库
  //   const lpVaultAddress = "9DpsVGhz6kbfbJTjt44nzEAvkmoTeo8ZW9XkSuhc3LLD";
  //   const lpVaultPubkey = new anchor.web3.PublicKey(lpVaultAddress);
  //   const lpVault = getAssociatedTokenAddressSync(
  //       usdc_mint,      // 代币 mint 地址
  //       lpVaultPubkey,     // 所有者地址
  //       true,     // allowOwnerOffCurve (设为 true 来允许离线曲线地址)
  //       TOKEN_PROGRAM_ID,
  //   );

  //   const tx = await program.methods
  //     .purchaseMxlp(new BN(102 * 1000000))
  //     .accounts({
  //       usdcMint: usdc_mint,
  //       lpVault: lpVault,
  //       purchaseUsdcAccount: purchaseUsdcAccount,
  //       tokenProgram: TOKEN_PROGRAM_ID,
  //     })
  //     .rpc();
  //   console.log("Your transaction signature", tx);
  // });
  
  // // 销毁MXLP代币赎回USDC
  // it("Is RedeemMxlp!", async () => {
  //   // 赎回MXLP代币账户
  //   const redeemMxlpAccount = await getAssociatedTokenAddress(
  //     mxlp_mint,
  //     program.provider.publicKey,
  //     false,
  //     TOKEN_PROGRAM_ID,
  //   );

  //   const tx = await program.methods
  //     .redeemMxlp(new BN(10 * 1000000))
  //     .accounts({
  //       mxlpMint: mxlp_mint,
  //       redeemMxlpAccount: redeemMxlpAccount,
  //       tokenProgram: TOKEN_PROGRAM_ID,
  //     })
  //     .rpc();
  //   console.log("Your transaction signature", tx);
  // });


  // // 赎回审核触发
  // it("Is RedeemAudit!", async () => {
  //   // 赎回USDC代币账户
  //   const redeemUsdcAccount = await getAssociatedTokenAddress(
  //     usdc_mint,
  //     program.provider.publicKey,
  //     false,
  //     TOKEN_PROGRAM_ID,
  //   );
  //   // 赎回MXLP代币账户
  //   const redeemMxlpAccount = await getAssociatedTokenAddress(
  //     mxlp_mint,
  //     program.provider.publicKey,
  //     false,
  //     TOKEN_PROGRAM_ID,
  //   );
  //   // 金库
  //   const lpVaultAddress = "9DpsVGhz6kbfbJTjt44nzEAvkmoTeo8ZW9XkSuhc3LLD";
  //   const lpVaultPubkey = new anchor.web3.PublicKey(lpVaultAddress);
  //   const lpVault = getAssociatedTokenAddressSync(
  //       usdc_mint,      // 代币 mint 地址
  //       lpVaultPubkey,     // 所有者地址
  //       true,     // allowOwnerOffCurve (设为 true 来允许离线曲线地址)
  //       TOKEN_PROGRAM_ID,
  //   );

  //   const tx = await program.methods
  //     .redeemAudit(program.provider.publicKey, true)
  //     .accounts({
  //       usdcMint: usdc_mint,
  //       mxlpMint: mxlp_mint,
  //       redeemUsdcAccount: redeemUsdcAccount,
  //       redeemMxlpAccount: redeemMxlpAccount,
  //       lpVault: lpVault,
  //       tokenProgram: TOKEN_PROGRAM_ID,
  //     })
  //     .rpc();
  //   console.log("Your transaction signature", tx);
  // });

  // 查询赎回MXLP代币申请PDA
  it("QueryInfo!", async () => {
    // USDC 赎回流动性池 8eJHRYCogvikZCBDG8cKPcsqwWjyWedSAFtNwyYBkbac
    const [usdcPoolToken, usdcPoolBump] = anchor.web3.PublicKey.findProgramAddressSync([Buffer.from("usdc-pool")], program.programId);
    const usdcPoolInfo = await getAccount(program.provider.connection, usdcPoolToken);
    console.log("UsdcPool Token Account", usdcPoolInfo);

    // MXLP 赎回流动性池 GoVRGHvifjG1YiS4hk94AREFkkH1fB1KRin4cUaToErP
    const [mxlpPoolToken, mxlpPoolBump] = anchor.web3.PublicKey.findProgramAddressSync([Buffer.from("mxlp-pool")], program.programId);
    const mxlpPoolInfo = await getAccount(program.provider.connection, mxlpPoolToken);
    console.log("MxlpPool Token Account", mxlpPoolInfo);

    // // MXLP代币管理
    // const [mxlpManage, mxlpManageBump] = anchor.web3.PublicKey.findProgramAddressSync([Buffer.from("mxlp-manage")], program.programId);
    // const mxlpManageInfo = await program.account.mxlpManage.fetch(mxlpManage);
    // console.log("PDA mxlpManageInfo", mxlpManageInfo);
    // console.log("PDA totalMinted", mxlpManageInfo.totalMinted.toNumber());
    // console.log("PDA totalBurned", mxlpManageInfo.totalBurned.toNumber());
    
    // // 赎回MXLP代币PDA查询
    // const [redeemRecord, redeemRecordBump] = anchor.web3.PublicKey.findProgramAddressSync(
    //   [Buffer.from("redeem-record"), program.provider.publicKey.toBuffer()],
    //   program.programId,
    // );
    // const redeemRecordInfo = await program.account.redeemRecord.fetch(redeemRecord);
    // console.log("PDA redeemRecordInfo", redeemRecordInfo);
  });

});
