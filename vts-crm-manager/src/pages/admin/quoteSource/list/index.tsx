import { DeleteOutlined, EditOutlined, SettingOutlined, UnorderedListOutlined } from '@ant-design/icons'
import { FormattedMessage, useIntl } from '@umijs/max'
import { useRequest } from 'ahooks'
import { Popconfirm, Tooltip } from 'antd'
import { useCallback, useEffect, useRef, useState } from 'react'

import PageContainer from '@/components/Admin/PageContainer'
import DragSortTable from '@/components/Admin/StandardTable/DragSortTable'
import TableAction from '@/components/Admin/TableAction'
import Button from '@/components/Base/Button'
import { useEnv } from '@/context/envProvider'
import { getQuoteSourceList, removeQuoteSource, sortQuoteSourceList } from '@/services/api/quoteSource'
import { message } from '@/utils/message'
import { push } from '@/utils/navigator'

import QuoteSourceSwitchRuleModal from './QuoteSourceSwitchRuleModal'
import RenameModal from './RenameModal'
import SubscribeListModal from './SubscribeListModal'
import { getColumns } from './tableConfig'

type Params = API.PageParams

export default function List() {
  const intl = useIntl()
  const { isMobile } = useEnv()
  const [modalQuoteSourceInfo, setQuoteSourceInfo] = useState<QuoteSource.QuoteSourceListItem>({})
  const [quoteSources, setQuoteSources] = useState<QuoteSource.QuoteSourceListItem[]>([])
  const quoteSourceSwitchRuleModalRef = useRef<any>(null)
  const renameModalRef = useRef<any>(null)
  const subscribeListModalRef = useRef<any>(null)

  const { data, loading, run } = useRequest(getQuoteSourceList, {
    manual: true,
    onSuccess: (res) => {
      setQuoteSources(res.data || [])
    }
  })

  useEffect(() => {
    run()
  }, [])

  const handleDragSortEnd = useCallback((beforeIndex: number, afterIndex: number, newQuoteSource: any) => {
    console.log('排序后的数据', newQuoteSource)
    // 模拟将排序后数据发送到服务器的场景 @TODO 请求接口修改数据
    // remoteData = newQuoteSource;
    setQuoteSources(newQuoteSource)
    sortQuoteSourceList({
      ids: newQuoteSource.map((item: any) => item.id).join(',')
    })
    // 请求成功之后刷新列表
    // run()
    message.info(intl.formatMessage({ id: 'mt.xiugailiepaixuchenggong' }))
  }, [])

  return (
    <PageContainer pageBgColorMode="gray">
      <DragSortTable
        columns={getColumns(run)}
        // ghost
        showOptionColumn
        opColumnWidth={isMobile ? 260 : intl.locale.startsWith('en') ? 360 : 260}
        scroll={{ x: 'max-content' }}
        hideSearch
        tableExtraRender={() => (
          <div className="flex items-center gap-x-3">
            <Button
              onClick={() => quoteSourceSwitchRuleModalRef.current?.show()}
              className="!px-2 !gap-x-0"
              icon={<img src="/img/switch-rule-icon.png" width={24} height={24} />}
            >
              <FormattedMessage id="mt.peizhiqiehuanguize" />
            </Button>
            <Button
              className="!px-2 !gap-x-0"
              onClick={() => push('/quote-sources/list/add')}
              icon={<img src="/img/add-quote-source-icon.png" width={24} height={24} />}
            >
              <FormattedMessage id="mt.xinzenghangqingyuan" />
            </Button>
          </div>
        )}
        renderOptionColumn={(record) => {
          return (
            <div className="inline-flex max-w-full flex-nowrap items-center gap-2 justify-end overflow-x-auto">
              <TableAction
                icon={<SettingOutlined />}
                onClick={() => {
                  // 跳转到交易页面，带上交易品种等信息，填入交易输入框
                  push(`/quote-sources/list/edit/${record.id}`)
                }}
              >
                <FormattedMessage id="mt.peizhi" />
              </TableAction>
              <TableAction
                icon={<EditOutlined />}
                onClick={() => {
                  renameModalRef.current?.show()
                  setQuoteSourceInfo(record)
                }}
              >
                <FormattedMessage id="mt.chongmingming" />
              </TableAction>
              <TableAction
                icon={<UnorderedListOutlined />}
                onClick={() => {
                  subscribeListModalRef.current?.show()
                  setQuoteSourceInfo(record)
                }}
              >
                <FormattedMessage id="mt.dingyueliebiao" />
              </TableAction>
              <Tooltip title={intl.formatMessage({ id: 'common.delete' })}>
                <Popconfirm
                  title={intl.formatMessage({ id: 'common.confirmDelete' })}
                  onConfirm={() => {
                    removeQuoteSource({ id: record.id }).then((res) => {
                      if (res.success) {
                        message.info(intl.formatMessage({ id: 'common.deleteSuccess' }))
                        run()
                      }
                    })
                  }}
                >
                  <TableAction danger icon={<DeleteOutlined />} aria-label={intl.formatMessage({ id: 'common.delete' })} />
                </Popconfirm>
              </Tooltip>
            </div>
          )
        }}
        pageSize={100}
        dataSource={quoteSources}
        onDragSortEnd={handleDragSortEnd}
        dragSortKey="sort"
      />
      {/* 配置切换规则弹窗 */}
      <QuoteSourceSwitchRuleModal ref={quoteSourceSwitchRuleModalRef} />
      {/* 重命名配置弹窗 */}
      <RenameModal
        ref={renameModalRef}
        info={modalQuoteSourceInfo}
        onClose={() => {
          setQuoteSourceInfo({})
        }}
      />
      {/* 订阅列表弹窗 */}
      <SubscribeListModal
        ref={subscribeListModalRef}
        info={modalQuoteSourceInfo}
        onClose={() => {
          setQuoteSourceInfo({})
        }}
      />
    </PageContainer>
  )
}
