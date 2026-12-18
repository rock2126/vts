import 'dart:async';
import 'dart:convert';

import 'package:file_picker/file_picker.dart';
import 'package:http/http.dart' as http;

class VtsApiException implements Exception {
  const VtsApiException(this.message,
      {this.statusCode, this.connectionFailure = false});

  final String message;
  final int? statusCode;
  final bool connectionFailure;

  // Only opt-in read paths may use this schedule. Authentication errors,
  // invalid content and business rejections need a user or server action.
  bool get temporary =>
      connectionFailure || const {408, 500, 502, 503, 504}.contains(statusCode);
  Duration? delayForRead(int attempt) {
    const delays = [2, 5, 12];
    if (!temporary || attempt < 0 || attempt >= delays.length) return null;
    return Duration(seconds: delays[attempt]);
  }

  @override
  String toString() => message;
}

class VtsApiClient {
  VtsApiClient(
      {http.Client? client, this.timeout = const Duration(seconds: 25)})
      : _client = client ?? http.Client();

  final http.Client _client;
  final Duration timeout;
  String origin = const String.fromEnvironment(
    'VTS_ORIGIN',
    defaultValue: 'https://client.vts.io',
  );
  static const tenantId =
      String.fromEnvironment('VTS_TENANT_ID', defaultValue: '000000');
  String locale = 'zh-CN';
  String? clientId;
  String? clientSecret;
  String? websocketUrl;
  String? accessToken;
  String? tokenType;

  Future<Map<String, dynamic>> postForm(Uri uri, Map<String, String> fields,
      String clientId, String clientSecret) async {
    final credentials = base64Encode(utf8.encode('$clientId:$clientSecret'));
    try {
      final response = await _client
          .post(
            uri,
            headers: {
              'Accept': 'application/json',
              'Tenant-Id': tenantId,
              'Authorization': 'Basic $credentials',
              'Content-Type': 'application/x-www-form-urlencoded',
            },
            body: fields,
          )
          .timeout(timeout);
      dynamic decoded;
      try {
        decoded = response.body.isEmpty
            ? <String, dynamic>{}
            : jsonDecode(response.body);
      } catch (_) {
        throw VtsApiException('服务器返回了无效数据', statusCode: response.statusCode);
      }
      if (response.statusCode < 200 ||
          response.statusCode >= 300 ||
          decoded is! Map) {
        throw VtsApiException(
          '${decoded is Map ? decoded['error_description'] ?? decoded['msg'] ?? '登录失败' : '登录失败'} (${response.statusCode})',
          statusCode: response.statusCode,
        );
      }
      return Map<String, dynamic>.from(decoded);
    } on TimeoutException {
      throw const VtsApiException('登录请求超时，请稍后重试');
    } on VtsApiException {
      rethrow;
    } catch (_) {
      throw const VtsApiException('网络连接失败，请检查网络后重试');
    }
  }

  Future<Map<String, dynamic>> postJson(String path, Map<String, dynamic> body,
      {bool authorized = true,
      Map<String, dynamic>? query,
      bool requireSuccess = false}) async {
    final uri = Uri.parse(origin).resolve(path).replace(
        queryParameters: query?.map((key, value) => MapEntry(key, '$value')));
    final headers = <String, String>{
      'Accept': 'application/json',
      'Tenant-Id': tenantId,
      'Content-Type': 'application/json',
      'Language': locale,
      if (clientId != null && clientSecret != null)
        'Authorization':
            'Basic ${base64Encode(utf8.encode('$clientId:$clientSecret'))}',
      if (authorized && accessToken != null)
        'Blade-Auth': '${tokenType ?? 'Bearer'} $accessToken',
    };
    try {
      final response = await _client
          .post(uri, headers: headers, body: jsonEncode(body))
          .timeout(timeout);
      return _decode(response, requireSuccess: requireSuccess);
    } on TimeoutException {
      throw const VtsApiException('请求超时，请稍后重试');
    } on VtsApiException {
      rethrow;
    } catch (_) {
      throw const VtsApiException('网络连接失败，请检查网络后重试');
    }
  }

  Future<Map<String, dynamic>> uploadDocument() async {
    final picked = await FilePicker.platform
        .pickFiles(type: FileType.image, withData: false);
    if (picked == null || picked.files.isEmpty) {
      throw const VtsApiException('未选择证件图片');
    }
    final path = picked.files.single.path;
    if (path == null || path.isEmpty) throw const VtsApiException('未选择证件图片');
    final uri =
        Uri.parse(origin).resolve('/api/blade-resource/oss/endpoint/put-file');
    final request = http.MultipartRequest('POST', uri)
      ..headers.addAll({
        'Accept': 'application/json',
        'Tenant-Id': tenantId,
        'Language': locale,
        if (clientId != null && clientSecret != null)
          'Authorization':
              'Basic ${base64Encode(utf8.encode('$clientId:$clientSecret'))}',
        if (accessToken != null)
          'Blade-Auth': '${tokenType ?? 'Bearer'} $accessToken',
      })
      ..files.add(await http.MultipartFile.fromPath('file', path,
          filename: picked.files.single.name));
    try {
      final response = await _client.send(request).timeout(timeout);
      final body = await response.stream.bytesToString();
      final decoded = body.isEmpty ? <String, dynamic>{} : jsonDecode(body);
      if (response.statusCode < 200 ||
          response.statusCode >= 300 ||
          decoded is! Map) {
        throw VtsApiException('上传失败 (${response.statusCode})',
            statusCode: response.statusCode);
      }
      final data = decoded['data'];
      if (data is! Map) throw const VtsApiException('上传响应格式错误');
      return Map<String, dynamic>.from(data);
    } on TimeoutException {
      throw const VtsApiException('上传超时，请稍后重试');
    } on VtsApiException {
      rethrow;
    } catch (_) {
      throw const VtsApiException('上传失败，请检查网络后重试');
    }
  }

  Future<Map<String, dynamic>> getRawJson(String path,
      {bool authorized = false}) async {
    final uri = Uri.parse(origin).resolve(path);
    final headers = <String, String>{
      'Accept': 'application/json',
      'Tenant-Id': tenantId,
      'Language': locale,
      if (clientId != null && clientSecret != null)
        'Authorization':
            'Basic ${base64Encode(utf8.encode('$clientId:$clientSecret'))}',
      if (authorized && accessToken != null)
        'Blade-Auth': '${tokenType ?? 'Bearer'} $accessToken',
    };
    try {
      final response =
          await _client.get(uri, headers: headers).timeout(timeout);
      dynamic decoded;
      try {
        decoded = response.body.isEmpty
            ? <String, dynamic>{}
            : jsonDecode(response.body);
      } catch (_) {
        throw VtsApiException('服务器返回了无效数据', statusCode: response.statusCode);
      }
      if (response.statusCode < 200 ||
          response.statusCode >= 300 ||
          decoded is! Map) {
        throw VtsApiException('配置请求失败 (${response.statusCode})',
            statusCode: response.statusCode);
      }
      return Map<String, dynamic>.from(decoded);
    } on TimeoutException {
      throw const VtsApiException('请求超时，请稍后重试');
    } on VtsApiException {
      rethrow;
    } catch (_) {
      throw const VtsApiException('网络连接失败，请检查网络后重试');
    }
  }

  Future<Map<String, dynamic>> getJson(
    String path, {
    Map<String, dynamic>? query,
    bool authorized = true,
  }) async {
    final uri = Uri.parse(origin).resolve(path).replace(
          queryParameters: Map<String, String>.fromEntries(
            (query?.entries ?? const <MapEntry<String, dynamic>>[])
                .where((entry) =>
                    entry.value != null && '${entry.value}'.isNotEmpty)
                .map((entry) => MapEntry(entry.key, '${entry.value}')),
          ),
        );
    final headers = <String, String>{
      'Accept': 'application/json',
      'Tenant-Id': tenantId,
      'Language': locale,
      if (clientId != null && clientSecret != null)
        'Authorization':
            'Basic ${base64Encode(utf8.encode('$clientId:$clientSecret'))}',
      if (authorized && accessToken != null)
        'Blade-Auth': '${tokenType ?? 'Bearer'} $accessToken',
    };
    try {
      final response =
          await _client.get(uri, headers: headers).timeout(timeout);
      return _decode(response);
    } on TimeoutException {
      throw const VtsApiException('请求超时，请稍后重试', connectionFailure: true);
    } on VtsApiException {
      rethrow;
    } catch (_) {
      throw const VtsApiException('网络连接失败，请检查网络后重试', connectionFailure: true);
    }
  }

  Map<String, dynamic> _decode(http.Response response,
      {bool requireSuccess = false}) {
    dynamic decoded;
    try {
      decoded = response.body.isEmpty
          ? <String, dynamic>{}
          : jsonDecode(response.body);
    } catch (_) {
      throw VtsApiException('服务器返回了无效数据', statusCode: response.statusCode);
    }
    if (response.statusCode < 200 || response.statusCode >= 300) {
      throw VtsApiException(
        '${decoded is Map ? decoded['msg'] ?? '请求失败' : '请求失败'} (${response.statusCode})',
        statusCode: response.statusCode,
      );
    }
    if (decoded is! Map<String, dynamic>) {
      throw VtsApiException('服务器返回格式错误', statusCode: response.statusCode);
    }
    if (decoded['success'] == false || decoded['error'] != null) {
      throw VtsApiException('${decoded['msg'] ?? decoded['error'] ?? '请求失败'}');
    }
    if (requireSuccess &&
        (decoded['success'] != true || decoded['data'] == false)) {
      throw const VtsApiException('操作结果未确认');
    }
    final data = decoded['data'];
    return data is Map<String, dynamic>
        ? data
        : <String, dynamic>{'value': data};
  }

  void close() => _client.close();
}
