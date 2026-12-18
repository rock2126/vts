import 'dart:convert';
import 'dart:math' as math;

import 'package:timezone/data/latest.dart' as zones;
import 'package:timezone/timezone.dart' as tz;

const _week = [
  'MONDAY',
  'TUESDAY',
  'WEDNESDAY',
  'THURSDAY',
  'FRIDAY',
  'SATURDAY',
  'SUNDAY'
];
const _minute = Duration.millisecondsPerMinute;

String clockText(DateTime time, {bool seconds = false}) {
  String pad(int value) => value.toString().padLeft(2, '0');
  return '${pad(time.hour)}:${pad(time.minute)}${seconds ? ':${pad(time.second)}' : ''}';
}

String localStamp(DateTime utc, {bool seconds = false}) {
  final time = utc.toLocal();
  return '${time.month}月${time.day}日 ${clockText(time, seconds: seconds)}';
}

enum SessionState { open, closed, holiday, unknown }

class SessionStatus {
  const SessionStatus(this.state, {this.nextOpen});
  final SessionState state;
  final DateTime? nextOpen;
  bool get closed =>
      state == SessionState.closed || state == SessionState.holiday;
  bool get canTrade => state == SessionState.open;
  String get label => switch (state) {
        SessionState.closed => '休市',
        SessionState.holiday => '假期休市',
        SessionState.open => '交易时段',
        SessionState.unknown => '时段待确认',
      };
  String get description =>
      nextOpen == null ? label : '$label · 预计 ${localStamp(nextOpen!)} 开市（本地）';
}

/// VTS sends the raw weekday map as JSON. The web client also normalizes
/// it to a weekday array. Both represent minutes on the contract's clock.
class ContractHours {
  ContractHours._(this.zone, this.days);
  final tz.Location zone;
  // Start is inclusive and end is exclusive, even for legacy schedules.
  final Map<int, List<(int, int)>> days;
  static bool _initialized = false;

  static ContractHours? parse(Object? value) {
    try {
      if (value is String) value = jsonDecode(value);
      final raw = <String, Map>{};
      if (value is Map) {
        for (final e in value.entries) {
          if (e.value is Map) raw[e.key.toString().toUpperCase()] = e.value;
        }
      } else if (value is List) {
        for (final day in value.whereType<Map>()) {
          raw['${day['weekDay']}'.toUpperCase()] = day;
        }
      }
      if (raw.isEmpty) return null;
      final name = raw['MONDAY']?['timeZone']?.toString().trim() ?? '';
      if (!_initialized) {
        zones.initializeTimeZones();
        _initialized = true;
      }
      final zone = tz.getLocation(name.isEmpty ? 'Asia/Shanghai' : name);
      final days = <int, List<(int, int)>>{};
      for (final (index, day) in _week.indexed) {
        final item = raw[day];
        if (item == null) continue;
        final independent =
            const {1, true, 'true', '1'}.contains(item['isAlone']);
        final ranges = item[independent ? 'trade' : 'price'];
        if (ranges is! List) return null;
        final slots = <(int, int)>[];
        for (int i = 0; i < ranges.length; i++) {
          final r = ranges[i];
          final start = int.tryParse('${r is Map ? r['start'] : r}');
          if (r is! Map && i + 1 >= ranges.length) return null;
          final end = int.tryParse('${r is Map ? r['end'] : ranges[++i]}');
          if (start == null ||
              end == null ||
              start < 0 ||
              start >= 1440 ||
              end < start ||
              end > 1440) {
            return null;
          }
          final until = math.min(1440, end + (name.isEmpty ? 1 : 0));
          if (start < until) slots.add((start, until));
        }
        days[index + 1] = slots..sort((a, b) => a.$1.compareTo(b.$1));
      }
      return days.isEmpty ? null : ContractHours._(zone, days);
    } catch (_) {
      // An unknown zone or malformed schedule is never evidence of a closure.
      return null;
    }
  }

  bool isOpen(DateTime now) {
    final time = tz.TZDateTime.from(now, zone);
    final m = time.hour * 60 + time.minute;
    return days[time.weekday]?.any((r) => m >= r.$1 && m < r.$2) ?? false;
  }

  /// Walk constant-offset pieces of local days. DST may skip or repeat a
  /// session, so adding 24 hours to a local date would be incorrect.
  DateTime? nextOpen(DateTime now) {
    if (isOpen(now)) return null;
    var cursor = (now.millisecondsSinceEpoch ~/ _minute + 1) * _minute;
    final stop = cursor + 8 * Duration.millisecondsPerDay;
    while (cursor < stop) {
      final info = zone.lookupTimeZone(cursor);
      final local = DateTime.fromMillisecondsSinceEpoch(
          cursor + info.timeZone.offset,
          isUtc: true);
      final minute = local.hour * 60 + local.minute;
      final until = math.min(cursor + (1440 - minute) * _minute, info.end);
      for (final r in days[local.weekday] ?? const <(int, int)>[]) {
        if (r.$2 <= minute) continue;
        final candidate = cursor + math.max(0, r.$1 - minute) * _minute;
        if (candidate < until) {
          return DateTime.fromMillisecondsSinceEpoch(candidate, isUtc: true);
        }
      }
      cursor = until;
    }
    return null;
  }

  SessionStatus status(DateTime now, {required bool? holidayAllowed}) {
    // symbolIsHoliday returns *false* on a holiday.
    if (holidayAllowed == false) {
      return const SessionStatus(SessionState.holiday);
    }
    if (!isOpen(now)) {
      return SessionStatus(SessionState.closed, nextOpen: nextOpen(now));
    }
    return SessionStatus(
        holidayAllowed == true ? SessionState.open : SessionState.unknown);
  }
}
