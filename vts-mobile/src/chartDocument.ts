// The chart runs in an isolated document. Its only data source is the native history and tick bridge.
export const chartPeriods = ['1', '5', '15', '30', '60', '240', '1D', '1W', '1M']
export function chartDocument(
    site: string,
    symbol: string,
    decimal: number,
    language: string,
    exchange: string
) {
    const locale: Record<string, string> = {
        'zh-CN': 'zh',
        'zh-TW': 'zh_TW',
        'en-US': 'en',
        'ja-JP': 'ja',
        'vi-VN': 'vi',
        'id-ID': 'id_ID',
        'ms-MY': 'ms_MY',
        'th-TH': 'th',
    }
    const settings = JSON.stringify({
        symbol,
        exchange,
        pricescale: 10 ** Math.max(0, Math.min(12, decimal)),
        locale: locale[language] || 'en',
        periods: chartPeriods,
    }).replace(/</g, '\\u003c')
    const library = new URL('/tradingview/charting_library/', site).href.replace(/"/g, '&quot;')
    return `<!doctype html><html><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
  <style>html,body,#chart{margin:0;width:100%;height:100%;overflow:hidden;background:white}</style>
  </head><body><div id="chart"></div>
  <script>
  const config=${settings}, pending=new Map(),subscriptions=new Map();
  let seq=0, resolution='1';
  function native(event){window.ReactNativeWebView.postMessage(JSON.stringify(event))}
  window.receiveChartEvent=function(event){
    if(event.type==='bar'){subscriptions.get(event.uid)?.(event.bar);return}
    const request=pending.get(event.id);if(!request)return;
    pending.delete(event.id);
    if(event.type==='error')request.error('History unavailable');
    else request.history(event.bars,{noData:event.bars.length===0});
  };
  function start(){
    const feed={
      onReady(cb){setTimeout(()=>cb({supported_resolutions:config.periods}),0)},
      searchSymbols(_text,_exchange,_type,cb){setTimeout(()=>cb([]),0)},
      resolveSymbol(_name,cb){setTimeout(()=>cb({
        name:config.symbol,ticker:config.symbol,description:config.symbol,type:'forex',exchange:config.exchange,
        listed_exchange:config.exchange,session:'0000-0000|0000-0000:1234567;1',timezone:/[DWMY]$/.test(resolution)?'Etc/UTC':'Asia/Shanghai',
        pricescale:config.pricescale,minmov:1,format:'price',has_intraday:true,has_daily:true,has_weekly_and_monthly:true,
        supported_resolutions:config.periods,intraday_multipliers:config.periods.slice(0,6),data_status:'streaming'
      }),0)},
      getBars(_symbol,period,range,history,error){
        resolution=period;const id=++seq;pending.set(id,{history,error});
        native({type:'history',id,period,end:range.to,count:range.countBack,first:range.firstDataRequest})
      },
      subscribeBars(_symbol,period,cb,uid){subscriptions.set(uid,cb);native({type:'subscribe',uid,period})},
      unsubscribeBars(uid){subscriptions.delete(uid);native({type:'unsubscribe',uid})}
    };
    try{
      const widget=new TradingView.widget({container:'chart',library_path:'${library}',autosize:true,symbol:config.symbol,
        interval:'1',locale:config.locale,timezone:'exchange',datafeed:feed,
        disabled_features:['header_compare','header_symbol_search','header_saveload','header_undo_redo','study_templates',
          'timeframes_toolbar','header_fullscreen_button','left_toolbar','header_screenshot','context_menus','show_chart_property_page'],
        enabled_features:['hide_resolution_in_legend','hide_left_toolbar_by_default']});
      widget.onChartReady(()=>{
        const chart=widget.activeChart();
        for(const length of [5,10,30])chart.createStudy('Moving Average',false,false,{length}).catch(()=>{});
        chart.createStudy('MACD',false,false,{in_0:12,in_1:26,in_2:9,in_3:'close'}).catch(()=>{});
        native({type:'ready'});
      })
    }catch{native({type:'unavailable'})}
  }
  </script><script src="${library}charting_library.standalone.js" onload="start()" onerror="native({type:'unavailable'})"></script></body></html>`
}
