import 'package:flutter/material.dart';

extension TradingColors on BuildContext {
  ColorScheme get palette => Theme.of(this).colorScheme;
  bool get dark => palette.brightness == Brightness.dark;
  Color get ink => palette.onSurface;
  Color get muted => palette.onSurfaceVariant;
  Color get gain => dark ? const Color(0xff58adff) : const Color(0xff1568c5);
  Color get loss => dark ? const Color(0xffff737c) : const Color(0xffc32e3b);
  Color get panel => palette.surface;
  Color get strip => palette.surfaceContainerLow;
  Color get line => palette.outlineVariant;
}

class AppTheme {
  static const blue = Color(0xff146ec9);
  static const gold = Color(0xffb8860b);
  static const goldDark = Color(0xffd4af37);
  static const figures = TextStyle(
      fontFeatures: [FontFeature.tabularFigures()],
      fontWeight: FontWeight.w600);
  static final light = _build(Brightness.light);
  static final dark = _build(Brightness.dark);

  static ThemeData _build(Brightness brightness) {
    final night = brightness == Brightness.dark;
    final primary = night ? goldDark : gold;
    final ink = night ? const Color(0xffedf2f8) : const Color(0xff141c26);
    final muted = night ? const Color(0xffa4afbd) : const Color(0xff5d6977);
    final panel = night ? const Color(0xff11161d) : Colors.white;
    final strip = night ? const Color(0xff1b222b) : const Color(0xfff2f5f8);
    final line = night ? const Color(0xff2a323c) : const Color(0xffe3e8ee);
    final accent = night ? const Color(0xff3b2f10) : const Color(0xfffff4d1);
    final scheme = ColorScheme.fromSeed(seedColor: gold, brightness: brightness)
        .copyWith(
            primary: primary,
            onPrimary: night ? const Color(0xff231802) : Colors.white,
            surface: panel,
            onSurface: ink,
            onSurfaceVariant: muted,
            surfaceContainerLow: strip,
            surfaceContainer: strip,
            surfaceContainerHigh: strip,
            surfaceContainerHighest: strip,
            outlineVariant: line,
            primaryContainer: accent,
            onPrimaryContainer: primary,
            secondaryContainer: accent,
            onSecondaryContainer: ink);
    final theme = ThemeData(
        useMaterial3: true, brightness: brightness, colorScheme: scheme);
    final shape =
        RoundedRectangleBorder(borderRadius: BorderRadius.circular(6));
    return theme.copyWith(
        scaffoldBackgroundColor:
            night ? const Color(0xff090d12) : const Color(0xfff4f6f9),
        appBarTheme: theme.appBarTheme.copyWith(
            backgroundColor: panel,
            foregroundColor: ink,
            centerTitle: false,
            scrolledUnderElevation: 0,
            surfaceTintColor: Colors.transparent,
            titleTextStyle: TextStyle(
                fontSize: 20, fontWeight: FontWeight.w600, color: ink)),
        filledButtonTheme: FilledButtonThemeData(
            style: FilledButton.styleFrom(
                minimumSize: const Size(64, 46), shape: shape)),
        outlinedButtonTheme: OutlinedButtonThemeData(
            style: OutlinedButton.styleFrom(
                minimumSize: const Size(64, 46), shape: shape)),
        bottomSheetTheme: theme.bottomSheetTheme.copyWith(
            backgroundColor: panel, surfaceTintColor: Colors.transparent),
        inputDecorationTheme: theme.inputDecorationTheme.copyWith(
            filled: true,
            fillColor: strip,
            border: OutlineInputBorder(
                borderRadius: BorderRadius.circular(7),
                borderSide: BorderSide.none),
            focusedBorder: OutlineInputBorder(
                borderRadius: BorderRadius.circular(7),
                borderSide: BorderSide(color: primary))),
        cardTheme: theme.cardTheme.copyWith(
            margin: EdgeInsets.zero, elevation: 0, color: panel, shape: shape),
        dividerTheme: DividerThemeData(color: line, space: 1, thickness: 1),
        tabBarTheme: theme.tabBarTheme.copyWith(
            labelColor: primary,
            unselectedLabelColor: muted,
            indicatorColor: primary,
            dividerColor: line));
  }
}

class Brand extends StatelessWidget {
  const Brand({super.key});
  @override
  Widget build(BuildContext context) =>
      Row(mainAxisSize: MainAxisSize.min, children: [
        Image.asset('assets/baygold.png',
            width: 38, height: 38, excludeFromSemantics: true),
        const SizedBox(width: 10),
        Text('BayGold',
            style: TextStyle(
                fontSize: 26,
                fontWeight: FontWeight.w800,
                letterSpacing: -0.8,
                color: context.ink))
      ]);
}

class MenuGroup extends StatelessWidget {
  const MenuGroup(this.title, this.items, {super.key});
  final String title;
  final List<Widget> items;
  @override
  Widget build(BuildContext context) =>
      Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
        Padding(
            padding: const EdgeInsets.fromLTRB(4, 20, 0, 9),
            child: Text(title,
                style: TextStyle(
                    color: context.muted,
                    fontWeight: FontWeight.w600,
                    fontSize: 13))),
        Card(
            clipBehavior: Clip.antiAlias,
            child: Column(children: [
              for (final (i, item) in items.indexed) ...[
                if (i > 0) const Divider(indent: 54),
                item
              ]
            ]))
      ]);
}

class MenuLink extends StatelessWidget {
  const MenuLink(this.icon, this.title, this.onTap, {this.detail, super.key});
  final IconData icon;
  final String title;
  final VoidCallback? onTap;
  final String? detail;
  @override
  Widget build(BuildContext context) => ListTile(
      enabled: onTap != null,
      leading: Icon(icon, size: 21),
      title: Text(title,
          style: const TextStyle(fontSize: 15, fontWeight: FontWeight.w500)),
      trailing: Row(mainAxisSize: MainAxisSize.min, children: [
        if (detail != null)
          Text(detail!, style: TextStyle(fontSize: 12, color: context.muted)),
        const Icon(Icons.chevron_right, size: 19)
      ]),
      onTap: onTap);
}
