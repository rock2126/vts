/* eslint-disable simple-import-sort/imports */
import { QuestionCircleOutlined } from '@ant-design/icons'
import { FormattedMessage, SelectLang as UmiSelectLang, useIntl, useLocation, useModel } from '@umijs/max'
import { Tooltip } from 'antd'
import { observer } from 'mobx-react'
import { useState } from 'react'

import Iconfont from '@/components/Base/Iconfont'
import SwitchLanguage from '@/components/SwitchLanguage'
import SwitchTheme from '@/components/SwitchTheme'
import { useEnv } from '@/context/envProvider'
import { goKefu, push } from '@/utils/navigator'

import { getEnv } from '@/env'
import { HeaderTheme } from '../Header/types'
import AccountDropdown from './AccountDropdown'
import InsightsDropdown from './InsightsDropdown'
import Message from './Message'
import MenuIcon from '../MenuIcon'
import TradeAccountDropdown from './TradeAccountDropdown'
import UserCenterAccountDropdown from './UserCenterAccountDropdown'

export type SiderTheme = 'light' | 'dark'

export const SelectLang = () => {
  return (
    <UmiSelectLang
      style={{
        padding: 4
      }}
      reload={false}
    />
  )
}

export const Question = () => {
  return (
    <div
      style={{
        display: 'flex',
        height: 26
      }}
      onClick={() => {
        window.open('https://pro.ant.design/docs/getting-started')
      }}
    >
      <QuestionCircleOutlined />
    </div>
  )
}

export const Concat = () => {
  const { isMobileOrIpad } = useEnv()
  const concatDom = (
    <div
      style={{
        display: 'flex',
        border: isMobileOrIpad ? 'none' : '1px solid #eee',
        marginLeft: isMobileOrIpad ? 20 : 10
      }}
      onClick={() => {
        goKefu()
      }}
    >
      <img src="/img/icons/message2.png" className="w-[20px] h-[20px]" />
    </div>
  )
  if (isMobileOrIpad) {
    return concatDom
  }
  return (
    <Tooltip placement="bottomRight" title={<FormattedMessage id="common.kefu" />}>
      {concatDom}
    </Tooltip>
  )
}

type IHeaderRightProps = {
  /**管理端 */
  isAdmin?: boolean
  /**是否是交易页面 */
  isTrade?: boolean
  /**主题 */
  theme?: HeaderTheme
}
export const HeaderRightContent = observer(({ isAdmin, isTrade, theme = 'black' }: IHeaderRightProps) => {
  const [accountTabActiveKey, setAccountTabActiveKey] = useState<'REAL' | 'DEMO'>('REAL') //  真实账户、模拟账户
  const intl = useIntl()
  const { initialState } = useModel('@@initialState')
  const currentUser = initialState?.currentUser
  const accountList = currentUser?.accountList || []
  const { pathname } = useLocation()
  const isTradePage = pathname.indexOf('/trade') !== -1
  const env = getEnv()

  const realAccountList = accountList.filter((item) => !item.isSimulate)

  return (
    <div className="vts-topbar-actions flex items-center leading-normal">
      <div className="flex items-center md:gap-x-[26px] sm:gap-x-3 gap-x-2">
        {/* 添加资金快捷按钮 */}
        <button
          type="button"
          className="h-9 px-3.5 rounded-lg border-0 bg-gradient-to-br from-[#222836] via-[#13161E] to-[#090B10] hover:brightness-125 text-white text-[13.5px] font-semibold inline-flex items-center justify-center gap-1.5 cursor-pointer transition-all whitespace-nowrap shrink-0"
          onClick={() => push('/deposit')}
        >
          <svg
            width="14"
            height="14"
            viewBox="0 0 24 24"
            fill="none"
            stroke="currentColor"
            strokeWidth="2.5"
            strokeLinecap="round"
            strokeLinejoin="round"
          >
            <path d="M12 5v14M5 12h14" />
          </svg>
          <span>
            <FormattedMessage id="header.addFunds" />
          </span>
        </button>
        {/* 交易页面账户信息下拉dropdown */}
        {isTradePage && <TradeAccountDropdown theme={theme} />}
        {/* 个人中心账户信息下拉dropdown */}
        {!isTradePage && realAccountList.length > 0 && <UserCenterAccountDropdown theme={theme} />}
        {/* 主题切换 */}
        <SwitchTheme isTrade={isTrade} />
        {/* 语言切换 */}
        {!env.HIDE_SWITCH_LANGUAGE && <SwitchLanguage isAdmin={isAdmin} theme={theme} isTrade={isTrade} />}
        {/* 顶部交易入口图标 */}
        <button
          type="button"
          aria-label={intl.formatMessage({ id: 'menu.trade' })}
          className="w-9 h-9 rounded-lg border-0 bg-transparent flex items-center justify-center cursor-pointer transition-colors hover:bg-[#fbfbfb] dark:hover:bg-[#222222]"
          style={{ color: theme === 'white' ? '#ffffff' : '#000000' }}
          onClick={() => push('/trade')}
        >
          <MenuIcon name="trade" size={22} />
        </button>
        {/* 顶部跟单入口图标 */}
        <button
          type="button"
          aria-label={intl.formatMessage({ id: 'menu.copyTrading' })}
          className="w-9 h-9 rounded-lg border-0 bg-transparent flex items-center justify-center cursor-pointer transition-colors hover:bg-[#fbfbfb] dark:hover:bg-[#222222]"
          style={{ color: theme === 'white' ? '#ffffff' : '#000000' }}
          onClick={() => push('/copy-trading')}
        >
          <MenuIcon name="copyTrading" size={22} />
        </button>
        {/* 顶部洞见图标菜单（交易信号 / 新闻 / 经济日历） */}
        <InsightsDropdown theme={theme} />
        {/* 消息管理 */}
        <Message theme={theme} />
        <Tooltip title={<FormattedMessage id="mt.zaixiankefu" />} placement="bottom">
          <Iconfont
            name="kefu"
            width={36}
            height={36}
            color={theme}
            className=" cursor-pointer rounded-lg"
            hoverStyle={{
              background: theme === 'black' ? '#fbfbfb' : '#222222'
            }}
            onClick={goKefu}
          />
        </Tooltip>
        {/* 账户信息下拉 */}
        <AccountDropdown theme={theme} />
      </div>
    </div>
  )
})
