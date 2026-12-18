import 'dart:async';
import 'dart:convert';

import 'package:crypto/crypto.dart';
import 'package:flutter_secure_storage/flutter_secure_storage.dart';

import 'chart_assets.dart';
import 'chart_history.dart';

typedef RecentChart = ({String instrument, String interval});

/// The static origin lives for one account. It serves bundled assets only.
/// Saved UI state is scoped to tenant, user, account, contract and symbol.
class ChartWorkspace {
  ChartWorkspace(this.scope, {FlutterSecureStorage? storage})
      : _storage = storage ?? const FlutterSecureStorage();
  final String scope;
  final FlutterSecureStorage _storage;
  Future<ChartAssets>? _assets;
  Future<void> _pending = Future.value();
  bool _closed = false;
  static const maxLayout = 512 * 1024;
  Future<ChartAssets> assets() async {
    if (_closed) throw StateError('行情已关闭');
    try {
      return await (_assets ??= ChartAssets.open());
    } catch (_) {
      _assets = null;
      rethrow;
    }
  }

  String _key(String key) =>
      'chart.v1.${sha256.convert(utf8.encode('$scope/$key'))}';
  Future<({String? interval, Map? layout, bool? dark})> read(String key) async {
    await _pending;
    try {
      final raw = await _storage.read(key: _key(key));
      if (raw != null && raw.length <= maxLayout) {
        final data = jsonDecode(raw);
        if (data is Map &&
            periods.containsKey(data['interval']) &&
            data['layout'] is Map) {
          return (
            interval: data['interval'] as String,
            dark: data['dark'] as bool?,
            layout: data['layout'] as Map
          );
        }
      }
    } catch (_) {
      /* Corrupt or unavailable state must not block chart startup. */
    }
    return (interval: null, layout: null, dark: null);
  }

  static bool _validInstrument(Object? value) =>
      value is String &&
      value.length <= 256 &&
      value.indexOf('/') > 0 &&
      !value.endsWith('/');

  Future<RecentChart?> recent() async {
    await _pending;
    try {
      final raw = await _storage.read(key: _key('recent'));
      if (raw == null || raw.length > 2048) return null;
      final data = jsonDecode(raw);
      if (data is Map &&
          _validInstrument(data['instrument']) &&
          periods.containsKey(data['interval'])) {
        return (
          instrument: data['instrument'] as String,
          interval: data['interval'] as String
        );
      }
    } catch (_) {
      // An unreadable preference must not block the default chart.
    }
    return null;
  }

  Future<bool> remember(String instrument, String interval) {
    if (_closed ||
        !_validInstrument(instrument) ||
        !periods.containsKey(interval)) {
      return Future.value(false);
    }
    return _write(
        'recent', jsonEncode({'instrument': instrument, 'interval': interval}));
  }

  Future<bool> save(String key, String interval, Map layout,
      {required bool dark}) {
    if (_closed || !periods.containsKey(interval)) return Future.value(false);
    final value =
        jsonEncode({'interval': interval, 'layout': layout, 'dark': dark});
    if (value.length > maxLayout) return Future.value(false);
    return _write(key, value);
  }

  Future<bool> _write(String key, String value) {
    final current =
        _pending.then((_) => _storage.write(key: _key(key), value: value));
    _pending = current.catchError((_) {});
    return current.then((_) => true, onError: (_) => false);
  }

  void dispose() {
    _closed = true;
    _assets?.then((assets) => assets.close()).catchError((_) {});
    _assets = null;
  }
}

/// Start the initial authenticated history request before the page's JS
/// libraries finish loading. Only this chart's first, matching page may reuse it.
class ChartFirstPage {
  ChartFirstPage(ChartHistory history, this.interval, {DateTime? now})
      : symbol = history.symbol,
        started = now ?? DateTime.now() {
    result = _load(history);
  }
  final DateTime started;
  final String interval, symbol;
  bool _used = false;
  late final Future<Map<String, dynamic>?> result;

  Future<Map<String, dynamic>?> _load(ChartHistory history) async {
    try {
      return await history.load({
        'first': true,
        'klineType': periods[interval],
        'klineTime': started.millisecondsSinceEpoch
      });
    } catch (_) {
      return null;
    }
  }

  Future<Map<String, dynamic>?> consume(Map params, {DateTime? at}) async {
    if (_used ||
        params['symbol'] != symbol ||
        params['first'] != true ||
        params['klineType'] != periods[interval] ||
        params['klineTime'] is! int ||
        (params['klineTime'] as int) < started.millisecondsSinceEpoch - 60000) {
      return null;
    }
    _used = true;
    final value = await result;
    final age = (at ?? DateTime.now()).difference(started);
    if (age.isNegative || age >= const Duration(seconds: 15)) return null;
    return value;
  }
}
