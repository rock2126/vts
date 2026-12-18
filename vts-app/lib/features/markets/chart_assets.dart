import 'dart:convert';
import 'dart:io';
import 'dart:math';
import 'package:flutter/services.dart';

// Serve only the bundled static files. The chart iframe needs a shared origin.
// No API credentials, quote data or account endpoints are exposed over HTTP.
class ChartAssets {
  ChartAssets._(this._server, this.entry);
  final HttpServer _server;
  final Uri entry;

  static Future<ChartAssets> open() async {
    final server = await HttpServer.bind(InternetAddress.loopbackIPv4, 0);
    final random = Random.secure();
    final key = base64UrlEncode(List.generate(24, (_) => random.nextInt(256)));
    final entry = Uri.parse('http://127.0.0.1:${server.port}/$key/index.html');
    server.listen((request) async {
      final response = request.response;
      try {
        final parts = request.uri.pathSegments;
        if (request.method != 'GET' ||
            parts.length < 2 ||
            parts.first != key ||
            parts.any((part) =>
                !RegExp(r'^[A-Za-z0-9_.-]+$').hasMatch(part) ||
                part == '..' ||
                part == '.')) {
          response.statusCode = 404;
          return;
        }
        final name = parts.skip(1).join('/');
        final data = await rootBundle.load('assets/chart/$name');
        final type = switch (name.split('.').last) {
          'js' || 'mjs' => 'text/javascript',
          'html' => 'text/html',
          'css' => 'text/css',
          'svg' => 'image/svg+xml',
          'png' => 'image/png',
          'woff2' => 'font/woff2',
          _ => 'application/octet-stream',
        };
        response.headers.set('Content-Type', type);
        response.headers
            .set('Cache-Control', 'private, max-age=86400, immutable');
        response.headers.set('X-Content-Type-Options', 'nosniff');
        response.headers.set('Referrer-Policy', 'no-referrer');
        response.headers.set('Content-Security-Policy',
            "default-src 'self' data: blob: 'unsafe-inline' 'unsafe-eval'; connect-src 'self'; object-src 'none'; base-uri 'self'");
        response.add(
            data.buffer.asUint8List(data.offsetInBytes, data.lengthInBytes));
      } catch (_) {
        response.statusCode = 404;
      } finally {
        await response.close();
      }
    });
    return ChartAssets._(server, entry);
  }

  Future<void> close() => _server.close(force: true);
}
