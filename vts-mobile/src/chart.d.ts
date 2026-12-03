declare module '*kline-chart.mjs' {
    export function loadChartPage(
        request: (p: Record<string, unknown>) => Promise<any>,
        options: { symbol: string; resolution: string; end: number; size: number; first: boolean },
        round: (n: number) => number,
        format: (n: number) => string
    ): Promise<{ bars: any[]; buckets: any[]; series: string }>
    export function applyQuote(
        last: any,
        period: string,
        buckets: any[],
        timestamp: number,
        price: number
    ): any
}
