declare namespace Agent {
  type UserType = 'AGENT' | 'USER'

  /**
   * 等级评估周期（MONTHLY-每月；SEMIANNUALLY-每半年；QUARTERLY-每季度；CUMULATIVE-累计）
   */
  type EvaluationPeriod = 'MONTHLY' | 'SEMIANNUALLY' | 'QUARTERLY' | 'CUMULATIVE'

  /**
   * 统计周期（DAY-天；WEEK-周；MONTH-月；QUARTER-季度）
   */
  type StatisticPeriod = 'DAY' | 'WEEK' | 'MONTH' | 'QUARTER'

  /**
   *
   * 奖劢方式（FIXED_AMOUNT-固定金额；NET_DEPOSIT_PERCENTAGE-净入金百分比；FEE_PERCENTAGE-手续费百分比；PROFIT_LOSS_PERCENTAGE-盈亏百分比）
   */
  type RebateType = 'FIXED_AMOUNT' | 'NET_DEPOSIT_PERCENTAGE' | 'FEE_PERCENTAGE' | 'PROFIT_LOSS_PERCENTAGE'

  /**
   * 结算状态（UNSETTLED-未结算；SETTLED-已结算）
   */
  type SettlementStatus = 'SETTLED' | 'UNSETTLED'

  /**
   * 交易方向（BUY-买入；SELL-卖出）
   */
  type TradeDirection = 'SELL' | 'BUY'

  // 钱包余额-返回
  type UserInfo = {
    /**
     * 名下客户累计产生佣金
     */
    accumulatedCommission?: number
    /**
     * 所属代理商ID
     */
    agentId?: number
    /**
     * 搜索的用户列表
     */
    children?: TreeUsersVO[]
    /**
     * 创建时间
     */
    createTime?: string
    /**
     * 邮箱
     */
    email?: string
    /**
     * 产生佣金
     */
    generateCommission?: number
    /**
     * 交易手续费
     */
    handlingFee?: number
    /**
     * 是否有子级,true有,false没有
     */
    hasChildren?: boolean
    /**
     * 主键
     */
    id?: number
    /**
     * 邀请码
     */
    invitationCode?: string
    /**
     * 是否已删除
     */
    isDeleted?: number
    /**
     * 等级模式ID
     */
    levelId?: number
    /**
     * 代理商等级模式 (single,multiple)
     */
    levelMode?: string
    /**
     * 钱包余额
     */
    money?: number
    /**
     * 净入金
     */
    netDeposit?: number
    /**
     * 客户数量
     */
    numberOfCustomers?: number
    /**
     * 密码
     */
    password?: string
    /**
     * 手机
     */
    phone?: string
    /**
     * 手机号码区域代码
     */
    phoneAreaCode?: string
    /**
     * 备注
     */
    remark?: string
    /**
     * 总入金
     */
    totalDeposit?: number
    /**
     * 总出金
     */
    totalWithdrawal?: number
    /**
     * 交易手数
     */
    tradeVolume?: number
    /**
     * 未返佣余额
     */
    unsettledRebateBalance?: number
    /**
     * 姓名
     */
    userName?: string
    /**
     * 用户类型(1普通用户，2代理商)
     */
    userType?: UserType
    /**
     * 账号
     */
    userUid?: string
    /**
     * 钱包余额
     */
    walletBalance?: number
    [property: string]: any
  }

  // ClientInfo-返回
  type ClientInfo = {
    /**
     * 名下客户累计产生佣金
     */
    accumulatedCommission?: number
    /**
     * 所属代理商ID
     */
    agentId?: number
    /**
     * 邮箱
     */
    email?: string
    /**
     * 产生佣金
     */
    generateCommission?: number
    /**
     * 交易手续费
     */
    handlingFee?: number
    /**
     * 钱包余额
     */
    money?: number
    /**
     * 净入金
     */
    netDeposit?: number
    /**
     * 客户数量
     */
    numberOfCustomers?: number
    /**
     * 密码
     */
    password?: string
    /**
     * 手机
     */
    phone?: string
    /**
     * 手机号码区域代码
     */
    phoneAreaCode?: string
    /**
     * 备注
     */
    remark?: string
    /**
     * 总入金
     */
    totalDeposit?: number
    /**
     * 总出金
     */
    totalWithdrawal?: number
    /**
     * 交易手数
     */
    tradeVolume?: number
    /**
     * 未返佣余额
     */
    unsettledRebateBalance?: number
    /**
     * 姓名
     */
    userName?: string
    /**
     * 用户类型(1普通用户，2代理商)
     */
    userType?: UserType
    /**
     * 账号
     */
    userUid?: string
    /**
     * 钱包余额
     */
    walletBalance?: number
    [property: string]: any
  }

  /**
   * TradeAccountList
   */
  type TradeAccountList = {
    /**
     * 交易账户名称
     */
    name?: string
    /**
     * 交易账户ID
     */
    tradeAccountId: number
    [property: string]: any
  }

  // 返佣统计 参数
  type CommissionRecordsCountParams = {
    /**
     * 代理商ID
     */
    agentId?: number
    /**
     * 平仓时间
     */
    closeTime?: string
    /**
     * 当前页
     */
    current?: number
    /**
     * 交易手续费
     */
    handlingFee?: number
    /**
     * 主键
     */
    id?: number
    /**
     * 是否已删除
     */
    isDeleted?: number
    /**
     * 返佣层级模式 (single,multiple)
     */
    levelMode?: string
    /**
     * 净入金
     */
    netDeposit?: number
    /**
     * 开仓时间
     */
    openTime?: string
    /**
     * 订单号
     */
    orderNo?: string
    /**
     * 订单时间，统计周期触发用
     */
    orderTime?: string
    /**
     * 已实现盈亏
     */
    realizedProfitLoss?: number
    /**
     * 返佣佣金
     */
    rebateCommission?: number
    /**
     * 返佣配置ID，返佣结算触发时用来查询最新的统计周期
     */
    rebateConfigId?: number
    /**
     * 获得返佣客户
     */
    rebateCustomer?: string
    /**
     *
     * 奖劢方式（FIXED_AMOUNT-固定金额；NET_DEPOSIT_PERCENTAGE-净入金百分比；FEE_PERCENTAGE-手续费百分比；PROFIT_LOSS_PERCENTAGE-盈亏百分比）
     */
    rebateType?: RebateType
    /**
     * 结算结束时间
     */
    settlementEndTime?: string
    /**
     * 结算开始时间
     */
    settlementStartTime?: string
    /**
     * 结算状态（UNSETTLED-未结算；SETTLED-已结算）
     */
    settlementStatus?: SettlementStatus
    /**
     * 结算时间
     */
    settlementTime?: string
    /**
     * 每页的数量
     */
    size?: number
    /**
     * 交易品种
     */
    symbol?: string
    /**
     * 交易账户
     */
    tradeAccountId?: number
    /**
     * 交易方向（BUY-买入；SELL-卖出）
     */
    tradeDirection?: TradeDirection
    /**
     * 交易手数
     */
    tradeVolume?: number
    /**
     * 客户姓名
     */
    userName?: string
    /**
     * 客户UID
     */
    userUid?: string
    [property: string]: any
  }
  /**
   * CommissionRecordsCount
   * 返佣统计 返回
   */
  type CommissionRecordsCount = {
    /**
     * 已实现盈亏
     */
    profitLossAmount?: number
    /**
     * 已结算佣金
     */
    settledCommission?: number
    /**
     * 交易量
     */
    tradingVolume?: number
    /**
     * 未结算佣金
     */
    unsettledCommission?: number
    [property: string]: any
  }

  // 返佣统计 参数
  type CommissionRecordsPageListParams = {
    /**
     * 代理商ID
     */
    agentId?: number
    /**
     * 平仓时间
     */
    closeTime?: string
    /**
     * 当前页
     */
    current?: number
    /**
     * 交易手续费
     */
    handlingFee?: number
    /**
     * 主键
     */
    id?: number
    /**
     * 是否已删除
     */
    isDeleted?: number
    /**
     * 返佣层级模式 (single,multiple)
     */
    levelMode?: string
    /**
     * 净入金
     */
    netDeposit?: number
    /**
     * 开仓时间
     */
    openTime?: string
    /**
     * 订单号
     */
    orderNo?: string
    /**
     * 订单时间，统计周期触发用
     */
    orderTime?: string
    /**
     * 已实现盈亏
     */
    realizedProfitLoss?: number
    /**
     * 返佣佣金
     */
    rebateCommission?: number
    /**
     * 返佣配置ID，返佣结算触发时用来查询最新的统计周期
     */
    rebateConfigId?: number
    /**
     * 获得返佣客户
     */
    rebateCustomer?: string
    /**
     *
     * 奖劢方式（FIXED_AMOUNT-固定金额；NET_DEPOSIT_PERCENTAGE-净入金百分比；FEE_PERCENTAGE-手续费百分比；PROFIT_LOSS_PERCENTAGE-盈亏百分比）
     */
    rebateType?: RebateType
    /**
     * 结算结束时间
     */
    settlementEndTime?: string
    /**
     * 结算开始时间
     */
    settlementStartTime?: string
    /**
     * 结算状态（UNSETTLED-未结算；SETTLED-已结算）
     */
    settlementStatus?: SettlementStatus
    /**
     * 结算时间
     */
    settlementTime?: string
    /**
     * 每页的数量
     */
    size?: number
    /**
     * 交易品种
     */
    symbol?: string
    /**
     * 交易账户
     */
    tradeAccountId?: number
    /**
     * 交易方向（BUY-买入；SELL-卖出）
     */
    tradeDirection?: TradeDirection
    /**
     * 交易手数
     */
    tradeVolume?: number
    /**
     * 客户姓名
     */
    userName?: string
    /**
     * 客户UID
     */
    userUid?: string
    [property: string]: any
  }

  /**
   * CommissionRecords对象，代理商返佣记录表
   * 返佣统计 参数
   */
  type CommissionRecordsPageListItem = {
    /**
     * 代理商ID
     */
    agentId?: number
    /**
     * 平仓时间
     */
    closeTime?: string
    /**
     * 交易手续费
     */
    handlingFee?: number
    /**
     * 主键
     */
    id: number
    /**
     * 是否已删除
     */
    isDeleted?: number
    /**
     * 返佣层级模式 (single,multiple)
     */
    levelMode?: string
    /**
     * 净入金
     */
    netDeposit?: number
    /**
     * 开仓时间
     */
    openTime?: string
    /**
     * 订单号
     */
    orderNo?: string
    /**
     * 订单时间，统计周期触发用
     */
    orderTime?: string
    /**
     * 已实现盈亏
     */
    realizedProfitLoss?: number
    /**
     * 返佣佣金
     */
    rebateCommission?: number
    /**
     * 返佣配置ID，返佣结算触发时用来查询最新的统计周期
     */
    rebateConfigId?: number
    /**
     * 获得返佣客户
     */
    rebateCustomer?: string
    /**
     *
     * 奖劢方式（FIXED_AMOUNT-固定金额；NET_DEPOSIT_PERCENTAGE-净入金百分比；FEE_PERCENTAGE-手续费百分比；PROFIT_LOSS_PERCENTAGE-盈亏百分比）
     */
    rebateType?: RebateType
    /**
     * 结算状态（UNSETTLED-未结算；SETTLED-已结算）
     */
    settlementStatus?: SettlementStatus
    /**
     * 结算时间
     */
    settlementTime?: string
    /**
     * 交易品种
     */
    symbol?: string
    /**
     * 交易账户
     */
    tradeAccountId?: number
    /**
     * 交易方向（BUY-买入；SELL-卖出）
     */
    tradeDirection?: TradeDirection
    /**
     * 交易手数
     */
    tradeVolume?: number
    /**
     * 客户姓名
     */
    userName?: string
    /**
     * 客户UID
     */
    userUid?: string
    [property: string]: any
  }

  // 钱包流水分页-参数
  type WithdrawalRecordPageListParams = {
    [property: string]: any
  }
  // 钱包流水分页-列表
  type WithdrawalRecordPageListItem = {
    /**
     * 代理编号
     */
    agentId?: number
    /**
     * 金额
     */
    amount?: number
    /**
     * 当前页
     */
    current?: number
    /**
     * 主键
     */
    id?: number
    /**
     * 是否已删除
     */
    isDeleted?: number
    /**
     * 剩余钱包余额
     */
    remainingBalance?: number
    /**
     * 备注
     */
    remark?: string
    /**
     * 审核方式（人工审核，自动审核）
     */
    reviewMethod?: string
    /**
     * 每页的数量
     */
    size?: number
    /**
     * 订单状态(待处理,成功，拒绝)
     */
    status?: string
    /**
     * 转入交易账户
     */
    tradeAccountId?: string
    /**
     * 姓名
     */
    userName?: string
    /**
     * 用户UID
     */
    userUid?: string
    /**
     * 时间
     */
    withdrawalTime?: string
    [property: string]: any
  }

  // 提现-参数
  type SubmitWithdrawalParams = {
    tradeAccountId: number
  }

  /**
   * CommissionRecords对象_1，代理商返佣记录表
   * 代理佣金明细分页-列表
   */
  type AgentCommissionDetailsPageListItem = {
    /**
     * 代理商ID
     */
    agentId?: number
    /**
     * 平仓时间
     */
    closeTime?: string
    /**
     * 交易手续费
     */
    handlingFee?: number
    /**
     * 主键
     */
    id?: number
    /**
     * 是否已删除
     */
    isDeleted?: number
    /**
     * 返佣层级模式 (single,multiple)
     */
    levelMode?: string
    /**
     * 净入金
     */
    netDeposit?: number
    /**
     * 开仓时间
     */
    openTime?: string
    /**
     * 订单号
     */
    orderNo?: string
    /**
     * 订单时间，统计周期触发用
     */
    orderTime?: string
    /**
     * 已实现盈亏
     */
    realizedProfitLoss?: number
    /**
     * 返佣佣金
     */
    rebateCommission?: number
    /**
     * 返佣配置ID，返佣结算触发时用来查询最新的统计周期
     */
    rebateConfigId?: number
    /**
     * 获得返佣客户
     */
    rebateCustomer?: string
    /**
     *
     * 奖劢方式（FIXED_AMOUNT-固定金额；NET_DEPOSIT_PERCENTAGE-净入金百分比；FEE_PERCENTAGE-手续费百分比；PROFIT_LOSS_PERCENTAGE-盈亏百分比）
     */
    rebateType?: RebateType
    /**
     * 结算状态（UNSETTLED-未结算；SETTLED-已结算）
     */
    settlementStatus?: SettlementStatus
    /**
     * 结算时间
     */
    settlementTime?: string
    /**
     * 交易品种
     */
    symbol?: string
    /**
     * 交易账户
     */
    tradeAccountId?: number
    /**
     * 交易方向（BUY-买入；SELL-卖出）
     */
    tradeDirection?: TradeDirection
    /**
     * 交易手数
     */
    tradeVolume?: number
    /**
     * 客户姓名
     */
    userName?: string
    /**
     * 客户UID
     */
    userUid?: string
    [property: string]: any
  }

  type AgentCountData = {
    agentLevelConfigVO?: AgentLevelConfigInfo
    /**
     * 佣金折线列表
     */
    commissionDataVOList?: CommissionDataVO[]
    /**
     * 邀请链接
     */
    invitationLink?: string
    /**
     * 邀请成功人数折线列表
     */
    invitesVOList?: InvitesVO[]
    levelConfigCountVO?: LevelConfigCountVO
    /**
     * 钱包余额
     */
    walletBalance?: number
    /**
     * 邀请成功人数折线列表
     */
    invitationCountVO?: InvitationCountVO
    /**
     * 代理商等级配置列表
     */
    agentMultiLevelVO?: AgentMultiLevelVO
    [property: string]: any
  }

  /**
   * AgentLevelConfigInfo，代理商等级配置表
   */
  type AgentLevelConfigInfo = {
    /**
     * 等级评估周期（MONTHLY-每月；SEMIANNUALLY-每半年；QUARTERLY-每季度；CUMULATIVE-累计）
     */
    evaluationPeriod?: EvaluationPeriod
    /**
     * 主键
     */
    id?: number
    /**
     * 等级列表
     */
    levelConfigVOList?: LevelConfig[]
    /**
     * 等级名称
     */
    levelName?: string
    /**
     * 多层级模式列表
     */
    multiLevelConfigVOList?: MultiLevelConfigInfo[]
    /**
     * 净入金值
     */
    netDeposit?: number
    /**
     * 净值
     */
    netValue?: number
    /**
     * 等级模式返佣配置列表
     */
    rebateConfigVOList?: RebateConfigInfo[]
    /**
     * 交易手数值
     */
    tradeVolume?: number
    /**
     * 交易人数
     */
    userCount?: number
    [property: string]: any
  }

  /**
   * 等级评估周期（MONTHLY-每月；SEMIANNUALLY-每半年；QUARTERLY-每季度；CUMULATIVE-累计）
   */
  type EvaluationPeriod = 'MONTHLY' | 'SEMIANNUALLY' | 'QUARTERLY' | 'CUMULATIVE'

  /**
   * LevelConfig，代理商等级配置表
   */
  type LevelConfig = {
    /**
     * 已实现净入金
     */
    achievedNetDeposit?: number
    /**
     * 已实现净值
     */
    achievedNetValue?: number
    /**
     * 已实现交易手数
     */
    achievedTradeVolume?: number
    /**
     * 已实现交易人数
     */
    achievedUserCount?: number
    /**
     * 等级评估周期（MONTHLY-每月；SEMIANNUALLY-每半年；QUARTERLY-每季度；CUMULATIVE-累计）
     */
    evaluationPeriod?: EvaluationPeriod
    /**
     * 主键
     */
    id?: number
    /**
     * 等级名称
     */
    levelName?: string
    /**
     * 多层级模式列表
     */
    multiLevelConfigVOList?: MultiLevelConfigInfo[]
    /**
     * 净入金值
     */
    netDeposit?: number
    /**
     * 净值
     */
    netValue?: number
    /**
     * 等级模式返佣配置列表
     */
    rebateConfigVOList?: RebateConfigInfo[]
    /**
     * 交易手数值
     */
    tradeVolume?: number
    /**
     * 交易人数
     */
    userCount?: number
    /**
     * 用户类型(USER普通用户,AGENT代理商)
     */
    userType?: UserType
    [property: string]: any
  }

  /**
   *
   * 类型（FIXED_AMOUNT-固定金额；NET_DEPOSIT_PERCENTAGE-净入金百分比；FEE_PERCENTAGE-手续费百分比；PROFIT_LOSS_PERCENTAGE-盈亏百分比）
   */
  type RebateType = 'FIXED_AMOUNT' | 'NET_DEPOSIT_PERCENTAGE' | 'FEE_PERCENTAGE' | 'PROFIT_LOSS_PERCENTAGE'

  /**
   * 统计周期（DAY-天；WEEK-周；MONTH-月；QUARTER-季度）
   */
  type StatisticPeriod = 'DAY' | 'WEEK' | 'MONTH' | 'QUARTER'

  type AgentDataCountParams = {
    /**
     * 所属代理商ID
     */
    agentId?: number
    /**
     * 创建时间
     */
    createTime?: string
    /**
     * 邮箱
     */
    email?: string
    /**
     * 结束时间
     */
    endTime?: string
    /**
     * 主键
     */
    id?: number
    /**
     * 邀请码
     */
    invitationCode?: string
    /**
     * 是否已删除
     */
    isDeleted?: number
    /**
     * 等级模式ID
     */
    levelId?: number
    /**
     * 代理商等级模式 (single,multiple)
     */
    levelMode?: LevelMode
    /**
     * 等级名称
     */
    levelName?: string
    /**
     * 钱包余额
     */
    money?: number
    /**
     * 密码
     */
    password?: string
    /**
     * 手机
     */
    phone?: string
    /**
     * 手机号码区域代码
     */
    phoneAreaCode?: string
    /**
     * 备注
     */
    remark?: string
    /**
     * 开始时间
     */
    startTime?: string
    /**
     * 姓名
     */
    userName?: string
    /**
     * 用户类型(1普通用户，2代理商)
     */
    userType?: UserType
    /**
     * 账号
     */
    userUid?: string
    [property: string]: any
  }

  /**
   * 代理商统计
   */
  type AgentDataCountListItem = {
    /**
     * 累计产生佣金
     */
    accumulatedCommission?: number
    /**
     * 产生佣金
     */
    generateCommission?: number
    /**
     * 交易手续费
     */
    handlingFee?: number
    /**
     * 净入金
     */
    netDeposit?: number
    /**
     * 客户数量
     */
    numberOfCustomers?: number
    /**
     * 盈亏
     */
    profitLoss?: number
    /**
     * 总入金
     */
    totalDeposit?: number
    /**
     * 总出金
     */
    totalWithdrawal?: number
    /**
     * 邀请成功人数
     */
    numberOfInvited?: number
    /**
     * 交易量
     */
    tradeVolume?: number
    [property: string]: any
  }

  /**
   * AgentRebateConfigUpdateDTO
   */
  type AgentRebateConfigUpdateParams = {
    /**
     * 代理等级ID
     */
    levelId?: number
    /**
     * 多层级模式列表
     */
    multiLevelConfigDTOList?: MultiLevelConfigInfo[]
    /**
     * 用户ID
     */
    userId: string
    [property: string]: any
  }

  /**
   * /trade-agent/agent/users/getUserInfo
   * Users对象_1，代理商用户
   */
  type UsersInfo = {
    /**
     * 所属代理商ID
     */
    agentId?: number
    /**
     * 创建时间
     */
    createTime?: string
    /**
     * 绑定时间
     */
    bindTime?: string
    /**
     * 邮箱
     */
    email?: string
    /**
     * 主键
     */
    id: number
    /**
     * 邀请码
     */
    invitationCode?: string
    /**
     * 是否已删除
     */
    isDeleted?: number
    /**
     * 等级模式ID
     */
    levelId?: number
    /**
     * 代理商等级模式 (single,multiple)
     */
    levelMode?: LevelMode
    /**
     * 等级名称
     */
    levelName?: string
    /**
     * 钱包余额
     */
    money?: number
    /**
     * 密码
     */
    password?: string
    /**
     * 手机
     */
    phone?: string
    /**
     * 手机号码区域代码
     */
    phoneAreaCode?: string
    /**
     * 备注
     */
    remark?: string
    /**
     * 姓名
     */
    userName?: string
    /**
     * 用户类型(1普通用户，2代理商)
     */
    userType?: UserType
    /**
     * 账号
     */
    userUid?: string

    levelIndex?: number
    [property: string]: any
  }

  type SubUserListParams = {
    /**
     * 结束时间
     */
    endTime?: string
    /**
     * 开始时间
     */
    startTime?: string
    /**
     * 用户ID
     */
    userId: number
    [property: string]: any
  }

  type UserPageListParams = {
    /**
     * 所属代理商ID
     */
    agentId?: number
    /**
     * 创建时间
     */
    createTime?: string
    /**
     * 当前页
     */
    current?: number
    /**
     * 邮箱
     */
    email?: string
    /**
     * 结束时间
     */
    endTime?: string
    /**
     * 主键
     */
    id?: number
    /**
     * 邀请码
     */
    invitationCode?: string
    /**
     * 是否已删除
     */
    isDeleted?: number
    /**
     * 等级模式ID
     */
    levelId?: number
    /**
     * 代理商等级模式 (single,multiple)
     */
    levelMode?: LevelMode
    /**
     * 等级名称
     */
    levelName?: string
    /**
     * 钱包余额
     */
    money?: number
    /**
     * 密码
     */
    password?: string
    /**
     * 手机
     */
    phone?: string
    /**
     * 手机号码区域代码
     */
    phoneAreaCode?: string
    /**
     * 备注
     */
    remark?: string
    /**
     * 每页的数量
     */
    size?: number
    /**
     * 开始时间
     */
    startTime?: string
    /**
     * 姓名
     */
    userName?: string
    /**
     * 用户类型(1普通用户，2代理商)
     */
    userType?: UserType
    /**
     * 账号
     */
    userUid?: string
    [property: string]: any
  }

  /**
   * AgentMultiLevelVO
   */
  type AgentMultiLevelVO = {
    /**
     * 净入金
     */
    netDeposit?: number
    /**
     * 已邀请客户数
     */
    numberOfInvitedClients?: number
    /**
     * 累计产生佣金
     */
    totalAccumulatedCommission?: number
    /**
     * 总入金
     */
    totalDeposit?: number
    /**
     * 名下总客户数
     */
    totalNumberOfClients?: number
    /**
     * 总出金
     */
    totalWithdrawal?: number
    /**
     * 交易量
     */
    tradingVolume?: number
    [property: string]: any
  }

  /**
   * CommissionDataVO
   */
  type CommissionDataVO = {
    /**
     * 佣金
     */
    amount?: number
    /**
     * 时间
     */
    date?: string
    [property: string]: any
  }

  /**
   * InvitationCountVO
   */
  type InvitationCountVO = {
    /**
     * 今日新增佣金
     */
    todayNewCommission?: number
    /**
     * 今日邀请成功人数
     */
    todaySuccessfulInvitations?: number
    /**
     * 总获得佣金
     */
    totalEarnedCommission?: number
    /**
     * 总邀请成功人数
     */
    totalSuccessfulInvitations?: number
    [property: string]: any
  }

  /**
   * InvitesVO
   */
  type InvitesVO = {
    /**
     * 时间
     */
    date?: string
    /**
     * 人数
     */
    number?: number
    [property: string]: any
  }

  /**
   * LevelConfigCountVO
   */
  type LevelConfigCountVO = {
    /**
     * 已实现总数
     */
    achievedAchievements?: number
    /**
     * 已实现净入金
     */
    achievedNetDeposit?: number
    /**
     * 已实现净值
     */
    achievedNetValue?: number
    /**
     * 已实现交易手数
     */
    achievedTradeVolume?: number
    /**
     * 已实现交易人数
     */
    achievedUserCount?: number
    /**
     * 等级名称
     */
    levelName?: string
    /**
     * 净入金
     */
    netDeposit?: number
    /**
     * 净值
     */
    netValue?: number
    /**
     * 统计周期剩余天数
     */
    remainingDays?: number
    /**
     * 总数
     */
    totalAchievements?: number
    /**
     * 交易手数
     */
    tradeVolume?: number
    /**
     * 交易人数
     */
    userCount?: number
    [property: string]: any
  }

  /******************** mock ********************/

  // 账号交易品种及配置-集合-参数
  type RebatePageListParams = {
    uId?: string | number
  }
  // 账号交易品种及配置-集合-列表
  type RebatePageListItem = {
    [property: string]: any
  }

  type CustomerPageListParams = {
    [property: string]: any
  }

  //////////////////

  type UserStatisticsVO = {
    agentLevelConfigVO?: LevelConfigInfo1
    agentMultiLevelVO?: AgentMultiLevelVO
    /**
     * 佣金折线列表
     */
    commissionDataVOList?: CommissionDataVO[]
    invitationCountVO?: InvitationCountVO
    /**
     * 邀请成功人数折线列表
     */
    invitesVOList?: InvitesVO[]
    levelConfigCountVO?: LevelConfigCountVO
    /**
     * 钱包余额
     */
    walletBalance?: number
    [property: string]: any
  }

  /**
   * LevelConfig对象_3，代理商等级配置表
   */
  type LevelConfigInfo1 = {
    /**
     * 等级评估周期（MONTHLY-每月；SEMIANNUALLY-每半年；QUARTERLY-每季度；CUMULATIVE-累计）
     */
    evaluationPeriod?: EvaluationPeriod
    /**
     * 主键
     */
    id?: number
    /**
     * 等级列表
     */
    levelConfigVOList?: LevelConfigInfo2[]
    /**
     * 序号
     */
    levelIndex?: number
    /**
     * 等级名称
     */
    levelName?: string
    /**
     * 多层级模式返佣配置列表
     */
    multiLevelConfigVOList?: MultiLevelConfigInfo[]
    /**
     * 净入金值
     */
    netDeposit?: number
    /**
     * 净值
     */
    netValue?: number
    /**
     * 等级模式返佣配置列表
     */
    rebateConfigVOList?: RebateConfigInfo[]
    /**
     * 交易手数值
     */
    tradeVolume?: number
    /**
     * 交易人数
     */
    userCount?: number
    [property: string]: any
  }

  /**
   * 等级评估周期（MONTHLY-每月；SEMIANNUALLY-每半年；QUARTERLY-每季度；CUMULATIVE-累计）
   */
  type EvaluationPeriod = 'MONTHLY' | 'SEMIANNUALLY' | 'QUARTERLY' | 'CUMULATIVE'

  /**
   * LevelConfig对象_2，代理商等级配置表
   */
  type LevelConfigInfo2 = {
    /**
     * 已实现净入金
     */
    achievedNetDeposit?: number
    /**
     * 已实现净值
     */
    achievedNetValue?: number
    /**
     * 已实现交易手数
     */
    achievedTradeVolume?: number
    /**
     * 已实现交易人数
     */
    achievedUserCount?: number
    /**
     * 等级评估周期（MONTHLY-每月；SEMIANNUALLY-每半年；QUARTERLY-每季度；CUMULATIVE-累计）
     */
    evaluationPeriod?: EvaluationPeriod
    /**
     * 主键
     */
    id?: number
    /**
     * 序号
     */
    levelIndex?: number
    /**
     * 等级名称
     */
    levelName?: string
    /**
     * 多层级模式列表
     */
    multiLevelConfigVOList?: MultiLevelConfigInfo[]
    /**
     * 净入金值
     */
    netDeposit?: number
    /**
     * 净值
     */
    netValue?: number
    /**
     * 等级模式返佣配置列表
     */
    rebateConfigVOList?: RebateConfigInfo[]
    /**
     * 交易手数值
     */
    tradeVolume?: number
    /**
     * 交易人数
     */
    userCount?: number
    /**
     * 用户类型(USER普通用户,AGENT代理商)
     */
    userType?: UserType
    [property: string]: any
  }

  /**
   * MultiLevelConfig对象_1，代理商多层级配置表
   */
  type MultiLevelConfigInfo = {
    /**
     * 账户组ID
     */
    accountGroupId?: number
    /**
     * 账户组名称
     */
    accountGroupName?: string
    /**
     * 代理商ID
     */
    agentId?: number
    /**
     * 创建时间
     */
    createTime?: string
    /**
     * 主键
     */
    id?: number
    /**
     * 是否已删除
     */
    isDeleted?: number
    /**
     *
     * 类型（FIXED_AMOUNT-固定金额；NET_DEPOSIT_PERCENTAGE-净入金百分比；FEE_PERCENTAGE-手续费百分比；PROFIT_LOSS_PERCENTAGE-盈亏百分比）
     */
    rebateType?: RebateType
    /**
     * 值
     */
    rebateValue?: number
    /**
     * 备注
     */
    remark?: string
    /**
     * 排序索引
     */
    sortIndex?: number
    /**
     * 统计周期（DAY-天；WEEK-周；MONTH-月；QUARTER-季度）
     */
    statisticPeriod?: StatisticPeriod
    /**
     * 交易品种
     */
    symbol?: string
    /**
     * 更新时间
     */
    updateTime?: string
    [property: string]: any
  }

  /**
   * RebateConfig对象_1，代理商返佣配置表
   */
  type RebateConfigInfo = {
    /**
     * 账户组ID
     */
    accountGroupId?: number
    /**
     * 账户组名称
     */
    accountGroupName?: string
    /**
     * 创建时间
     */
    createTime?: string
    /**
     * 主键
     */
    id?: number
    /**
     * 是否已删除
     */
    isDeleted?: number
    /**
     * 关联等级ID
     */
    levelId?: number
    /**
     *
     * 类型（FIXED_AMOUNT-固定金额；NET_DEPOSIT_PERCENTAGE-净入金百分比；FEE_PERCENTAGE-手续费百分比；PROFIT_LOSS_PERCENTAGE-盈亏百分比）
     */
    rebateType?: RebateType
    /**
     * 值
     */
    rebateValue?: number
    /**
     * 备注
     */
    remark?: string
    /**
     * 序号
     */
    sortIndex?: number
    /**
     * 统计周期（DAY-天；WEEK-周；MONTH-月；QUARTER-季度）
     */
    statisticPeriod?: StatisticPeriod
    /**
     * 交易品种
     */
    symbol?: string
    /**
     * 更新时间
     */
    updateTime?: string
    [property: string]: any
  }

  /**
   * AgentMultiLevelVO
   */
  type AgentMultiLevelVO = {
    /**
     * 净入金
     */
    netDeposit?: number
    /**
     * 已邀请客户数
     */
    numberOfInvitedClients?: number
    /**
     * 累计产生佣金
     */
    totalAccumulatedCommission?: number
    /**
     * 总入金
     */
    totalDeposit?: number
    /**
     * 名下总客户数
     */
    totalNumberOfClients?: number
    /**
     * 总出金
     */
    totalWithdrawal?: number
    /**
     * 交易量
     */
    tradingVolume?: number
    [property: string]: any
  }

  /**
   * CommissionDataVO
   */
  type CommissionDataVO = {
    /**
     * 佣金
     */
    amount?: number
    /**
     * 时间
     */
    date?: string
    [property: string]: any
  }

  /**
   * InvitationCountVO
   */
  type InvitationCountVO = {
    /**
     * 今日新增佣金
     */
    todayNewCommission?: number
    /**
     * 今日邀请成功人数
     */
    todaySuccessfulInvitations?: number
    /**
     * 总获得佣金
     */
    totalEarnedCommission?: number
    /**
     * 总邀请成功人数
     */
    totalSuccessfulInvitations?: number
    [property: string]: any
  }

  /**
   * InvitesVO
   */
  type InvitesVO = {
    /**
     * 时间
     */
    date?: string
    /**
     * 人数
     */
    number?: number
    [property: string]: any
  }

  /**
   * LevelConfigCountVO
   */
  type LevelConfigCountVO = {
    /**
     * 已实现总数
     */
    achievedAchievements?: number
    /**
     * 已实现净入金
     */
    achievedNetDeposit?: number
    /**
     * 已实现净值
     */
    achievedNetValue?: number
    /**
     * 已实现交易手数
     */
    achievedTradeVolume?: number
    /**
     * 已实现交易人数
     */
    achievedUserCount?: number
    /**
     * 等级名称
     */
    levelName?: string
    /**
     * 净入金
     */
    netDeposit?: number
    /**
     * 净值
     */
    netValue?: number
    /**
     * 统计周期剩余天数
     */
    remainingDays?: number
    /**
     * 总数
     */
    totalAchievements?: number
    /**
     * 交易手数
     */
    tradeVolume?: number
    /**
     * 交易人数
     */
    userCount?: number
    [property: string]: any
  }

  type RebateStandardsQueryParams = {
    /**
     * 结束时间
     */
    endTime?: string
    /**
     * 开始时间
     */
    startTime?: string
    /**
     * 用户ID
     */
    userId: string
    [property: string]: any
  }
  /**
   * 代理账户类型
   */
  type AccountType = 'AGENT_ACCOUNT'

  /**
   * 帐户货币
   */
  type Currency = 'USD'
  type AgentRegParams = {
    /**
     * 代理账户类型
     */
    accountType?: AccountType
    /**
     * 验证码
     */
    checkCode?: string
    /**
     * 确认密码
     */
    confirmPassword?: string
    /**
     * 国家
     */
    country?: string
    /**
     * 帐户货币
     */
    currency?: Currency
    /**
     * 邮箱
     */
    email?: string
    /**
     * 邀请码,需要解密获得
     */
    invitationCode?: string
    /**
     * 密码
     */
    password?: string
    /**
     * 手机号
     */
    phone?: string
    /**
     * 手机号码区域代码
     */
    phoneAreaCode?: string
    [property: string]: any
  }

  type SendCheckCodeParams = {
    /**
     * 手机号
     */
    phone?: string
  }

  /**
   * 交易平台
   */
  type PlatformEnumType = 'STELLUX'

  type UserRegParams = {
    // accountGroupId: number
    /**
     * 验证码
     */
    checkCode?: string
    /**
     * 确认密码
     */
    confirmPassword?: string
    /**
     * 国家
     */
    country?: string
    /**
     * 帐户货币
     */
    currency?: Currency
    /**
     * 邮箱
     */
    email?: string
    /**
     * 邀请码,需要解密获得
     */
    invitationCode?: string
    /**
     * 密码
     */
    password?: string
    /**
     * 手机号
     */
    phone?: string
    /**
     * 手机号码区域代码
     */
    phoneAreaCode?: string
    /**
     * 交易平台
     */
    platformEnumType?: PlatformEnumType
    [property: string]: any
  }

  /**
   * invitation对象，代理商邀请
   */
  type InvitationInfo = {
    /**
     * 账户组ID
     */
    accountGroupId?: number
    /**
     * 账户组
     */
    accountGroupName?: string
    /**
     * 代理商ID
     */
    agentId?: number
    /**
     * 创建时间
     */
    createTime?: string
    /**
     * 主键
     */
    id?: number
    /**
     * 邀请码
     */
    invitationCode?: string
    /**
     * 邀请链接参数名+参数
     */
    invitationLink?: string
    /**
     * 是否删除
     */
    isDeleted?: number
    /**
     * 备注
     */
    remark?: string
    /**
     * 更新时间
     */
    updateTime?: string
    /**
     * 邀请用户类型
     */
    userType?: UserType
    [property: string]: any
  }

  type CountParams = {
    /**
     * 时间类型
     */
    countTimeType?: CountTimeType
    [property: string]: any
  }

  /**
   * 时间类型
   */
  type CountTimeType = 'WEEK' | 'MONTH' | 'HALFMONTH' | 'TODAY'

  /**
   * CommissionDataVO
   */
  type CommissionCount = {
    /**
     * 佣金
     */
    amount?: number
    /**
     * 时间
     */
    date?: string
    [property: string]: any
  }

  /**
   * InvitesVO
   */
  type InvitesCount = {
    /**
     * 时间
     */
    date?: string
    /**
     * 人数
     */
    number?: number
    [property: string]: any
  }

  type SettingsInfo = {
    /**
     * 多层级模式列表
     */
    commonMultiLevelConfigVOList?: CommonMultiLevelConfigInfo[]
    /**
     * 主键
     */
    id?: number
    /**
     * 代理商等级模式列表
     */
    levelConfigVoList?: LevelConfigInfo[]
    /**
     * 代理商等级模式
     */
    levelMode?: LevelMode
    /**
     * 自动审核最大金额
     */
    maxAutoAuditAmount?: number
    /**
     * 最低提现金额
     */
    minWithdrawAmount?: number
    /**
     * 结算到账账户 (MT: MT账户, PLATFORM: 平台钱包)
     */
    settlementAccount?: SettlementAccount
    /**
     * 提现审核模式 (AUTOAUDIT: 自动审核, MANUALAUDIT: 手动审核)
     */
    withdrawAuditMode?: WithdrawAuditMode
    /**
     * 提现频率 (DAYONE: 一天一次, WEEKONE一周一次, MONTHONE 每月一次)
     */
    withdrawFrequency?: WithdrawFrequency
    [property: string]: any
  }

  /**
   * CommonMultiLevelConfig对象，代理商公共多层级配置表
   */
  export type CommonMultiLevelConfigInfo = {
    /**
     * 账户组Id
     */
    accountGroupId?: number
    /**
     * 账户组名称
     */
    accountGroupName?: string
    /**
     * 主键
     */
    id?: number
    /**
     *
     * 类型（FIXED_AMOUNT-固定金额；NET_DEPOSIT_PERCENTAGE-净入金百分比；FEE_PERCENTAGE-手续费百分比；PROFIT_LOSS_PERCENTAGE-盈亏百分比）
     */
    rebateType?: RebateType
    /**
     * 值
     */
    rebateValue?: number
    /**
     * 备注
     */
    remark?: string
    /**
     * 排序索引
     */
    sortIndex?: number
    /**
     * 统计周期（DAY-天；WEEK-周；MONTH-月；QUARTER-季度）
     */
    statisticPeriod?: StatisticPeriod
    /**
     * 交易品种
     */
    symbol?: string
    [property: string]: any
  }

  /**
   * LevelConfig对象_1，代理商等级配置表
   */
  export type LevelConfig对象_1 = {
    /**
     * 等级评估周期（MONTHLY-每月；SEMIANNUALLY-每半年；QUARTERLY-每季度；CUMULATIVE-累计）
     */
    evaluationPeriod?: EvaluationPeriod
    /**
     * 主键
     */
    id?: number
    /**
     * 序号
     */
    levelIndex?: number
    /**
     * 等级名称
     */
    levelName?: string
    /**
     * 净入金值
     */
    netDeposit?: number
    /**
     * 净值
     */
    netValue?: number
    /**
     * 等级模式返佣配置列表
     */
    rebateConfigVOList?: RebateConfig对象[]
    /**
     * 交易手数值
     */
    tradeVolume?: number
    /**
     * 交易人数
     */
    userCount?: number
    /**
     * 用户类型(1普通用户,2代理商)
     */
    userType?: UserType
    [property: string]: any
  }

  /**
   * 等级评估周期（MONTHLY-每月；SEMIANNUALLY-每半年；QUARTERLY-每季度；CUMULATIVE-累计）
   */
  export type EvaluationPeriod = 'MONTHLY' | 'SEMIANNUALLY' | 'QUARTERLY' | 'CUMULATIVE'

  /**
   * RebateConfig对象，代理商返佣配置表
   */
  export type RebateConfig对象 = {
    /**
     * 账户组ID
     */
    accountGroupId?: number
    /**
     * 账户组名称
     */
    accountGroupName?: string
    /**
     * 创建时间
     */
    createTime?: string
    /**
     * 主键
     */
    id?: number
    /**
     * 是否已删除
     */
    isDeleted?: number
    /**
     * 关联等级ID
     */
    levelId?: number
    /**
     *
     * 类型（FIXED_AMOUNT-固定金额；NET_DEPOSIT_PERCENTAGE-净入金百分比；FEE_PERCENTAGE-手续费百分比；PROFIT_LOSS_PERCENTAGE-盈亏百分比）
     */
    rebateType?: RebateType
    /**
     * 值
     */
    rebateValue?: number
    /**
     * 备注
     */
    remark?: string
    /**
     * 序号
     */
    sortIndex?: number
    /**
     * 统计周期（DAY-天；WEEK-周；MONTH-月；QUARTER-季度）
     */
    statisticPeriod?: StatisticPeriod
    /**
     * 交易品种
     */
    symbol?: string
    /**
     * 更新时间
     */
    updateTime?: string
    [property: string]: any
  }

  /**
   * 结算到账账户 (MT: MT账户, PLATFORM: 平台钱包)
   */
  export type SettlementAccount = 'MT' | 'PLATFORM'

  /**
   * 提现审核模式 (AUTOAUDIT: 自动审核, MANUALAUDIT: 手动审核)
   */
  export type WithdrawAuditMode = 'AUTOAUDIT' | 'MANUALAUDIT'

  /**
   * 提现频率 (DAYONE: 一天一次, WEEKONE一周一次, MONTHONE 每月一次)
   */
  export type WithdrawFrequency = 'DAYONE' | 'MONTHONE' | 'WEEKONE'

  type ModifyPwdParams = {
    /**
     * 验证码
     */
    checkCode?: string
    /**
     * 确认密码
     */
    confirmPassword?: string
    /**
     * 密码
     */
    password?: string
    /**
     * 手机号
     */
    phone?: string
    [property: string]: any
  }
}
