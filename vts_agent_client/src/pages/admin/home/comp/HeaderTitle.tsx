import { FormattedMessage } from '@umijs/max'

import SwitchPcOrWapLayout from '@/layouts/SwitchPcOrWapLayout'

export default function HeaderTitle() {
  return (
    <SwitchPcOrWapLayout
      pcComponent={
        <>
          <div className="flex items-center pl-3">
            <h1 className="text-xl font-bold pt-4 pb-5">
              <FormattedMessage id="common.home" />
            </h1>
            {/* <span className="text-xs pl-3 text-sub">
              <FormattedMessage id="admin.message.lastLoginTime" />
              ：2023-06-30 08:00
            </span> */}
          </div>
        </>
      }
      wapComponent={
        <>
          <h1 className="text-xl font-bold pt-4 mb-2">
            <FormattedMessage id="common.home" />
          </h1>
          {/* <div className="text-xs text-sub pt-2 mb-2">
            <FormattedMessage id="admin.message.lastLoginTime" />
            ：2023-06-30 08:00
          </div> */}
        </>
      }
    />
  )
}
