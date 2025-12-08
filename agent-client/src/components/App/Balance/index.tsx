import Button from '@/components/Base/Button'
import Dropdown from '@/components/Base/Dropdown'
import Iconfont from '@/components/Base/Iconfont'
import { DEFAULT_CURRENCY_DECIMAL, SOURCE_CURRENCY } from '@/constants'
import { useEnv } from '@/context/envProvider'
import { stores } from '@/context/mobxProvider'
import { useI18n } from '@/pages/webapp/hooks/useI18n'
import { submitWithdrawal } from '@/services/api/agent'
import { formatNum } from '@/utils'
import { message } from '@/utils/message'
import { FormattedMessage } from '@umijs/max'
import { observer } from 'mobx-react'
import { Key, useEffect, useLayoutEffect, useRef } from 'react'
import PopupSelect from './PopupSelect'

function Balance({ style }: { style?: React.CSSProperties }) {
  const i18n = useI18n()
  const { agent } = stores
  const accountList = agent.accountList

  const settingsInfo = agent.settingsInfo

  useEffect(() => {
    stores.agent.fetchSettingsInfo()
  }, [])

  useLayoutEffect(() => {
    stores.agent.fetchUserInfo()
  }, [])

  const { isMobileOrIpad } = useEnv()

  const onWithdraw = () => {
    if (!agent.currentAccountInfo) {
      message.info(i18n.t('a.qingxuanzetixianzhanghu'))
      return
    }

    if (Number(agent?.info?.money) <= 0) {
      message.info(i18n.t('a.zanwuyue'))
      return
    }

    if (settingsInfo?.minWithdrawAmount && Number(agent?.info?.money) < settingsInfo.minWithdrawAmount) {
      message.info(
        i18n.t('a.diyuzuiditixianjine', { value: formatNum(settingsInfo.minWithdrawAmount, { precision: DEFAULT_CURRENCY_DECIMAL }) })
      )
      return
    }

    submitWithdrawal({
      tradeAccountId: agent.currentAccountInfo.tradeAccountId
    }).then((res) => {
      if (res.success) {
        message.info(i18n.t('mt.caozuochenggong'))
        stores.agent.fetchUserInfo()
      }
    })
  }

  const popupSelectRef = useRef<any>(null)
  return (
    <div
      className="md:rounded-[28px] rounded-[16px]"
      style={{
        height: '100%',
        background: 'url(/img/agent/01.png) no-repeat center center',
        backgroundSize: 'cover',
        position: 'relative',
        aspectRatio: 450 / 258,
        padding: 20,
        display: 'flex',
        flexDirection: 'column-reverse',
        ...style
      }}
    >
      {/*  */}
      <span className="absolute top-[56px] left-8 text-white text-xs">
        <FormattedMessage id="a.qianbaoyue" />({SOURCE_CURRENCY})
      </span>
      <span className="absolute top-[82px] left-8 text-white font-pf-bold text-5xl">{formatNum(agent?.info?.money)}</span>
      <span className="absolute top-[152px] left-8 text-gray-500 text-sm flex flex-row items-center gap-1">
        <span>
          <FormattedMessage id="a.tixianjiaoyizhanghu" />
        </span>
        {/* {isMobileOrIpad ? (
          <div className="flex flex-row" onClick={() => popupSelectRef.current?.show()}>
            <span className=" text-white">
              {agent.currentAccountInfo?.name}#{agent.currentAccountInfo?.tradeAccountId}
            </span>
            <Iconfont name="xiala1" width={18} height={18} color="white" />
          </div>
        ) : ( */}
        <Dropdown
          menu={{
            onClick: ({ key }: any) => {
              agent.setCurrentAccountInfo(accountList.find((v) => v.tradeAccountId === key) as Agent.TradeAccountList)
            },
            items: accountList.map((v) => ({
              type: 'item',
              label: `${v.name}#${v.tradeAccountId}`,
              key: v.tradeAccountId as Key
            }))
          }}
        >
          <div className="flex flex-row">
            <span className=" text-white">
              {agent.currentAccountInfo?.name}#{agent.currentAccountInfo?.tradeAccountId}
            </span>
            <Iconfont name="xiala1" width={18} height={18} color="white" />
          </div>
        </Dropdown>
        {/* )} */}
      </span>
      <PopupSelect ref={popupSelectRef} items={accountList} />
      <Button
        className="text-white w-full "
        height={isMobileOrIpad ? 42 : 46}
        size={isMobileOrIpad ? 'large' : 'middle'}
        disabled={Number(agent?.info?.money) <= 0}
        style={{
          borderRadius: isMobileOrIpad ? 14 : 4
        }}
        onClick={onWithdraw}
      >
        <span className=" text-base font-medium ">
          <FormattedMessage id="a.quanutiquan" />
        </span>
      </Button>
    </div>
  )
}

export default observer(Balance)
