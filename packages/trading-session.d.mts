export function sessionClock(date: Date, timeZone?: string | false): { day: string; minute: number }

export type ContractDay = {
  weekDay: string
  timeZone?: string
  isAlone?: boolean | number | string
  trade?: number[]
  price?: number[]
}
export function inContractSession(schedule: ContractDay[], kind: 'price' | 'trade', date?: Date): boolean
export function nextContractSessionOpen(schedule: ContractDay[], kind?: 'price' | 'trade', date?: Date): Date | null
export function beijingWeekStart(date?: Date): number
export function beijingSessions(schedule: ContractDay[], weekStart: number): {
  weekDay: 'MONDAY' | 'TUESDAY' | 'WEDNESDAY' | 'THURSDAY' | 'FRIDAY' | 'SATURDAY' | 'SUNDAY'
  price: [number, number][]
  trade: [number, number][]
}[]
