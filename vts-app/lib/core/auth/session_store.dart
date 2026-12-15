import 'dart:convert';

import 'package:flutter_secure_storage/flutter_secure_storage.dart';

class VtsSession {
  const VtsSession(
      {required this.accessToken,
      this.refreshToken,
      this.tokenType = 'Bearer',
      this.userId,
      this.expiresAt});

  factory VtsSession.fromJson(Map<String, dynamic> json) => VtsSession(
        accessToken: '${json['access_token'] ?? ''}',
        refreshToken: json['refresh_token'] as String?,
        tokenType: '${json['token_type'] ?? 'Bearer'}',
        userId: json['user_id']?.toString(),
        expiresAt: json['expires_at'] is num
            ? (json['expires_at'] as num).toInt()
            : int.tryParse('${json['expires_at'] ?? ''}'),
      );

  final String accessToken;
  final String? refreshToken;
  final String tokenType;
  final String? userId;
  final int? expiresAt;

  Map<String, dynamic> toJson() => {
        'access_token': accessToken,
        if (refreshToken != null) 'refresh_token': refreshToken,
        'token_type': tokenType,
        if (userId != null) 'user_id': userId,
        if (expiresAt != null) 'expires_at': expiresAt,
      };
}

class SessionStore {
  SessionStore({FlutterSecureStorage? storage})
      : _storage = storage ?? const FlutterSecureStorage();

  static const _key = 'vts.session.v1';
  final FlutterSecureStorage _storage;

  Future<VtsSession?> read() async {
    final raw = await _storage.read(key: _key);
    if (raw == null || raw.isEmpty) return null;
    try {
      return VtsSession.fromJson(jsonDecode(raw) as Map<String, dynamic>);
    } catch (_) {
      await clear();
      return null;
    }
  }

  Future<void> write(VtsSession session) =>
      _storage.write(key: _key, value: jsonEncode(session.toJson()));
  Future<void> clear() => _storage.delete(key: _key);
}
