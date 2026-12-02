import type { IBasicDataFeed, LibrarySymbolInfo, PeriodParams, ResolutionString, HistoryCallback, DatafeedErrorCallback, SubscribeBarsCallback } from '../vts-client/src/libs/charting_library'

export interface ChartCallbacks {
  locale?: string
  setActiveSymbolInfo(info: { symbolInfo: LibrarySymbolInfo, resolution: ResolutionString, subscriberUID?: string, onRealtimeCallback?: SubscribeBarsCallback, onResetCacheNeededCallback?: () => void }): void
  removeActiveSymbol(uid: string): void
  getDataFeedBarCallback(request: PeriodParams & { symbolInfo: LibrarySymbolInfo, resolution: ResolutionString, onHistoryCallback: HistoryCallback, onErrorCallback: DatafeedErrorCallback }): void
}

interface Options extends ChartCallbacks {
  loadSymbol(name: string): unknown
  resolution(): unknown
  symbols?: { name: string, description?: string, exchange?: string, type: string }[]
  events: {
    on(event: 'symbol_change', callback: () => void): void
    off(event: 'symbol_change', callback: () => void): void
  }
}

export class ChartDatafeed implements IBasicDataFeed {
  constructor(options: Options)
  onReady: IBasicDataFeed['onReady']
  resolveSymbol: IBasicDataFeed['resolveSymbol']
  searchSymbols: IBasicDataFeed['searchSymbols']
  getBars: IBasicDataFeed['getBars']
  subscribeBars: IBasicDataFeed['subscribeBars']
  unsubscribeBars: IBasicDataFeed['unsubscribeBars']
  dispose(): void
}
