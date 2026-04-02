import { useEnv } from '@/context/envProvider'
import { useTheme } from '@/context/themeProvider'
import { ProCard } from '@ant-design/pro-components'
import { FormattedMessage, history } from '@umijs/max'

export default function DepositBtns() {
  const { isMobileOrIpad } = useEnv()
  const { theme } = useTheme()
  const height = isMobileOrIpad ? 42 : 60
  return (
    <ProCard ghost gutter={12} style={isMobileOrIpad ? { marginTop: 12 } : {}}>
      <ProCard style={{ height, marginLeft: -5 }} layout="center" bordered hoverable>
        <div
          className="flex items-center justify-center"
          onClick={() => {
            history.push('/fund/withdrawal')
          }}
        >
          <img src="/img/icons/qukuan@2x.png" className="w-[30px] h-[30px]" />
          <span className="text-main font-bold text-base whitespace-nowrap">
            <FormattedMessage id="admin.home.qukuan" />
          </span>
        </div>
      </ProCard>
      <ProCard style={{ background: theme.colors.backgroundColor.primary, height }} layout="center" bordered hoverable>
        <div
          className="flex items-center justify-center"
          onClick={() => {
            history.push('/fund/deposit')
          }}
        >
          <img src="/img/icons/cunkuan.png" className="w-[30px] h-[30px]" />
          <span className="text-white font-bold text-base whitespace-nowrap">
            <FormattedMessage id="admin.home.cunkuan" />
          </span>
        </div>
      </ProCard>
    </ProCard>
  )
}
