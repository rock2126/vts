//+------------------------------------------------------------------+
//|                    Export_US_Stocks.mq5                          |
//+------------------------------------------------------------------+
#property copyright "Jong"
#property version   "1.00"
#property script_show_inputs

input string   InpSymbols = "MSFT.NAS,NVDA.NAS,AAPL.NAS,AMZN.NAS,META.NAS,AVGO.NAS,GOOG.NAS,BRKB.NYS,TSLA.NAS,WMT.NAS,JPM.NYS,LLY.NYS,V.NYS,ORCL.NYS,NFLX.NAS,MA.NYS,XOM.NYS,COST.NAS,PG.NYS,JNJ.NYS,GOOGL.NAS,PLTR.NAS,ABBV.NYS,BAC.NYS,HD.NYS,AMD.NAS,GE.NYS,CSCO.NAS,KO.NYS,CVX.NYS,UNH.NYS,IBM.NYS,CAT.NYS,WFC.NYS,MS.NYS,MU.NAS,MRK.NYS,AXP.NYS,GS.NYS,PM.NYS,TMUS.NAS,RTX.NYS,CRM.NYS,APP.NAS,ABT.NYS,TMO.NYS,MCD.NYS,AMAT.NAS,INTC.NAS,PEP.NAS";
input string   InpPeriods = "1M,5M,15M,30M,1H,4H,1D,1W,1MN";
input datetime Start_Time = D'2024.06.23 00:00';
input datetime End_Time   = D'2026.06.23 00:00';
input int      InpWarmupSeconds = 15;

void OnStart()
{
    string symbols[], periods[];
    int symbolCount = StringSplit(InpSymbols, ',', symbols);
    int periodCount = StringSplit(InpPeriods, ',', periods);
    if(symbolCount <= 0 || periodCount <= 0) {
        Print("Invalid symbols or periods configuration");
        return;
    }

    for(int s = 0; s < symbolCount; s++) {
        string sym0 = symbols[s];
        StringTrimLeft(sym0);
        StringTrimRight(sym0);
        SymbolSelect(sym0, true);
    }

    Print("US stock symbols activated: ", symbolCount,
          ", waiting ", InpWarmupSeconds, " seconds for history sync...");
    Sleep(InpWarmupSeconds * 1000);

    string timeRange = TimeToFileName(Start_Time) + "_" + TimeToFileName(End_Time);
    for(int s = 0; s < symbolCount; s++) {
        string sym = symbols[s];
        StringTrimLeft(sym);
        StringTrimRight(sym);

        for(int p = 0; p < periodCount; p++) {
            string pStr = periods[p];
            StringTrimLeft(pStr);
            StringTrimRight(pStr);

            ENUM_TIMEFRAMES tf = StringToTimeframe(pStr);
            if(tf == PERIOD_CURRENT && pStr != "CURRENT") {
                Print("Skip invalid timeframe: ", pStr);
                continue;
            }

            string fileName = StringFormat("kline\\%s\\%s\\%s_%s_%s.csv", sym, pStr, sym, pStr, timeRange);
            ExportFullData(sym, tf, fileName);
        }
    }

    Print("======= US stocks export finished =======");
}

ENUM_TIMEFRAMES StringToTimeframe(string periodText)
{
    if(periodText == "1M")  return PERIOD_M1;
    if(periodText == "5M")  return PERIOD_M5;
    if(periodText == "15M") return PERIOD_M15;
    if(periodText == "30M") return PERIOD_M30;
    if(periodText == "1H")  return PERIOD_H1;
    if(periodText == "4H")  return PERIOD_H4;
    if(periodText == "1D")  return PERIOD_D1;
    if(periodText == "1W")  return PERIOD_W1;
    if(periodText == "1MN") return PERIOD_MN1;
    return PERIOD_CURRENT;
}

void ExportFullData(string symbol, ENUM_TIMEFRAMES period, string fileName)
{
    MqlRates rates[];
    ArraySetAsSeries(rates, false);

    if(!SymbolSelect(symbol, true)) {
        Print("Symbol not found, skip: ", symbol);
        return;
    }

    int copied = -1;
    for(int attempt = 0; attempt < 150; attempt++) {
        copied = CopyRates(symbol, period, Start_Time, End_Time, rates);
        if(copied > 0) {
            break;
        }
        if((bool)SeriesInfoInteger(symbol, period, SERIES_SYNCHRONIZED)) {
            break;
        }
        Sleep(200);
    }

    if(copied <= 0) {
        Print("No data for ", symbol, " (", EnumToString(period), "), skip");
        return;
    }

    int digits = (int)SymbolInfoInteger(symbol, SYMBOL_DIGITS);
    int fh = FileOpen(fileName, FILE_WRITE | FILE_CSV | FILE_ANSI, ',');
    if(fh == INVALID_HANDLE) {
        Print("Cannot open file: ", fileName);
        return;
    }

    FileWrite(fh, "<DATE>", "<TIME>", "<OPEN>", "<HIGH>", "<LOW>", "<CLOSE>", "<TICKVOL>", "<VOL>", "<SPREAD>");
    for(int i = 0; i < copied; i++) {
        FileWrite(fh,
            TimeToString(rates[i].time, TIME_DATE),
            TimeToString(rates[i].time, TIME_MINUTES | TIME_SECONDS),
            DoubleToString(rates[i].open, digits),
            DoubleToString(rates[i].high, digits),
            DoubleToString(rates[i].low, digits),
            DoubleToString(rates[i].close, digits),
            (string)rates[i].tick_volume,
            (string)rates[i].real_volume,
            (string)rates[i].spread
        );
    }
    FileClose(fh);

    Print("Success: ", fileName, " [", copied, " rows]");
}

string TimeToFileName(datetime dt)
{
    MqlDateTime mdt;
    TimeToStruct(dt, mdt);
    return StringFormat("%04d%02d%02d%02d%02d", mdt.year, mdt.mon, mdt.day, mdt.hour, mdt.min);
}