import { FormattedMessage } from '@umijs/max'
import { ConfigProvider, Dropdown } from 'antd'
import { observer } from 'mobx-react'

import Iconfont from '@/components/Base/Iconfont'
import { hiddenCenterPartStr } from '@/utils'
import { onLogout } from '@/utils/navigator'

import { stores } from '@/context/mobxProvider'
import { HeaderTheme } from '../Header/types'

type IProps = {
  /**主题 */
  theme: HeaderTheme
}

// 账户信息下拉框
function AccountDropdown({ theme }: IProps) {
  const { agent } = stores

  return (
    <ConfigProvider
      theme={{
        token: {
          boxShadowSecondary: 'none'
        }
      }}
    >
      <Dropdown
        placement="topRight"
        dropdownRender={(origin) => {
          return (
            <div className="flex flex-col bg-white dark:bg-[var(--dropdown-bg)] w-[290px] z-[800] rounded-xl shadow-dropdown dark:shadow-none dark:border-[--dropdown-border-color] dark:border">
              <div className="flex items-center justify-center w-full  pt-9">
                <div className="flex items-center w-full flex-col">
                  {/* <img src="/img/user-icon.png" width={60} height={60} /> */}
                  <div className="bg-gray-bg2 rounded-full w-[60px] h-[60px] flex items-center justify-center">
                    <Iconfont name="gerentouxiang" width={36} height={36} color={theme} />
                  </div>
                  <span className="text-sm font-medium mt-4">{agent?.info?.userName}</span>
                  <span className="text-weak text-xs mt-1">UID:&nbsp;{hiddenCenterPartStr(agent?.info?.userUid, 6)}</span>

                  <div className="flex flex-row items-center justify-center gap-1 mt-3">
                    {/* <Iconfont name="kefu" width={26} height={26} color={'var(--color-text-primary)'} /> */}

                    <img src={`/img/agent/i${agent?.info?.levelIndex ?? 1}.png`} width={26} height={26} />
                    <span className=" text-sm font-medium">{agent?.info?.levelName}</span>
                  </div>

                  <div className=" border-t border-[#f3f3f3] w-full mt-9">{origin}</div>
                </div>
              </div>
            </div>
          )
        }}
        menu={{
          onClick: (e) => {
            onLogout()
            // const { key } = e
            // push(`/${key}`)
          },
          items: [
            {
              label: (
                <div className="flex flex-row items-center justify-center w-full ">
                  <img width={24} height={24} src="/img/logout-icon.png" />
                  <span>
                    {' '}
                    <FormattedMessage id="common.operate.Logout" />
                  </span>
                </div>
              ),
              // icon: <Iconfont name="" width={24} height={24} color={'var(--color-text-primary)'}
              // icon: ,
              key: 'account'
            }
          ]
        }}
      >
        <div className=" cursor-pointer md:bg-gray-bg2 md:h-[52px] md:w-[52px] flex items-center justify-center rounded-full hover:bg-white">
          <Iconfont
            name="gerentouxiang"
            width={36}
            height={36}
            color={theme}
            className=" cursor-pointer rounded-lg"
            hoverStyle={{
              background: theme === 'black' ? '#fbfbfb' : '#222222'
            }}
          />
        </div>
      </Dropdown>
    </ConfigProvider>
  )
}

export default observer(AccountDropdown)
