import { useIntl } from '@umijs/max'
import { toJS } from 'mobx'
import { observer } from 'mobx-react'
import { useEffect, useState } from 'react'

import ProFormText from '@/components/Admin/Form/ProFormText'
import StandardTable from '@/components/Admin/StandardTable'
import { useStores } from '@/context/mobxProvider'

import { getColumns } from './tableConfig'

type Params = API.PageParams

type IProps = {
  style?: React.CSSProperties
  onFieldsChange?: (changedFields: any, allFields: any) => void
  onValuesChange?: (values: any) => void
  initialValues?: QuoteSource.QuoteSourceListItem
}

const PAGE_SIZE = 10

function SubscribeList({ style, onFieldsChange, onValuesChange, initialValues }: IProps) {
  const intl = useIntl()
  const [rows, setRows] = useState<any>([])
  const [originalRows, setOriginalRows] = useState<any>([])
  const [pageNum, setPageNum] = useState(1)
  const { ws } = useStores()
  const quotes = toJS(ws.quotes)

  useEffect(() => {
    const data = (initialValues?.subSymbols || []).map((item: any) => ({
      symbol: item,
      quoteSourceCode: initialValues?.code,
      quoteSourceType: initialValues?.quoteSourceType
    }))
    setRows(data)
    setOriginalRows(data)
  }, [initialValues])

  const onChangeSymbol = (value: any) => {
    const searchList = originalRows.filter(
      (item: any) => (item.symbol || '').toLocaleUpperCase().indexOf((value || '').toLocaleUpperCase()) !== -1
    )
    setRows(searchList)
    // 订阅搜到的品种
    if (searchList.length) {
      ws.batchSubscribeSymbol({
        list: searchList.map((item: any) => ({ quoteSourceCode: initialValues?.code, symbol: item?.symbol }))
      })
    }
  }

  // 分页按需订阅品种行情
  const subscribeQuote = () => {
    const currentPageSymbolList = originalRows.slice((pageNum - 1) * PAGE_SIZE, pageNum * PAGE_SIZE)
    if (currentPageSymbolList.length) {
      ws.checkSocketReady(() => {
        ws.batchSubscribeSymbol({
          list: currentPageSymbolList.map((item: any) => ({ quoteSourceCode: initialValues?.code, symbol: item?.symbol }))
        })
      })
    }
  }

  useEffect(() => {
    if (originalRows.length) {
      subscribeQuote()
    }
  }, [pageNum, originalRows])

  useEffect(() => {
    return () => {
      // 关闭行情
      ws.close()
      console.log('关闭行情')
      setOriginalRows([])
      setRows([])
      setPageNum(1)
    }
  }, [])

  return (
    <div>
      {!!originalRows.length && (
        <div className="mb-3">
          <ProFormText
            fieldProps={{
              size: 'middle',
              onChange: (e) => {
                onChangeSymbol(e.target.value)
              }
            }}
            width={200}
            placeholder={intl.formatMessage({ id: 'mt.sousuopinzhong' })}
          />
        </div>
      )}
      <StandardTable
        columns={getColumns(onChangeSymbol)}
        // ghost
        showOptionColumn={false}
        dataSource={rows}
        search={{ optionRender: () => [] }}
        pageSize={PAGE_SIZE}
        scroll={{ x: 300 }}
        cardProps={{ bodyStyle: { padding: 0 } }}
        hideSearch
        size="small"
        rowKey="symbol"
        pagination={{
          total: rows.length,
          onShowSizeChange(current, size) {
            setPageNum(current)
          }
        }}
      />
    </div>
  )
}

export default observer(SubscribeList)
