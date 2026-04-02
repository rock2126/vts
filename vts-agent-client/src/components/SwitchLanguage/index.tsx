import { getAllLocales } from '@umijs/max'
import { Dropdown } from 'antd'

import { LanguageMap } from '@/constants/enum'
import { useLang } from '@/context/languageProvider'

import { useEnv } from '@/context/envProvider'
import { useRef } from 'react'
import { HeaderTheme } from '../Admin/Header/types'
import Iconfont from '../Base/Iconfont'
import PopupSelect from './PopupSelect'

const inlineStyle = {
  cursor: 'pointer',
  display: 'inline-flex',
  alignItems: 'center',
  justifyContent: 'center',
  fontSize: 14,
  verticalAlign: 'middle'
}

type IProps = {
  /**管理端 */
  isAdmin?: boolean
  /**交易页面 */
  isTrade?: boolean
  /**主题 */
  theme?: HeaderTheme
}

export default function SwitchLanguage({ isAdmin = true, isTrade = false, theme = 'black' }: IProps) {
  const { lng, setLng } = useLang()
  const { isMobileOrIpad } = useEnv()
  const languages = getAllLocales()
  const pickerOptions = languages.map((v: any) => ({ value: v, label: LanguageMap[v]?.label || 'English' }))

  const langMenu = {
    selectedKeys: [lng],
    onClick: async ({ key }: any) => {
      // 调用接口设置语言保存到后台同步到不同终端
      // await setUserLanguage({ language: key })
      setLng(key)
    },
    items: languages.map((key: any) => {
      const localeObj = LanguageMap[key]
      return {
        key,
        style: { minWidth: '134px', color: 'var(--color-text-primary)' },
        label: (
          <div className="flex flex-row items-center justify-center text-center">
            <span role="img" style={{ marginRight: '8px' }}>
              {localeObj?.icon || '🌐'}
            </span>
            <span>{localeObj?.label || 'en-US'}</span>
          </div>
        )
      }
    })
  }
  const popupSelectRef = useRef<any>(null)

  return (
    <>
      <div className=" md:h-[52px] md:w-[52px] flex items-center justify-center rounded-full md:bg-gray-bg2 hover:bg-white">
        {isMobileOrIpad ? (
          <Iconfont
            name="yuyan"
            width={32}
            height={32}
            color={theme}
            className="cursor-pointer rounded-lg"
            onClick={() => {
              popupSelectRef.current?.show()
            }}
          />
        ) : (
          <Dropdown menu={langMenu} placement="bottomRight">
            <Iconfont name="yuyan" width={32} height={32} color={theme} className="cursor-pointer rounded-lg" />
          </Dropdown>
        )}
        <PopupSelect ref={popupSelectRef} />
      </div>
    </>
  )
}
