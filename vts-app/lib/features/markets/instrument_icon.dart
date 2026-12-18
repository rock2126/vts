import 'package:flutter/material.dart';
import 'package:flutter_svg/flutter_svg.dart';

import '../../core/theme/app_theme.dart';

// Only names shipped in assets/symbols are accepted. Some feed symbols differ
// from the corresponding filename in the shared VTS symbol set.
const _png = {
  'AUDJPY',
  'AUDNZD',
  'AUDUSD',
  'CADJPY',
  'CHA300',
  'CHA50',
  'DOGEUSD',
  'EURAUD',
  'EURCHF',
  'EURGBP',
  'EURJPY',
  'EURUSD',
  'GBPAUD',
  'GBPCHF',
  'GBPJPY',
  'GBPUSD',
  'GER30',
  'GER40',
  'GOLD',
  'HK50',
  'JPN225',
  'NAS100',
  'NZDJPY',
  'NZDUSD',
  'SILVER',
  'UKOIL',
  'US30',
  'US500',
  'USDCAD',
  'USDCHF',
  'USDCNH',
  'USDHKD',
  'USDJPY',
  'USOIL',
};
const _stock = {'AAPL', 'AMZN', 'GOOG', 'MSFT', 'NVDA', 'TSLA'};
const _svg = {
  'AMD',
  'AVGO',
  'CAT',
  'GS',
  'IBM',
  'JPM',
  'KO',
  'MA',
  'MCD',
  'META',
  'NFLX',
  'NKE',
  'ORCL',
  'WMT'
};
const _crypto = {
  'AAVE',
  'ADA',
  'ATOM',
  'AXS',
  'BTC',
  'DOT',
  'ETH',
  'FIL',
  'LTC',
  'SAND',
  'SOL',
  'UNI',
  'XRP'
};
const _aliases = {
  'XAUUSD': 'GOLD',
  'XAGUSD': 'SILVER',
  'BCH': 'BCHISDT',
  'DOGE': 'DOGEUSD'
};

String? instrumentAsset(String symbol) {
  final name = symbol.trim().toUpperCase();
  final base = name.replaceFirst(RegExp(r'(\.NAS|USDT?)$'), '');
  if (_stock.contains(name) || name == '$base.NAS' && _stock.contains(base)) {
    return 'assets/symbols/$base.NAS.png';
  }
  if (_svg.contains(name)) return 'assets/symbols/$name.svg';
  if (_png.contains(name)) return 'assets/symbols/$name.png';
  if (_crypto.contains(base)) return 'assets/symbols/${base}USDT.png';
  final alias = _aliases[name] ?? _aliases[base];
  return alias == null ? null : 'assets/symbols/$alias.png';
}

/// The fixed slot prevents text movement while a bundled image is decoded.
class InstrumentIcon extends StatelessWidget {
  const InstrumentIcon(this.symbol, {this.size = 28, super.key});
  final String symbol;
  final double size;

  @override
  Widget build(BuildContext context) {
    final path = instrumentAsset(symbol);
    final pixels = (size * MediaQuery.devicePixelRatioOf(context)).ceil();
    final fallback = ColoredBox(
      color: context.strip,
      child: Icon(Icons.show_chart, size: size * .7, color: context.muted),
    );
    return ExcludeSemantics(
        child: SizedBox.square(
            dimension: size,
            child: ClipOval(
              child: path == null
                  ? fallback
                  : path.endsWith('.svg')
                      ? SvgPicture.asset(path,
                          placeholderBuilder: (_) => fallback)
                      : Image.asset(path,
                          cacheWidth: pixels,
                          errorBuilder: (_, __, ___) => fallback),
            )));
  }
}
