import * as anchor from "@coral-xyz/anchor";
import { Program } from "@coral-xyz/anchor";
import { Keypair, PublicKey } from '@solana/web3.js'
import { MarsBettaTradeDapp } from "../target/types/mars_betta_trade_dapp";
import { BN } from "@coral-xyz/anchor";
import {
  TOKEN_PROGRAM_ID,
  TOKEN_2022_PROGRAM_ID,
  getAssociatedTokenAddress,
  getAccount,
} from "@solana/spl-token";

describe("mars-betta-trade-dapp", () => {
  // Configure the client to use the local cluster.
  anchor.setProvider(anchor.AnchorProvider.env());

  const program = anchor.workspace.marsBettaTradeDapp as Program<MarsBettaTradeDapp>;

  const mint = new PublicKey("Gh9ZwEmdLJ8DscKNTkTqPbNwLNNBjuSzaG9Vp2KGtKJr");
  const lbPoolId = "2";
  const tradeAccountId = "159635576";
  const bagOrderId = "1952267247548211202";

  // // ------ 初始化保证金池 6bEyr5UpvTHyeUPMcDWK3yBXMSfr42VwBx4pH4EZiou4
  // it('InitLB Counter', async () => {

  //   const seeds = [Buffer.from("token-margin")];
  //   const [marginTokenPool, _bump] = anchor.web3.PublicKey.findProgramAddressSync(seeds, program.programId);

  //   const tx = await program.methods
  //     .initMarginPool()
  //     .accounts({
  //       mint: mint,
  //       tokenProgram: TOKEN_PROGRAM_ID,
  //       marginTokenPool: marginTokenPool
  //     })
  //     .rpc();
  //   console.log("InitMarginPoolTX", tx);
  // })
 
  // // ------ 初始化LB池 6bEyr5UpvTHyeUPMcDWK3yBXMSfr42VwBx4pH4EZiou4
  // it('InitLB Counter', async () => {

  //   const seeds = [Buffer.from("token-LB"), Buffer.from(lbPoolId)];
  //   const [lbTokenAccount, _bump] = anchor.web3.PublicKey.findProgramAddressSync(seeds, program.programId);

  //   const tx = await program.methods
  //     .initLb(lbPoolId)
  //     .accounts({
  //       mint: mint,
  //       tokenProgram: TOKEN_PROGRAM_ID,
  //       lbTokenAccount: lbTokenAccount
  //     })
  //     .rpc();
  //   console.log("InitLBTX", tx);
  // })
  
  // // ------ 初始化用户资金账户 9Cw2mNWyPXrq9HbvSBiaypVSMkekjcEv1uEW5u9HgZ8h
  // it('InitTradeAccount Counter', async () => {
  //   const seeds = [Buffer.from("token-tradeAccount"), Buffer.from(tradeAccountId)];
  //   const [tradeTokenAccount, _bump] = anchor.web3.PublicKey.findProgramAddressSync(seeds, program.programId);

  //   const tx = await program.methods
  //     .initAccount(tradeAccountId)
  //     .accounts({
  //       mint: mint,
  //       tokenProgram: TOKEN_PROGRAM_ID,
  //       tradeTokenAccount: tradeTokenAccount
  //     })
  //     .rpc();
  //   console.log("InitTradeAccountTX", tx);
  // })

  // // ------ 初始化持仓订单
  // it('InitBagOrder Counter', async () => {
  //   const seeds = [Buffer.from("bagOrder"), Buffer.from(tradeAccountId), Buffer.from(bagOrderId)];
  //   const [bagOrder, _bump] = anchor.web3.PublicKey.findProgramAddressSync(seeds, program.programId);

  //   const initBagOrderTx = await program.methods
  //     .initBagOrder(tradeAccountId, bagOrderId)
  //     .accounts({bagOrder: bagOrder})
  //     .rpc();

  //   console.log("InitBagOrderTX: ", initBagOrderTx);
  // })

  // ------ 关闭持仓订单
  // it('CloseBagOrder Counter', async () => {
  //   const seeds = [Buffer.from("bagOrder"), Buffer.from(tradeAccountId), Buffer.from(bagOrderId)];
  //   const [bagOrder, _bump] = anchor.web3.PublicKey.findProgramAddressSync(seeds, program.programId);

  //   const closeAccountTx = await program.methods
  //     .closeBagOrder(tradeAccountId, bagOrderId)
  //     .accounts({bagOrder: bagOrder})
  //     .rpc();
  //   console.log("CloseBagOrderTx: ", closeAccountTx);
  // })

  // ------ 充值
  // it('Recharge Counter', async () => {
  //   const fromTokenAccount = await getAssociatedTokenAddress(
  //     mint,
  //     program.provider.publicKey,
  //     false,
  //     TOKEN_PROGRAM_ID, 
  //   );
  //   const toProgramAddress = "3MRXecR94SRnELopiHmf1jrTdDACSwdAFgBhUbuqaBeo";
  //   const toProgramId = new anchor.web3.PublicKey(toProgramAddress);
    
  //   const rechargeTx = await program.methods
  //     .recharge(new BN(100))
  //     .accounts({mint: mint, from: fromTokenAccount, to: toProgramId, tokenProgram: TOKEN_PROGRAM_ID})
  //     .rpc();
  //   console.log("RechargeTx: ", rechargeTx);
  // })

  // // ------ 出金到签名地址
  // it('Withdraw Counter', async () => {
  //   const withdrawTx = await program.methods
  //     .withdraw(tradeAccountId, new BN(1000000))
  //     .accounts({
  //       mint: mint, 
  //       tokenProgram: TOKEN_PROGRAM_ID,
  //     })
  //     .rpc();
  //   console.log("WithdrawTx: ", withdrawTx);
  // })

  // ------ 成交记录成交
  // it('Tradeing Counter', async () => {
  //   // 持仓单
  //   const bagOrderSeeds = [Buffer.from("bagOrder"), Buffer.from(tradeAccountId), Buffer.from(bagOrderId)];
  //   const [bagOrder, _bump] = anchor.web3.PublicKey.findProgramAddressSync(bagOrderSeeds, program.programId);
  //   // 成交记录
  //   const tradeRecord = [
  //     '【Open】symbol: EURUSD, startPrice：10000，volume: 1, margin: 100000000, leverageMultiple: 1, transactionFee: 20000, inventoryFee: 60000', 
  //     '【Close】symbol: EURUSD, startPrice：10000，volume: 1, margin: 100000000, leverageMultiple: 1, transactionFee: 20000, inventoryFee: 60000'
  //   ];

  //   try {
  //     const tradeingTx = await program.methods
  //       .tradeing(tradeAccountId, bagOrderId,

  //         // 创建订单
  //         // tradeRecord,            // 成交记录
  //         // "20",                   // 订单模式
  //         // "EURUSD",               // 交易品种
  //         // "10",                   // Buy/Sell
  //         // new BN(2),              // 订单手数
  //         // "10",                   // 保证金类型
  //         // new BN(2 * 100000),  // 基础保证金WWW
  //         // new BN(2 * 100000),  // 订单保证金
  //         // new BN(1.05085000),     // 开仓均价
  //         // new BN(1),              // 杠杆倍数
  //         // new BN(100),              // 手续费
  //         // new BN(300),            // 库存费
  //         // null,                   // 止盈
  //         // null,                   // 止损
  //         // new BN(0 * 100000),             // 盈亏
  //         // new BN(0 * 100000),             // 保证金（旧）
  //         // new BN(2 * 100000),             // 保证金（新）

  //         // 平仓订单
  //         tradeRecord,            // 成交记录
  //         "20",                   // 订单模式
  //         "EURUSD",               // 交易品种
  //         "10",                   // Buy/Sell
  //         new BN(1),              // 订单手数
  //         "10",                   // 保证金类型
  //         new BN(1 * 100000),  // 基础保证金WWW
  //         new BN(1 * 100000),  // 订单保证金
  //         new BN(1.05085000),     // 开仓均价
  //         new BN(1),              // 杠杆倍数
  //         new BN(100),              // 手续费
  //         new BN(300),            // 库存费
  //         null,                   // 止盈
  //         null,                   // 止损
  //         new BN(2 * 100000),             // 盈亏
  //         new BN(2 * 100000),             // 保证金（旧）
  //         new BN(1 * 100000),             // 保证金（新）
  //       )       
  //       .accounts({
  //         mint: mint, 
  //         bagOrder: bagOrder,
  //         tokenProgram: TOKEN_PROGRAM_ID,
  //       })
  //       .rpc();
    
  //     console.log("TradeingTx: ", tradeingTx);
  //   } catch (_err) {
  //       console.log("Error:", _err);
  //   }
  // })

  // // ------ 添加/减少保证金
  // it("AddSubMargin!", async () => {
  //   // 用户持仓单PDA
  //   const seeds = [Buffer.from("bagOrder"), Buffer.from(tradeAccountId), Buffer.from(bagOrderId)];
  //   const [bagOrder, _bump] = anchor.web3.PublicKey.findProgramAddressSync(seeds, program.programId);

  //   // 添加/减少保证金
  //   const addSubMarginTx = await program.methods
  //     .addSubMargin(tradeAccountId, bagOrderId, new BN(1 * 100000))
  //     .accounts({
  //       mint: mint, 
  //       bagOrder: bagOrder,
  //       tokenProgram: TOKEN_PROGRAM_ID,
  //     })
  //     .rpc();
  //   console.log("AddSubMarginTx: ", addSubMarginTx);
  // });

  // ------ 读取程序数据
  it("query AccountInfo!", async () => {
    // 本地钱包主地址查询
    const mainAddress = new PublicKey("36LtzERPXcPR7JvNX49JcxGaCVWBGvVw4YQsZxiwrysd");
    const mainToken = await getAssociatedTokenAddress(
      mint,
      mainAddress
    );
    const mainInfo = await getAccount(
      program.provider.connection,
      mainToken
    );
    console.log("main Token Account", mainInfo);

    // // 保证金池池查询
    // const [marginTokenPool, marginBump] = anchor.web3.PublicKey.findProgramAddressSync(
    //   [Buffer.from("token-margin")],
    //   program.programId,
    // );
    // const lbInfo = await getAccount(
    //   program.provider.connection,
    //   marginTokenPool
    // );
    // console.log("LB Token Account", lbInfo);

    // // LB池查询
    // const [lbToken, lbBump] = anchor.web3.PublicKey.findProgramAddressSync(
    //   [Buffer.from("token-LB"), Buffer.from(lbPoolId)],
    //   program.programId,
    // );
    // const lbInfo = await getAccount(
    //   program.provider.connection,
    //   lbToken
    // );
    // console.log("LB Token Account", lbInfo);

    // TradeAccount交易账号查询
    const [tradeToken, tradeBump] = anchor.web3.PublicKey.findProgramAddressSync(
      [Buffer.from("token-tradeAccount"), Buffer.from(tradeAccountId)],
      program.programId,
    );
    const tradeInfo = await getAccount(
      program.provider.connection,
      tradeToken
    );
    console.log("Trade Token Account", tradeInfo);

    // // PDA持仓信息查询
    // const seeds = [Buffer.from("bagOrder"), Buffer.from(tradeAccountId), Buffer.from(bagOrderId)];
    // const [bagOrder, _bump] = anchor.web3.PublicKey.findProgramAddressSync(seeds, program.programId);
    // const infoStruct = await program.account.bagOrder.fetch(bagOrder);
    // console.log(bagOrder);
    // console.log("PDA BagOrder", infoStruct);
  });

  // ------------------------------ 添加/减少保证金 ------------------------------
  // it("InitFollowPool!", async () => {
  //   const fromTokenAccount = await getAssociatedTokenAddress(
  //     mint,
  //     program.provider.publicKey,
  //     false,
  //     TOKEN_PROGRAM_ID,
  //   );

  //   const protocolVaultAddress = "5u3KCquGLaqRfUtvNh6x6oS87dwVCUVd6RNsowQCWB45";
  //   const protocolVault = new anchor.web3.PublicKey(protocolVaultAddress);
  //   const protocolVaultToken = await getAssociatedTokenAddress(
  //     mint,
  //     protocolVault,
  //     false,
  //     TOKEN_PROGRAM_ID,
  //   );


  //   const mainAccountId = "115695212";
  //   const followAccountId = "199028473";
  //   // 用户持仓单PDA
  //   const seeds1 = [Buffer.from("token-tradeAccount"), Buffer.from(mainAccountId)];
  //   const [mainAccount, _bump1] = anchor.web3.PublicKey.findProgramAddressSync(seeds1, program.programId);
    
  //   const seeds2 = [Buffer.from("token-tradeAccount"), Buffer.from(followAccountId)];
  //   const [followAccount, _bump2] = anchor.web3.PublicKey.findProgramAddressSync(seeds2, program.programId);

  //   // 添加/减少保证金
  //   const initFollowPoolTx = await program.methods
  //     .initFollowPool(followAccountId, mainAccountId, "wynn", new BN(100 * 1000000), new BN(100 * 1000000))
  //     .accounts({
  //       mint: mint, 
  //       protocolVault: protocolVaultToken,
  //       mainAccount: mainAccount,
  //       followAccount: followAccount,
  //       tokenProgram: TOKEN_PROGRAM_ID,
  //     })
  //     .rpc();
  //   console.log("initFollowPoolTx: ", initFollowPoolTx);
  // });

});
