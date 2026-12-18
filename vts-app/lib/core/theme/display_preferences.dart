import 'dart:convert';

import 'package:flutter/material.dart';
import 'package:flutter_secure_storage/flutter_secure_storage.dart';

const informationLanguages = {
  'zh-CN': '简体中文',
  'zh-TW': '繁體中文',
  'en-US': 'English',
  'ja-JP': '日本語'
};

/// Device presentation only. Watchlists and the active account are never shared here.
class DisplayPreferences extends ChangeNotifier {
  DisplayPreferences({FlutterSecureStorage? storage})
      : _storage = storage ?? const FlutterSecureStorage();
  final FlutterSecureStorage _storage;
  static const _key = 'display.v1';
  ThemeMode _theme = ThemeMode.system;
  bool _detailed = true;
  String _language = 'zh-CN';
  String get language => _language;
  bool _disposed = false;
  int _revision = 0;
  Future<void> _pending = Future.value();
  ThemeMode get theme => _theme;
  bool get detailed => _detailed;

  Future<void> restore() async {
    final revision = _revision;
    try {
      final value = await _storage.read(key: _key);
      if (_disposed || revision != _revision || value == null) return;
      final data = jsonDecode(value);
      if (data is! Map) return;
      _theme =
          ThemeMode.values.where((m) => m.name == data['theme']).firstOrNull ??
              ThemeMode.system;
      _detailed = data['detailed'] != false;
      if (informationLanguages.containsKey(data['language'])) {
        _language = data['language'] as String;
      }
      notifyListeners();
    } catch (_) {
      /* Use system appearance when the OS storage is unavailable. */
    }
  }

  Future<bool> change({ThemeMode? theme, bool? detailed, String? language}) {
    if (language != null && !informationLanguages.containsKey(language)) {
      return Future.value(false);
    }
    _language = language ?? _language;
    _theme = theme ?? _theme;
    _detailed = detailed ?? _detailed;
    _revision++;
    notifyListeners();
    final value = jsonEncode(
        {'theme': _theme.name, 'detailed': _detailed, 'language': _language});
    final request =
        _pending.then((_) => _storage.write(key: _key, value: value));
    _pending = request.catchError((_) {});
    return request.then((_) => true, onError: (_) => false);
  }

  @override
  void dispose() {
    _disposed = true;
    super.dispose();
  }
}

class DisplayScope extends InheritedNotifier<DisplayPreferences> {
  const DisplayScope(
      {required DisplayPreferences preferences,
      required super.child,
      super.key})
      : super(notifier: preferences);
  static DisplayPreferences? of(BuildContext context) =>
      context.dependOnInheritedWidgetOfExactType<DisplayScope>()?.notifier;
  static Future<void> update(BuildContext context,
      {ThemeMode? theme, bool? detailed, String? language}) async {
    final preferences = of(context);
    if (preferences == null) return;
    final saved = await preferences.change(
        theme: theme, detailed: detailed, language: language);
    if (!saved && context.mounted) {
      ScaffoldMessenger.of(context)
          .showSnackBar(const SnackBar(content: Text('本次设置已生效，未能保存到设备')));
    }
  }
}

class AppearanceSettings extends StatelessWidget {
  const AppearanceSettings({super.key});
  @override
  Widget build(BuildContext context) {
    final options = DisplayScope.of(context);
    const names = {
      ThemeMode.system: '跟随系统',
      ThemeMode.light: '浅色',
      ThemeMode.dark: '深色'
    };
    return Column(children: [
      ListTile(
          leading: const Icon(Icons.contrast_outlined),
          title: const Text('选择主题'),
          trailing: Text(names[options?.theme ?? ThemeMode.system]!),
          onTap: () async {
            final mode = await showModalBottomSheet<ThemeMode>(
                context: context,
                showDragHandle: true,
                useSafeArea: true,
                builder: (ctx) => SafeArea(
                        child:
                            Column(mainAxisSize: MainAxisSize.min, children: [
                      for (final entry in names.entries)
                        ListTile(
                            title: Text(entry.value),
                            leading: Icon(switch (entry.key) {
                              ThemeMode.system =>
                                Icons.brightness_auto_outlined,
                              ThemeMode.light => Icons.light_mode_outlined,
                              ThemeMode.dark => Icons.dark_mode_outlined
                            }),
                            trailing: entry.key == options?.theme
                                ? Icon(Icons.check,
                                    color:
                                        Theme.of(context).colorScheme.primary)
                                : null,
                            onTap: () => Navigator.pop(ctx, entry.key))
                    ])));
            if (context.mounted && mode != null) {
              await DisplayScope.update(context, theme: mode);
            }
          }),
      const Divider(indent: 56),
      SwitchListTile(
          secondary: const Icon(Icons.view_list_outlined),
          title: const Text('详细行情'),
          subtitle: const Text('显示报价时间、点差和高低价'),
          value: options?.detailed ?? true,
          onChanged: (value) => DisplayScope.update(context, detailed: value))
    ]);
  }
}
