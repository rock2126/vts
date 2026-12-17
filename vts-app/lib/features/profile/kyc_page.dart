import 'package:flutter/material.dart';

import '../../core/network/vts_api_client.dart';
import 'face_verification_page.dart';

class KycPage extends StatefulWidget {
  const KycPage({required this.api, super.key});

  final VtsApiClient api;

  @override
  State<KycPage> createState() => _KycPageState();
}

class _KycPageState extends State<KycPage> {
  final _firstName = TextEditingController();
  final _lastName = TextEditingController();
  final _id = TextEditingController();
  var _type = 'ID_CARD';
  var _country = 'CN';
  var _busy = false;
  var _advancedBusy = false;
  String? _file;
  String? _message;

  Future<void> _pickDocument() async {
    setState(() {
      _advancedBusy = true;
      _message = null;
    });
    try {
      final data = await widget.api.uploadDocument();
      final name = data['name']?.toString() ?? data['link']?.toString();
      if (name == null || name.isEmpty) {
        throw const FormatException('上传响应缺少文件地址');
      }
      if (mounted) setState(() => _file = name);
    } catch (error) {
      if (mounted) setState(() => _message = '$error');
    } finally {
      if (mounted) setState(() => _advancedBusy = false);
    }
  }

  Future<void> _submitAdvanced() async {
    if (_file == null) return;
    setState(() {
      _advancedBusy = true;
      _message = null;
    });
    try {
      await widget.api.postJson('/api/trade-crm/crmApi/user/seniorAuth', {},
          query: {'authImgsUrl': _file!});
      if (mounted) setState(() => _message = '高级认证资料已提交，请等待审核');
    } catch (error) {
      if (mounted) setState(() => _message = '$error');
    } finally {
      if (mounted) setState(() => _advancedBusy = false);
    }
  }

  Future<void> _submit() async {
    if (_firstName.text.trim().isEmpty ||
        _lastName.text.trim().isEmpty ||
        _id.text.trim().isEmpty) {
      setState(() => _message = '请完整填写身份信息');
      return;
    }
    setState(() {
      _busy = true;
      _message = null;
    });
    try {
      await widget.api.postJson('/api/trade-crm/crmApi/user/baseAuth', {
        'country': _country,
        'firstName': _firstName.text.trim(),
        'lastName': _lastName.text.trim(),
        'identificationType': _type,
        'identificationCode': _id.text.trim()
      });
      if (mounted) setState(() => _message = '基础资料已提交，请继续完成高级认证');
    } catch (error) {
      if (mounted) setState(() => _message = '$error');
    } finally {
      if (mounted) setState(() => _busy = false);
    }
  }

  @override
  void dispose() {
    _firstName.dispose();
    _lastName.dispose();
    _id.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) => Scaffold(
        appBar: AppBar(title: const Text('身份认证')),
        body: ListView(padding: const EdgeInsets.all(24), children: [
          Text('基础认证', style: Theme.of(context).textTheme.headlineSmall),
          const SizedBox(height: 16),
          TextField(
              controller: _firstName,
              decoration: const InputDecoration(labelText: '名')),
          const SizedBox(height: 12),
          TextField(
              controller: _lastName,
              decoration: const InputDecoration(labelText: '姓')),
          const SizedBox(height: 12),
          DropdownButtonFormField<String>(
              // Flutter 3.24 CI predates the initialValue parameter.
              // ignore: deprecated_member_use
              value: _country,
              decoration: const InputDecoration(labelText: '国家或地区'),
              items: const [
                DropdownMenuItem(value: 'CN', child: Text('中国')),
                DropdownMenuItem(value: 'SG', child: Text('新加坡')),
                DropdownMenuItem(value: 'HK', child: Text('中国香港'))
              ],
              onChanged: (value) {
                if (value != null) setState(() => _country = value);
              }),
          const SizedBox(height: 12),
          DropdownButtonFormField<String>(
              // Flutter 3.24 CI predates the initialValue parameter.
              // ignore: deprecated_member_use
              value: _type,
              decoration: const InputDecoration(labelText: '证件类型'),
              items: const [
                DropdownMenuItem(value: 'ID_CARD', child: Text('身份证')),
                DropdownMenuItem(value: 'PASSPORT', child: Text('护照'))
              ],
              onChanged: (value) {
                if (value != null) setState(() => _type = value);
              }),
          const SizedBox(height: 12),
          TextField(
              controller: _id,
              decoration: const InputDecoration(labelText: '证件号码')),
          const SizedBox(height: 24),
          Text('高级认证', style: Theme.of(context).textTheme.titleLarge),
          const SizedBox(height: 8),
          OutlinedButton.icon(
              onPressed: _advancedBusy ? null : _pickDocument,
              icon: const Icon(Icons.upload_file),
              label: Text(
                  _file == null ? '选择证件图片' : '已选择 ${_file!.split('/').last}')),
          FilledButton(
              onPressed:
                  _advancedBusy || _file == null ? null : _submitAdvanced,
              child: _advancedBusy
                  ? const CircularProgressIndicator()
                  : const Text('提交高级认证')),
          OutlinedButton.icon(
              onPressed: _busy
                  ? null
                  : () => Navigator.of(context).push(MaterialPageRoute(
                      builder: (_) => FaceVerificationPage(
                          api: widget.api,
                          name:
                              '${_lastName.text.trim()}${_firstName.text.trim()}',
                          idCard: _id.text.trim()))),
              icon: const Icon(Icons.face),
              label: const Text('开始人脸核身')),
          if (_message != null)
            Padding(
                padding: const EdgeInsets.only(top: 12),
                child: Text(_message!)),
          const SizedBox(height: 16),
          FilledButton(
              onPressed: _busy ? null : _submit,
              child: _busy
                  ? const CircularProgressIndicator()
                  : const Text('提交认证')),
        ]),
      );
}
