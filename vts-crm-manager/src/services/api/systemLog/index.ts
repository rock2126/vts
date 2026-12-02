import { request } from '@/utils/request'

export type LogKind = 'admin' | 'client' | 'system-error' | 'sms' | 'email' | 'personal'
export type LogRecord = Record<string, any>

export async function getLogPage(kind: LogKind, params: Record<string, any>, account?: string) {
  const { current = 1, size, pageSize, startTime, endTime, title, createBy } = params
  const paging = { current, size: size || pageSize || 20 }
  if (kind === 'email') {
    return request('/api/blade-email/emailApi/emailSend/list', {
      method: 'GET',
      params: { ...paging, startTime, endTime, title }
    })
  }
  if (kind === 'personal' && !account) return { success: true, data: { records: [], total: 0 } }
  const filters: Record<string, any> = {
    ...paging,
    ...(createBy && { createBy_like: createBy }),
    ...(startTime && { createTime_ge: `${startTime} 00:00:00` }),
    ...(endTime && { createTime_le: `${endTime} 23:59:59` })
  }
  // Each journal stores its summary differently; SMS/error tables have no title column.
  if (title) {
    const summaryColumn = kind === 'system-error' ? 'exceptionName_like' : kind === 'sms' ? 'logData_like' : 'title_like'
    filters[summaryColumn] = title
  }
  if (kind === 'admin') filters.requestUri_notlike = 'Client/'
  if (kind === 'client') filters.requestUri_like = 'Client/'
  if (kind === 'sms') filters.logId_equal = 'sms'
  if (kind === 'personal') {
    delete filters.createBy_like
    filters.createBy_equal = account
  }
  // Generic log controllers bind query values through Condition/QueryWrapper.
  const type = kind === 'system-error' ? 'error' : kind === 'sms' ? 'usual' : 'api'
  return request(`/api/blade-log/${type}/list`, { method: 'GET', params: filters })
}

export function logSummary(record: LogRecord): string {
  if (record.title) return String(record.title)
  if (record.exceptionName) return String(record.exceptionName)
  if (record.logData) {
    try {
      return String(JSON.parse(record.logData).description || record.logId || '')
    } catch {
      return String(record.logId || '')
    }
  }
  return ''
}
