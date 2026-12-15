import 'package:flutter/material.dart';

import '../../core/network/vts_api_client.dart';
import '../../core/notifications/push_notification_service.dart';
import 'account_creation_page.dart';
import 'account_switch_page.dart';
import 'kyc_page.dart';
import 'notifications_page.dart';
import 'risk_disclosure_page.dart';
import 'security_page.dart';
import '../social/social_page.dart';
import '../social/social_repository.dart';
import 'support_page.dart';
import 'transfer_page.dart';

class ProfilePage extends StatelessWidget {
  const ProfilePage(
      {required this.api,
      required this.userId,
      required this.accountId,
      required this.onAccountSelected,
      required this.onSignedOut,
      required this.push,
      super.key});

  final VtsApiClient api;
  final String? userId;
  final ValueChanged<String> onAccountSelected;
  final String accountId;
  final Future<void> Function() onSignedOut;
  final PushNotificationService push;

  Future<void> _selectLanguage(BuildContext context) async {
    final selected = await showDialog<String>(
      context: context,
      builder: (context) => SimpleDialog(
        title: const Text('选择语言'),
        children: ['zh-CN', 'en-US', 'zh-TW', 'ja-JP']
            .map((value) => SimpleDialogOption(
                onPressed: () => Navigator.pop(context, value),
                child: Text(value)))
            .toList(),
      ),
    );
    if (selected != null) api.locale = selected;
  }

  Future<void> _signOut(BuildContext context) async {
    try {
      await onSignedOut();
    } catch (_) {
      if (context.mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          const SnackBar(content: Text('本地退出失败，请重试')),
        );
      }
    }
  }

  @override
  Widget build(BuildContext context) =>
      ListView(padding: const EdgeInsets.all(16), children: [
        ValueListenableBuilder<PushState>(
          valueListenable: push.state,
          builder: (context, state, _) => Card(
              child: ListTile(
            leading: const Icon(Icons.notifications_outlined),
            title: const Text('通知推送'),
            subtitle: Text(switch (state) {
              PushState.registered => '设备已注册',
              PushState.registering => '正在连接',
              PushState.denied => '未获得通知权限',
              PushState.failed => '连接失败，点击重试',
              PushState.idle => '未连接，点击开启',
            }),
            onTap: userId == null || state == PushState.registering
                ? null
                : () => push.start(userId!),
          )),
        ),
        const Card(
            child: ListTile(
                leading: Icon(Icons.person_outline),
                title: Text('个人资料'),
                subtitle: Text('账户信息、语言和安全设置'))),
        if (userId != null)
          Card(
              child: ListTile(
                  leading: const Icon(Icons.swap_horiz),
                  title: const Text('切换交易账户'),
                  subtitle: const Text('选择其他已拥有的交易账户'),
                  onTap: () => Navigator.of(context).push(MaterialPageRoute(
                      builder: (_) => AccountSwitchPage(
                          api: api,
                          userId: userId!,
                          onSelected: onAccountSelected))))),
        Card(
            child: ListTile(
                leading: const Icon(Icons.add_business),
                title: const Text('开立交易账户'),
                subtitle: const Text('真实账户或模拟账户'),
                onTap: () => Navigator.of(context).push(MaterialPageRoute(
                    builder: (_) => AccountCreationPage(api: api))))),
        if (userId != null)
          Card(
              child: ListTile(
                  leading: const Icon(Icons.compare_arrows),
                  title: const Text('账户划转'),
                  subtitle: const Text('在真实账户之间划转资金'),
                  onTap: () => Navigator.of(context).push(MaterialPageRoute(
                      builder: (_) =>
                          TransferPage(api: api, userId: userId!))))),
        Card(
            child: ListTile(
                leading: const Icon(Icons.security),
                title: const Text('账户安全'),
                subtitle: const Text('密码、联系方式和身份认证'),
                onTap: () => Navigator.of(context).push(MaterialPageRoute(
                    builder: (_) => SecurityPage(api: api))))),
        Card(
            child: ListTile(
                leading: const Icon(Icons.verified_user),
                title: const Text('身份认证'),
                subtitle: const Text('提交基础身份资料'),
                onTap: () => Navigator.of(context).push(
                    MaterialPageRoute(builder: (_) => KycPage(api: api))))),
        Card(
            child: ListTile(
                leading: const Icon(Icons.policy_outlined),
                title: const Text('风险披露与适当性'),
                subtitle: const Text('了解 CFD 杠杆风险后再交易'),
                onTap: () => Navigator.of(context).push(MaterialPageRoute(
                    builder: (_) => const RiskDisclosurePage())))),
        Card(
            child: ListTile(
                leading: const Icon(Icons.support_agent),
                title: const Text('在线客服'),
                subtitle: const Text('咨询、历史会话和人工服务'),
                onTap: () => Navigator.of(context).push(
                    MaterialPageRoute(builder: (_) => SupportPage(api: api))))),
        Card(
            child: ListTile(
                leading: const Icon(Icons.people_alt_outlined),
                title: const Text('跟单交易'),
                subtitle: const Text('发现带单人和管理跟单'),
                onTap: () => Navigator.of(context).push(MaterialPageRoute(
                    builder: (_) => SocialPage(
                        repository: SocialRepository(api),
                        accountId: accountId))))),
        Card(
            child: ListTile(
                leading: const Icon(Icons.notifications_none),
                title: const Text('通知消息'),
                subtitle: const Text('公告、订单和账户提醒'),
                onTap: () => Navigator.of(context).push(MaterialPageRoute(
                    builder: (_) => NotificationsPage(api: api))))),
        Card(
            child: ListTile(
                leading: const Icon(Icons.language),
                title: const Text('语言'),
                subtitle: Text(api.locale),
                onTap: () => _selectLanguage(context))),
        const SizedBox(height: 16),
        OutlinedButton.icon(
            onPressed: () => _signOut(context),
            icon: const Icon(Icons.logout),
            label: const Text('退出登录')),
      ]);
}
