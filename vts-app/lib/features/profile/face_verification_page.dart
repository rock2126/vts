import 'dart:async';

import 'package:app_links/app_links.dart';
import 'package:flutter/material.dart';
import 'package:url_launcher/url_launcher.dart';

import '../../core/network/vts_api_client.dart';

class FaceVerificationPage extends StatefulWidget {
  const FaceVerificationPage(
      {required this.api, required this.name, required this.idCard, super.key});

  final VtsApiClient api;
  final String name;
  final String idCard;

  @override
  State<FaceVerificationPage> createState() => _FaceVerificationPageState();
}

class _FaceVerificationPageState extends State<FaceVerificationPage> {
  var _busy = false;
  String? _message;
  StreamSubscription<Uri>? _deepLinkSubscription;

  @override
  void initState() {
    super.initState();
    final links = AppLinks();
    _deepLinkSubscription = links.uriLinkStream.listen(_handleDeepLink);
    links.getInitialLink().then((uri) {
      if (uri != null) _handleDeepLink(uri);
    });
  }

  void _handleDeepLink(Uri uri) {
    if (uri.scheme != 'vtsapp' || uri.host != 'kyc-result') return;
    final token =
        uri.queryParameters['BizToken'] ?? uri.queryParameters['bizToken'];
    if (token == null || token.isEmpty || !mounted) return;
    _updateResult(token);
  }

  Future<void> _updateResult(String token) async {
    setState(() {
      _busy = true;
      _message = null;
    });
    try {
      await widget.api.postJson(
          '/api/trade-crm/crmClient/face/updateFaceResult',
          {'bizToken': token});
      if (mounted) setState(() => _message = '人脸核身结果已提交，等待系统更新状态');
    } catch (error) {
      if (mounted) setState(() => _message = '$error');
    } finally {
      if (mounted) setState(() => _busy = false);
    }
  }

  @override
  void dispose() {
    _deepLinkSubscription?.cancel();
    super.dispose();
  }

  Future<void> _start() async {
    setState(() {
      _busy = true;
      _message = null;
    });
    try {
      final data = await widget.api
          .postJson('/api/trade-crm/crmClient/face/getFaceAuthUrl', {
        'idCard': widget.idCard,
        'name': widget.name,
        'redirectUrl': 'vtsapp://kyc-result'
      });
      final raw = data['url'] ?? data['Url'];
      final url = raw is String ? Uri.tryParse(raw) : null;
      if (url == null ||
          url.scheme != 'https' ||
          !await launchUrl(url, mode: LaunchMode.externalApplication)) {
        throw const FormatException('无法打开核身地址');
      }
    } catch (error) {
      if (mounted) setState(() => _message = '$error');
    } finally {
      if (mounted) setState(() => _busy = false);
    }
  }

  @override
  Widget build(BuildContext context) => Scaffold(
        appBar: AppBar(title: const Text('人脸核身')),
        body: ListView(padding: const EdgeInsets.all(24), children: [
          const Card(
              child: Padding(
                  padding: EdgeInsets.all(16),
                  child:
                      Text('请在光线充足环境中完成核身。核身服务会跳转到安全的第三方页面，完成后返回 BayGold。'))),
          if (_message != null)
            Padding(
                padding: const EdgeInsets.only(top: 16),
                child: Text(_message!)),
          const SizedBox(height: 16),
          FilledButton(
              onPressed: _busy ? null : _start,
              child: _busy
                  ? const CircularProgressIndicator()
                  : const Text('开始人脸核身')),
        ]),
      );
}
