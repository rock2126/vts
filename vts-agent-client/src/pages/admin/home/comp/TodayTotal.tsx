import { FormattedMessage } from '@umijs/max'

export default function TodayTotal() {
  return (
    <>
      <div className="flex items-center justify-between">
        <div className="flex flex-col items-center">
          <span className="text-main font-bold text-base">$ 123</span>
          <span className="text-sub">
            <FormattedMessage id="admin.xinzengyongjin" />
          </span>
        </div>
        <div className="flex flex-col items-center">
          <span className="text-main font-bold text-base">{/* {homeInfo?.newAgent || 0} <FormattedMessage id="admin.people" /> */}</span>
          <span className="text-sub">
            <FormattedMessage id="admin.xinzengyonghu" />
          </span>
        </div>
        <div className="flex flex-col items-center">
          <span className="text-main font-bold text-base">$ 123</span>
          <span className="text-sub">
            <FormattedMessage id="admin.xinzengrujin" />
          </span>
        </div>
      </div>
      <div className="text-sub text-[12px] pt-2">
        <FormattedMessage id="admin.home.orgTips" />
      </div>
    </>
  )
}
