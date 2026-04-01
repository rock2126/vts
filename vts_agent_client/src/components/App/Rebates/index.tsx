import { useTheme } from '@/context/themeProvider'
import { colorWhite } from '@/theme/theme.config'
import { push } from '@/utils/navigator'
import { FormattedMessage } from '@umijs/max'
import { observer } from 'mobx-react'
import RebatesRecords from './Records'

function Rebates({ noMore = false }: { noMore?: boolean }) {
  const { theme } = useTheme()

  return (
    <div
      className="md:rounded-[28px] rounded-[16px]"
      style={{
        height: '100%',
        flex: 1,
        backgroundColor: colorWhite,
        // aspectRatio: 505 / 270,
        padding: 20,
        display: 'flex',
        flexDirection: 'column'
      }}
    >
      <div className="flex flex-row justify-between">
        <span className="text-lg font-medium">
          <FormattedMessage id="a.fanyongmingxi" />
        </span>
        {!noMore && (
          <span
            className="text-sm cursor-pointer"
            onClick={() => {
              push('/rebate')
            }}
            style={{
              color: theme.colors.textColor.weak
            }}
          >
            <FormattedMessage id="a.gengduo" />
          </span>
        )}
      </div>
      <RebatesRecords />
    </div>
  )
}

export default observer(Rebates)
