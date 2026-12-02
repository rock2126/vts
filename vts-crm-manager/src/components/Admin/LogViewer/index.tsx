import { useIntl, useLocation, useModel } from '@umijs/max'
import { Descriptions, Drawer, Tag } from 'antd'
import { useState } from 'react'

import PageContainer from '@/components/Admin/PageContainer'
import StandardTable, { ProColumns } from '@/components/Admin/StandardTable'
import TableAction from '@/components/Admin/TableAction'
import { getLogPage, LogKind, LogRecord, logSummary } from '@/services/api/systemLog'

export default function LogPage() {
  const intl = useIntl()
  const { pathname } = useLocation()
  const { initialState } = useModel('@@initialState')
  const kind = pathname.split('/').filter(Boolean).pop() as LogKind
  const [detail, setDetail] = useState<LogRecord>()
  const t = (key: string) => intl.formatMessage({ id: `logs.${key}` })
  const keywordField = kind === 'system-error' ? 'exception' : kind === 'sms' ? 'sms' : kind === 'email' ? 'email' : 'operation'
  const operatorField = kind === 'client' ? 'customer' : kind === 'admin' ? 'admin' : 'operator'
  const columns: ProColumns<LogRecord>[] = [
    { title: t('time'), dataIndex: 'createTime', hideInSearch: true, width: 180 },
    {
      title: t('summary'),
      dataIndex: 'title',
      hideInSearch: false,
      width: 240,
      formItemProps: { label: t(`filter.${keywordField}`) },
      fieldProps: { placeholder: t(`filter.${keywordField}Placeholder`), allowClear: true },
      renderText: (_, record) => logSummary(record) || '—'
    },
    ...(kind === 'email'
      ? [
          {
            title: t('status'),
            dataIndex: 'status',
            hideInSearch: true,
            width: 120,
            render: (_: any, record: LogRecord) => (
              <Tag color={record.status === 'SUCCESS' ? 'success' : record.status === 'FAIL' ? 'error' : 'processing'}>
                {t(`status.${record.status || 'SENDING'}`)}
              </Tag>
            )
          },
          { title: t('channel'), dataIndex: 'sendChannel', hideInSearch: true, width: 160 }
        ]
      : [
          {
            title: t('operator'),
            dataIndex: 'createBy',
            hideInSearch: kind === 'personal',
            width: 160,
            formItemProps: { label: t(`filter.${operatorField}`) },
            fieldProps: { placeholder: t(`filter.${operatorField}Placeholder`), allowClear: true }
          },
          { title: t('service'), dataIndex: 'serviceId', hideInSearch: true, width: 170 },
          { title: t('method'), dataIndex: 'method', hideInSearch: true, width: 100 },
          { title: t('uri'), dataIndex: 'requestUri', hideInSearch: true, width: 260 },
          { title: t('ip'), dataIndex: 'remoteIp', hideInSearch: true, width: 150 },
          ...(kind === 'sms' || kind === 'system-error'
            ? []
            : [
                {
                  title: t('duration'),
                  dataIndex: 'time',
                  hideInSearch: true,
                  width: 120,
                  renderText: (value: any) => (value === null || value === undefined || value === '' ? '—' : `${value} ms`)
                }
              ])
        ]),
    {
      title: t('filter.date'),
      dataIndex: 'dateRangeNoTime',
      valueType: 'dateRange',
      hideInTable: true,
      fieldProps: { placeholder: [t('filter.startDate'), t('filter.endDate')], style: { width: '100%' } }
    }
  ]
  return (
    <PageContainer pageBgColorMode="gray">
      <StandardTable<LogRecord>
        key={kind}
        className="crm-log-viewer"
        columns={columns}
        showOptionColumn
        hiddenEditBtn
        hiddenDeleteBtn
        form={{ layout: 'vertical', labelWidth: 'auto' }}
        search={{ span: 6, layout: 'vertical', labelWidth: 'auto', submitterColSpanProps: { span: 6 } }}
        action={{ query: (params) => getLogPage(kind, params, initialState?.currentUser?.account) }}
        renderOptionColumn={(record) => <TableAction onClick={() => setDetail(record)}>{t('details')}</TableAction>}
      />
      <Drawer title={t('details')} open={!!detail} onClose={() => setDetail(undefined)} width={560}>
        {detail && (
          <Descriptions
            column={1}
            bordered
            items={[
              { key: 'id', label: t('id'), children: String(detail.id || '—') },
              { key: 'time', label: t('time'), children: detail.createTime || '—' },
              { key: 'summary', label: t('summary'), children: logSummary(detail) || '—' },
              ...['createBy', 'serviceId', 'method', 'requestUri', 'remoteIp', 'logLevel', 'exceptionName'].map((key) => ({
                key,
                label: t(key),
                children: detail[key] === null || detail[key] === undefined ? '—' : String(detail[key])
              }))
            ]}
          />
        )}
      </Drawer>
    </PageContainer>
  )
}
