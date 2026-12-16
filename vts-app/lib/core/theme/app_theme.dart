import 'package:flutter/material.dart';

class AppTheme {
  static ThemeData get light => ThemeData(
        colorScheme: ColorScheme.fromSeed(seedColor: const Color(0xffb8860b)),
        useMaterial3: true,
        scaffoldBackgroundColor: const Color(0xfff2f6f5),
        inputDecorationTheme:
            const InputDecorationTheme(border: OutlineInputBorder()),
        cardTheme: ThemeData().cardTheme.copyWith(margin: EdgeInsets.zero),
      );
}
