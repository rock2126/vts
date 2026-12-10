import { ExclamationCircleOutlined } from '@ant-design/icons'
import { FormattedMessage, useIntl } from '@umijs/max'
import { Drawer } from 'antd'
import { useEffect, useState } from 'react'

import { tradeSocialLeadKeyMetrics } from '@/services/api/tradeSocial/lead'

type MetricKey = 'shouyibodonglu' | 'hufuxishu' | 'xiapubilv' | 'zuidahuiche'

const METRIC_KEYS: MetricKey[] = ['shouyibodonglu', 'hufuxishu', 'xiapubilv', 'zuidahuiche']

const METRIC_VALUE_KEYS: Record<MetricKey, keyof TradeSocialLead.LeadKeyMetricsItem> = {
  shouyibodonglu: 'volatility',
  hufuxishu: 'recoveryFactor',
  xiapubilv: 'sharpeRatio',
  zuidahuiche: 'maxDrawdown'
}

const METRIC_SUFFIX: Record<MetricKey, string> = {
  shouyibodonglu: '',
  hufuxishu: '',
  xiapubilv: '',
  zuidahuiche: '%'
}

type IProps = {
  leadId: string | number
}

export default function KeyMetrics({ leadId }: IProps) {
  const intl = useIntl()
  const [data, setData] = useState<TradeSocialLead.LeadKeyMetricsItem | null>(null)
  const [drawerOpen, setDrawerOpen] = useState(false)
  const [activeKey, setActiveKey] = useState<MetricKey>('shouyibodonglu')

  useEffect(() => {
    if (!leadId) return
    tradeSocialLeadKeyMetrics({ leadId }).then((res) => {
      if (res.success && res.data) {
        setData(res.data)
      }
    })
  }, [leadId])

  const handleRowClick = (key: MetricKey) => {
    setActiveKey(key)
    setDrawerOpen(true)
  }

  const formatValue = (key: MetricKey) => {
    const raw = data?.[METRIC_VALUE_KEYS[key]]
    if (raw === null || raw === undefined) return '--'
    const num = Number(raw)
    return isNaN(num) ? '--' : `${num.toFixed(4)}${METRIC_SUFFIX[key]}`
  }

  return (
    <>
      <div className="border border-[#e2e8f0] dark:border-[#2b333d] rounded-2xl pt-3 p-5.5 bg-white dark:bg-[#1b2026] shadow-[0_1px_2px_rgba(15,23,42,0.03)] flex flex-col gap-4">
        {/* Header */}
        <div className="flex items-center gap-1.5">
          <span className="text-xl text-primary font-medium">
            <FormattedMessage id="mt.guanjianzhibiao" />
          </span>
          <ExclamationCircleOutlined className="text-gray-400 cursor-pointer" onClick={() => setDrawerOpen(true)} />
        </div>

        {/* Metrics list */}
        <div className="flex flex-col gap-3.5">
          {METRIC_KEYS.map((key) => (
            <div
              key={key}
              className="flex items-center justify-between cursor-pointer hover:opacity-80"
              onClick={() => handleRowClick(key)}
            >
              <span className="text-sm text-gray-600">
                <FormattedMessage id={`mt.${key}`} />
              </span>
              <span className="text-base font-medium text-primary">{formatValue(key)}</span>
            </div>
          ))}
        </div>
      </div>

      {/* Description Drawer */}
      <Drawer
        title={intl.formatMessage({ id: 'mt.guanjianzhibiao' })}
        placement="bottom"
        height="auto"
        open={drawerOpen}
        onClose={() => setDrawerOpen(false)}
        styles={{ body: { paddingBottom: 32 } }}
      >
        {/* Tab nav */}
        <div className="flex items-center gap-4 border-b border-gray-100 mb-4 overflow-x-auto">
          {METRIC_KEYS.map((key) => (
            <button
              type="button"
              key={key}
              className={`pb-3 text-sm whitespace-nowrap border-b-2 transition-colors ${
                activeKey === key ? 'border-primary text-primary font-medium' : 'border-transparent text-gray-400'
              }`}
              onClick={() => setActiveKey(key)}
            >
              <FormattedMessage id={`mt.${key}`} />
            </button>
          ))}
        </div>
        {/* Description */}
        <p className="text-sm text-gray-600 leading-6">
          <FormattedMessage id={`mt.${activeKey}Desc`} />
        </p>
      </Drawer>
    </>
  )
}
