//+------------------------------------------------------------------+
//|                    MultiSymbol_MultiPeriod_Exporter.mq5          |
//+------------------------------------------------------------------+
#property copyright "Jong"
#property version   "2.00"
#property script_show_inputs

// 外汇主要品种
input string   InpSymbols = "EURUSD,GBPUSD,USDJPY,AUDUSD,USDCHF,USDCAD,NZDUSD,"
                             "EURJPY,GBPJPY,EURGBP,EURCHF,EURAUD,GBPAUD,GBPCHF,"
                             "AUDJPY,AUDNZD,CADJPY,NZDJPY,USDCNH,USDHKD,"
                             // 贵金属/商品
                             "XAUUSD,XAGUSD,USOIL,UKOIL,"
                             // 加密货币
                             "BTC,ETH,LTC,DOGE,SOL,"
                             // 股指
                             "HK50,NAS100,US30,US500,JPN225,GER40,CHA50"; // 品种列表（逗号分隔）
input string   InpPeriods = "1M,5M,15M,30M,1H,4H,1D,1W,1MN";        // 周期（支持: 1M,5M,15M,30M,1H,4H,1D,1W,1MN）
input datetime Start_Time = D'2024.06.17 00:00';
input datetime End_Time   = D'2026.06.23 10:00';

void OnStart()
{
    string symbols[], periods[];
    int symbolCount = StringSplit(InpSymbols, ',', symbols);
    int periodCount = StringSplit(InpPeriods, ',', periods);
    if(symbolCount <= 0 || periodCount <= 0) { Print("错误: 品种或周期配置不正确"); return; }

    string timeRange = TimeToFileName(Start_Time) + "_" + TimeToFileName(End_Time);
    for(int s = 0; s < symbolCount; s++) {
        string sym = symbols[s]; StringTrimLeft(sym); StringTrimRight(sym);
        for(int p = 0; p < periodCount; p++) {
            string pStr = periods[p]; StringTrimLeft(pStr); StringTrimRight(pStr);
            ENUM_TIMEFRAMES tf = StringToTimeframe(pStr);
            if(tf == PERIOD_CURRENT && pStr != "CURRENT") { Print("跳过无效周期: ", pStr); continue; }
            string fileName = StringFormat("kline\\%s\\%s\\%s_%s_%s.csv", sym, pStr, sym, pStr, timeRange);
            ExportFullData(sym, tf, fileName);
        }
    }
    Print("======= 批量导出任务全部结束 =======");
}

ENUM_TIMEFRAMES StringToTimeframe(string p)
{
    if(p=="1M")  return PERIOD_M1;  if(p=="5M")  return PERIOD_M5;
    if(p=="15M") return PERIOD_M15; if(p=="30M") return PERIOD_M30;
    if(p=="1H")  return PERIOD_H1;  if(p=="4H")  return PERIOD_H4;
    if(p=="1D")  return PERIOD_D1;  if(p=="1W")  return PERIOD_W1;
    if(p=="1MN") return PERIOD_MN1;
    return PERIOD_CURRENT;
}

void ExportFullData(string symbol, ENUM_TIMEFRAMES period, string fileName)
{
    MqlRates rates[];
    ArraySetAsSeries(rates, false);
    int copied = CopyRates(symbol, period, Start_Time, End_Time, rates);
    if(copied <= 0) { Print("无法获取 ", symbol, " (", EnumToString(period), ") 数据，跳过"); return; }

    int fh = FileOpen(fileName, FILE_WRITE|FILE_CSV|FILE_ANSI, ',');
    if(fh != INVALID_HANDLE) {
        FileWrite(fh, "<DATE>","<TIME>","<OPEN>","<HIGH>","<LOW>","<CLOSE>","<TICKVOL>","<VOL>","<SPREAD>");
        for(int i = 0; i < copied; i++) {
            FileWrite(fh,
                TimeToString(rates[i].time, TIME_DATE),
                TimeToString(rates[i].time, TIME_MINUTES|TIME_SECONDS),
                DoubleToString(rates[i].open, 5), DoubleToString(rates[i].high, 5),
                DoubleToString(rates[i].low, 5),  DoubleToString(rates[i].close, 5),
                (string)rates[i].tick_volume, (string)rates[i].real_volume, (string)rates[i].spread
            );
        }
        FileClose(fh);
        Print("成功: ", fileName, " [", copied, "行]");
    }
}

string TimeToFileName(datetime dt)
{
    MqlDateTime mdt; TimeToStruct(dt, mdt);
    return StringFormat("%04d%02d%02d%02d%02d", mdt.year, mdt.mon, mdt.day, mdt.hour, mdt.min);
}