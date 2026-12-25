import 'package:flutter/material.dart';

import '../../core/theme/display_preferences.dart';
import '../../core/network/vts_api_client.dart';
import '../../core/notifications/push_notification_service.dart';
import '../../core/theme/app_theme.dart';
import '../home/assets_page.dart';
import '../portfolio/funding_page.dart';
import '../portfolio/records_page.dart';
import '../social/social_page.dart';
import '../social/social_repository.dart';
import 'kyc_page.dart';
import 'notifications_page.dart';
import 'risk_disclosure_page.dart';
import 'security_page.dart';
import 'support_page.dart';
import 'transfer_page.dart';

class ProfilePage extends StatelessWidget {
  const ProfilePage(
      {required this.api,
      required this.userId,
      required this.account,
      required this.switchAccount,
      required this.createAccount,
      required this.onSignedOut,
      required this.push,
      required this.hidden,
      required this.toggle,
      required this.refresh,
      required this.onHistory,
      super.key});
  final VtsApiClient api;
  final String userId;
  final TradingAccount? account;
  final bool hidden;
  final VoidCallback switchAccount, createAccount, toggle, onHistory;
  final Future<void> Function() onSignedOut, refresh;
  final PushNotificationService push;
  Future<void> _signOut(BuildContext context) async {
    final sure = await showDialog<bool>(
        context: context,
        builder: (ctx) => AlertDialog(
                title: const Text('退出登录？'),
                content: const Text('退出后需重新登录才能查看账户。'),
                actions: [
                  TextButton(
                      onPressed: () => Navigator.pop(ctx),
                      child: const Text('取消')),
                  TextButton(
                      onPressed: () => Navigator.pop(ctx, true),
                      child: const Text('退出登录'))
                ]));
    if (sure != true || !context.mounted) return;
    try {
      await onSignedOut();
    } catch (_) {
      if (context.mounted) {
        ScaffoldMessenger.of(context)
            .showSnackBar(const SnackBar(content: Text('退出失败，请重试')));
      }
    }
  }

  @override
  Widget build(BuildContext context) {
    final a = account;
    Future<void> open(Widget page) async {
      await Navigator.of(context)
          .push(MaterialPageRoute<void>(builder: (_) => page));
      if (context.mounted) await refresh();
    }

    void funding({bool withdraw = false, String pane = '渠道'}) {
      if (a?.live == true) {
        open(FundingPage(
            api: api, accountId: a!.id, withdraw: withdraw, initialPane: pane));
      }
    }

    return RefreshIndicator(
        onRefresh: refresh,
        child: ListView(
            physics: const AlwaysScrollableScrollPhysics(),
            padding: const EdgeInsets.fromLTRB(14, 12, 14, 32),
            children: [
              Card(
                  child: ListTile(
                      leading: CircleAvatar(
                          backgroundColor: context.palette.primaryContainer,
                          child: Icon(Icons.person_rounded,
                              color: context.palette.primary)),
                      title: Text(a?.badge ?? '开立交易账户',
                          style: const TextStyle(fontWeight: FontWeight.w600)),
                      subtitle:
                          Text(a?.tradingAllowed == true ? '交易已启用' : '暂不可交易'),
                      trailing: a == null
                          ? const Icon(Icons.chevron_right)
                          : Row(mainAxisSize: MainAxisSize.min, children: [
                              Text("切换账户",
                                  style: TextStyle(
                                      color: context.palette.primary,
                                      fontSize: 13)),
                              const Icon(Icons.expand_more, size: 18)
                            ]),
                      onTap: a == null ? createAccount : switchAccount)),
              if (a != null) ...[
                const SizedBox(height: 12),
                BalancePanel(
                    account: a,
                    hidden: hidden,
                    toggle: toggle,
                    actions: a.live
                        ? Row(children: [
                            Expanded(
                                child: FilledButton.tonal(
                                    onPressed: () => funding(withdraw: true),
                                    child: const Text('出金'))),
                            const SizedBox(width: 12),
                            Expanded(
                                child: FilledButton(
                                    onPressed: () => funding(),
                                    child: const Text('入金')))
                          ])
                        : null),
                MenuGroup('账户与资金', [
                  if (a.live)
                    MenuLink(Icons.receipt_long_outlined, '出入金记录',
                        () => funding(pane: '记录')),
                  MenuLink(
                      Icons.account_balance_wallet_outlined,
                      '资金流水明细',
                      () => open(Scaffold(
                          appBar: AppBar(title: const Text('资金流水明细')),
                          body: RecordsPage(api: api, accountId: a.id)))),
                  if (a.live)
                    MenuLink(Icons.credit_card_outlined, '银行卡与收款地址',
                        () => funding(withdraw: true, pane: '地址')),
                  if (a.live)
                    MenuLink(Icons.swap_horiz, '账户划转',
                        () => open(TransferPage(api: api, userId: userId))),
                  MenuLink(Icons.bar_chart_rounded, '交易记录', onHistory),
                  MenuLink(
                      Icons.groups_outlined,
                      '我的跟单',
                      () => open(SocialPage(
                          repository: SocialRepository(api), accountId: a.id)))
                ])
              ],
              MenuGroup('账户管理', [
                MenuLink(Icons.person_add_alt, '开立交易账户', createAccount),
                MenuLink(Icons.badge_outlined, '身份认证',
                    () => open(KycPage(api: api))),
                MenuLink(Icons.security_outlined, '账户安全',
                    () => open(SecurityPage(api: api))),
                MenuLink(Icons.policy_outlined, '风险披露与适当性',
                    () => open(const RiskDisclosurePage()))
              ]),
              MenuGroup('服务与设置', [
                MenuLink(Icons.mail_outline, '通知消息',
                    () => open(NotificationsPage(api: api))),
                MenuLink(Icons.headset_mic_outlined, '在线客服',
                    () => open(SupportPage(api: api))),
                MenuLink(Icons.settings_outlined, '设置',
                    () => open(_Settings(api: api, push: push, userId: userId)))
              ]),
              const SizedBox(height: 18),
              TextButton(
                  onPressed: () => _signOut(context),
                  child: const Text('退出登录',
                      style: TextStyle(color: Color(0xffbb3344))))
            ]));
  }
}

class _Settings extends StatefulWidget {
  const _Settings(
      {required this.api, required this.push, required this.userId});
  final VtsApiClient api;
  final PushNotificationService push;
  final String userId;
  @override
  State<_Settings> createState() => _SettingsState();
}

class _SettingsState extends State<_Settings> {
  @override
  Widget build(BuildContext context) => Scaffold(
      appBar: AppBar(title: const Text('设置')),
      body: ListView(padding: const EdgeInsets.all(14), children: [
        const MenuGroup('外观', [AppearanceSettings()]),
        MenuGroup('通知', [
          ValueListenableBuilder<PushState>(
              valueListenable: widget.push.state,
              builder: (_, state, child) => ListTile(
                  leading: const Icon(Icons.notifications_outlined),
                  title: const Text('通知推送'),
                  subtitle: Text(switch (state) {
                    PushState.registered => '设备已注册',
                    PushState.registering => '正在连接',
                    PushState.denied => '请先在系统设置中允许 BayGold 通知，再点此重试',
                    PushState.failed => '连接失败，点击重试',
                    PushState.idle => '未连接，点击开启'
                  }),
                  onTap: state == PushState.registering ||
                          state == PushState.registered
                      ? null
                      : () => widget.push.start(widget.userId)))
        ]),
        MenuGroup('资讯语言', [
          for (final item in informationLanguages.entries)
            ListTile(
                title: Text(item.value),
                trailing: widget.api.locale == item.key
                    ? Icon(Icons.check, color: context.palette.primary)
                    : null,
                onTap: () {
                  if (widget.api.locale == item.key) return;
                  setState(() => widget.api.locale = item.key);
                  DisplayScope.update(context, language: item.key);
                })
        ])
      ]));
}
