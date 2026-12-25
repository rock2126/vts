import { useIntl } from '@umijs/max'
import { useRequest } from 'ahooks'
import { Alert, Form, Select } from 'antd'
import { forwardRef, useEffect, useImperativeHandle, useMemo, useState } from 'react'

import { getSymbolTree } from '@/services/api/quoteSource'

const DEFAULT_NON_CRYPTO_WILDCARDS = ['Commodities/*', 'Forex/*', 'Indices/*', 'Stocks/*']

export const parseSymbolPaths = (input?: string | string[]): string[] => {
  const rawItems = Array.isArray(input) ? input : typeof input === 'string' ? [input] : []
  const seen = new Set<string>()
  const result: string[] = []
  rawItems.forEach((entry) => {
    String(entry || '')
      .split(',')
      .map((part) => part.trim())
      .filter(Boolean)
      .forEach((item) => {
        if (!seen.has(item)) {
          seen.add(item)
          result.push(item)
        }
      })
  })
  return result
}

const isCryptoPath = (value: string) => value.split('/')[0]?.trim().toLowerCase() === 'crypto'

type SymbolTreeNode = {
  path?: string
  title?: string
  isSymbol?: boolean
  children?: SymbolTreeNode[]
}

const collectSymbolOptions = (nodes: SymbolTreeNode[]) => {
  const groupWildcards = new Set<string>(DEFAULT_NON_CRYPTO_WILDCARDS)
  const symbolPaths = new Set<string>()
  const cryptoEntries = new Set<string>()
  const cryptoSymbols = new Set<string>()

  const walk = (items: SymbolTreeNode[]) => {
    items.forEach((node) => {
      const normalizedPath = String(node?.path || '')
        .replace(/^\/+/, '')
        .trim()
      if (normalizedPath) {
        if (isCryptoPath(normalizedPath)) {
          if (node.isSymbol) {
            cryptoEntries.add(normalizedPath)
            const leaf = String(node.title || normalizedPath.split('/').pop() || '')
              .trim()
              .toUpperCase()
            if (leaf) cryptoSymbols.add(leaf)
          } else {
            cryptoEntries.add(`${normalizedPath}/*`)
          }
        } else if (node.isSymbol) {
          symbolPaths.add(normalizedPath)
        } else {
          groupWildcards.add(`${normalizedPath}/*`)
        }
      }
      if (Array.isArray(node?.children) && node.children.length > 0) {
        walk(node.children)
      }
    })
  }

  walk(Array.isArray(nodes) ? nodes : [])

  const nonCryptoWildcards = Array.from(groupWildcards).sort((a, b) => a.localeCompare(b))
  const nonCryptoSymbols = Array.from(symbolPaths).sort((a, b) => a.localeCompare(b))
  const cryptoList = Array.from(cryptoEntries).sort((a, b) => {
    const aWild = a.endsWith('/*') ? 0 : 1
    const bWild = b.endsWith('/*') ? 0 : 1
    return aWild - bWild || a.localeCompare(b)
  })

  return { nonCryptoWildcards, nonCryptoSymbols, cryptoList, cryptoSymbols }
}

type IProps = {
  style?: React.CSSProperties
  onFieldsChange?: (changedFields: any, allFields: any) => void
  onValuesChange?: (values: any) => void
  initialValues?: any
}

export default forwardRef(({ style, onFieldsChange, onValuesChange, initialValues }: IProps, ref) => {
  const intl = useIntl()
  const [formData, setFormData] = useState<any>({})
  const [form] = Form.useForm()
  const selectedPaths = Form.useWatch('symbolPaths', form) as string[] | undefined

  useImperativeHandle(ref, () => {
    return form
  })

  const { data: treeDataRes, loading: treeLoading } = useRequest(() => getSymbolTree({ symbol: '' }))

  const { selectOptions, cryptoSymbols } = useMemo(() => {
    const nodes = (treeDataRes?.data || []) as SymbolTreeNode[]
    const { nonCryptoWildcards, nonCryptoSymbols, cryptoList, cryptoSymbols: cryptoSet } = collectSymbolOptions(nodes)

    const options = [
      {
        label: intl.formatMessage({ id: 'mt.holiday.groupWildcards' }),
        options: nonCryptoWildcards.map((value) => ({ label: value, value }))
      },
      ...(nonCryptoSymbols.length > 0
        ? [
            {
              label: intl.formatMessage({ id: 'mt.holiday.symbolPaths' }),
              options: nonCryptoSymbols.map((value) => ({ label: value, value }))
            }
          ]
        : []),
      ...(cryptoList.length > 0
        ? [
            {
              label: intl.formatMessage({ id: 'mt.holiday.cryptoGroup' }),
              options: cryptoList.map((value) => ({ label: value, value }))
            }
          ]
        : [])
    ]

    return { selectOptions: options, cryptoSymbols: cryptoSet }
  }, [treeDataRes, intl])

  const hasCryptoSelected = useMemo(() => {
    const current = parseSymbolPaths(selectedPaths)
    return current.some((item) => isCryptoPath(item) || cryptoSymbols.has(item.trim().toUpperCase()))
  }, [selectedPaths, cryptoSymbols])

  // 动态回显表单项值，不能仅依赖 initialValues
  useEffect(() => {
    form.setFieldsValue({
      symbolPaths: parseSymbolPaths(initialValues?.symbolPaths ?? initialValues?.symbols)
    })
  }, [initialValues, form])

  return (
    <Form
      onValuesChange={async (values) => {
        const newValues = { ...formData, ...values }
        setFormData(newValues)
        onValuesChange?.(newValues)
      }}
      onFieldsChange={(changedFields, allFields) => {
        onFieldsChange?.(changedFields, allFields)
      }}
      initialValues={initialValues}
      form={form}
      layout="vertical"
      style={style}
    >
      <Form.Item
        name="symbolPaths"
        label={intl.formatMessage({ id: 'mt.symbol' })}
        extra={intl.formatMessage({ id: 'mt.holiday.symbolPathTip' })}
        normalize={parseSymbolPaths}
        rules={[
          {
            required: true,
            validator: async (_, value) => {
              if (!parseSymbolPaths(value).length) {
                return Promise.reject(new Error(intl.formatMessage({ id: 'mt.xuanzepinzhong' })))
              }
              return Promise.resolve()
            }
          }
        ]}
      >
        <Select
          mode="tags"
          size="large"
          allowClear
          showSearch
          loading={treeLoading}
          tokenSeparators={[',']}
          options={selectOptions}
          placeholder={intl.formatMessage({ id: 'mt.holiday.symbolPathPlaceholder' })}
          optionFilterProp="label"
          filterOption={(input, option) => {
            const keyword = input.trim().toLowerCase()
            const optValue = option && 'value' in option ? String(option.value || '') : ''
            const optLabel = String(option?.label || '')
            return optValue.toLowerCase().includes(keyword) || optLabel.toLowerCase().includes(keyword)
          }}
        />
      </Form.Item>
      {hasCryptoSelected && <Alert type="warning" showIcon message={intl.formatMessage({ id: 'mt.holiday.cryptoWarning' })} />}
    </Form>
  )
})
