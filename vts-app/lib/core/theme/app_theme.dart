import 'package:flutter/material.dart';

class AppTheme {
  static const blue = Color(0xff096bee);
  static const navy = Color(0xff14263d);
  static const muted = Color(0xff637286);
  static const canvas = Color(0xfff4f6f9);
  static const line = Color(0xffe7ebf0);
  static const figures = TextStyle(
      fontFeatures: [FontFeature.tabularFigures()],
      fontWeight: FontWeight.w600);
  static ThemeData get light {
    final theme = ThemeData(
        useMaterial3: true,
        colorScheme: ColorScheme.fromSeed(seedColor: navy).copyWith(
            primary: blue,
            onPrimary: Colors.white,
            surface: Colors.white,
            onSurface: navy,
            onSurfaceVariant: muted,
            outlineVariant: line,
            secondaryContainer: const Color(0xffe9eff7),
            onSecondaryContainer: navy));
    return theme.copyWith(
        scaffoldBackgroundColor: canvas,
        appBarTheme: theme.appBarTheme.copyWith(
            backgroundColor: Colors.white,
            foregroundColor: navy,
            centerTitle: false,
            scrolledUnderElevation: 0,
            titleTextStyle: const TextStyle(
                fontSize: 20, fontWeight: FontWeight.w700, color: navy)),
        filledButtonTheme: FilledButtonThemeData(
            style: FilledButton.styleFrom(
                minimumSize: const Size(64, 46),
                shape: RoundedRectangleBorder(
                    borderRadius: BorderRadius.circular(12)))),
        inputDecorationTheme: theme.inputDecorationTheme.copyWith(
            filled: true,
            fillColor: canvas,
            border: OutlineInputBorder(
                borderRadius: BorderRadius.circular(12),
                borderSide: BorderSide.none),
            focusedBorder: OutlineInputBorder(
                borderRadius: BorderRadius.circular(12),
                borderSide: const BorderSide(color: navy))),
        cardTheme: theme.cardTheme.copyWith(
            margin: EdgeInsets.zero,
            elevation: 0,
            color: Colors.white,
            shape: RoundedRectangleBorder(
                borderRadius: BorderRadius.circular(16))),
        dividerTheme:
            const DividerThemeData(color: line, space: 1, thickness: 1));
  }
}

class Brand extends StatelessWidget {
  const Brand({super.key});
  @override
  Widget build(BuildContext context) =>
      Row(mainAxisSize: MainAxisSize.min, children: [
        Container(
            width: 42,
            height: 42,
            decoration: BoxDecoration(
                color: AppTheme.blue, borderRadius: BorderRadius.circular(13)),
            child: const Icon(Icons.candlestick_chart_rounded,
                color: Colors.white, size: 28)),
        const SizedBox(width: 10),
        const Text('BayGold',
            style: TextStyle(
                fontSize: 26,
                fontWeight: FontWeight.w800,
                letterSpacing: -0.8,
                color: AppTheme.navy))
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
                style: const TextStyle(
                    color: AppTheme.muted,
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
          Text(detail!,
              style: const TextStyle(fontSize: 12, color: AppTheme.muted)),
        const Icon(Icons.chevron_right, size: 19)
      ]),
      onTap: onTap);
}
