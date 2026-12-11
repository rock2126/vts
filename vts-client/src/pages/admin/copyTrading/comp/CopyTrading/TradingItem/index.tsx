import { FormattedMessage, useModel } from '@umijs/max'
import classNames from 'classnames'
import { useEffect } from 'react'

import Iconfont from '@/components/Base/Iconfont'
import StoredImage from '@/components/Base/StoredImage'
import { IOrderProps } from '@/models/takers'

import { AccountTag } from '../../AccountTag'
import ListItemNumber, { IListItemNumber } from '../../ListItemNumber'

export const TradingItem = ({
  // item: { id, title, account, imageUrl, projectName, datas },
  item,
  columns,
  state,
  onClick,
  children
}: IOrderProps & {
  columns?: IListItemNumber & { label: React.ReactNode; align?: 'left' | 'right' }[]
  onClick?: () => void
  children?: React.ReactNode
}) => {
  const { followerId, tradeAccountId, name, imageUrl, projectName } = item

  const { initialState } = useModel('@@initialState')
  const accountList = initialState?.currentUser?.accountList

  // 找到 accountList 中 id 等於 followerId 的 account
  const account = accountList?.find((item) => item.id === tradeAccountId)

  useEffect(() => {
    console.log('account', account)
  }, [account])

  return (
    <div
      className="border rounded-2xl border-[#e2e8f0] dark:border-[#2b333d] bg-white dark:bg-[#1b2026] shadow-[0_1px_2px_rgba(15,23,42,0.03)] hover:border-[#cbd5e1] dark:hover:border-[#3c4654] hover:shadow-[0_10px_24px_-14px_rgba(15,23,42,0.14)] transition-all flex flex-col flex-1 w-full cursor-pointer overflow-hidden"
      onClick={onClick}
    >
      {/* header */}
      <div className="flex justify-between py-2.5 px-3.5">
        <div className="flex gap-3  items-center">
          <span className=" text-base font-bold">{account?.name}</span>
          <AccountTag size="auto" color={account?.groupName} code={account?.groupCode}>
            {/* {account?.groupName} */}
          </AccountTag>
        </div>
        <span>
          <FormattedMessage id="mt.xiangqing" />
        </span>
      </div>
      {/* footer */}
      <div className="border-t  border-gray-150 px-2 py-4 flex items-center justify-between gap-20 md:flex-nowrap flex-wrap w-full">
        {/* <div className=" grid grid-cols-7 gap-1 items-center "> */}
        <div className=" flex gap-2 items-center ">
          <div className="flex items-center gap-0.5 w-28">
            <Iconfont name="ren" width={38} color="var(--color-text-primary)" height={38} />
            <div className="flex flex-col ">
              <span className=" text-base font-normal leading-5">{tradeAccountId} </span>
              <span className=" text-xs text-gray-600">{name}</span>
            </div>
          </div>
          <Iconfont name="zhixiang" width={22} color="var(--color-text-primary)" height={22} />
          {/* <div className="flex gap-3 items-center max-w-28  col-span-5"> */}
          <div className="flex gap-3 items-center max-w-28 ">
            {/* 頭像列表 第一个 */}
            <div className=" text-primary text-sm font-pf-medium flex gap-1.5 items-center">
              <div className="w-6 h-6 rounded-full overflow-hidden border border-solid border-gray-340 shrink-0">
                {imageUrl ? (
                  <StoredImage src={imageUrl} width={24} height={24} preview={false} className="w-full h-full object-cover" />
                ) : (
                  <img src="/img/logo-only.png" width={24} height={24} className="w-full h-full object-cover" />
                )}
              </div>
              <span>{projectName}</span>
            </div>
            {/* {followers
              .filter((item, idx) => idx < 1)
              .map((item, idx) => {
                return (
                  <div className=" text-primary text-sm font-pf-medium flex gap-1 items-center" key={idx}>
                    <img
                      src={item.avatar}
                      width={24}
                      height={24}
                      className="rounded-full border border-solid border-gray-340"
                      style={{
                        transform: `translateX(${idx * -14}px)`
                      }}
                    />
                    &nbsp;{item.name}
                  </div>
                )
              })} */}

            {/* {followers.length > 5 && (
              <div
                className="rounded-full  text-primary bg-white flex items-center justify-center text-center text-lg font-medium  w-6 h-6 flex-shrink-0 z-10 "
                style={{
                  transform: `translateX(${5 * -14}px)`
                }}
              >
                <span>...</span>
              </div>
            )} */}
          </div>
        </div>
        {/* flex flex-row justify-between */}
        <div className={classNames(`flex flex-row justify-between flex-1 flex-grow gap-6  `)}>
          {columns?.map((col, idx) => (
            <div className={classNames(`flex flex-col gap-0.5 ${col.align === 'right' ? 'items-end' : 'items-start'}`)} key={idx}>
              <ListItemNumber item={item} {...col} key={idx} />
              <span className=" text-xs font-normal text-gray-600">{col.label}</span>
            </div>
          ))}
        </div>
        {children}
      </div>
    </div>
  )
}
