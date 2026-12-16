import 'package:flutter/material.dart';
import '../../core/theme/app_theme.dart';

class TradingAccount {
  TradingAccount(this.fields);
  final Map<String, dynamic> fields;
  String get id => '${fields['id'] ?? ''}';
  String get suffix => id.length <= 4 ? id : id.substring(id.length - 4);
  bool get demo => fields['isSimulate'] == true;
  bool get live => fields['isSimulate'] == false;
  String get label => demo
      ? '模拟账户'
      : live
          ? '真实账户'
          : '交易账户';
  String get currency => '${fields['currencyUnit'] ?? ''}';
  String get badge => '$label  ·  $suffix';
  bool get tradingAllowed =>
      (demo || live) &&
      fields['status'] == 'ENABLE' &&
      fields['isTrade'] != false &&
      fields['enableTrade'] != false &&
      fields['enableConnect'] != false;
  String amount(String key) {
    final raw = '${fields[key]}';
    if (!RegExp(r'^-?\d+(\.\d+)?$').hasMatch(raw)) return '—';
    final digits =
        (int.tryParse('${fields['currencyDecimal']}') ?? 2).clamp(0, 10);
    final parts = raw.split('.');
    final decimals =
        parts.length > 1 ? parts.last.replaceFirst(RegExp(r'0+$'), '') : '';
    return decimals.isEmpty && digits == 0
        ? parts.first
        : '${parts.first}.${decimals.padRight(digits, '0')}';
  }
}

class BalancePanel extends StatelessWidget {
  const BalancePanel(
      {required this.account,
      required this.hidden,
      required this.toggle,
      this.actions,
      super.key});
  final TradingAccount account;
  final bool hidden;
  final VoidCallback toggle;
  final Widget? actions;
  @override
  Widget build(BuildContext context) {
    String value(String key) => hidden ? '••••••' : account.amount(key);
    Widget metric(String label, String key) => Expanded(
            child:
                Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
          Text(label,
              style: const TextStyle(color: AppTheme.muted, fontSize: 12)),
          const SizedBox(height: 5),
          FittedBox(
              child: Text(value(key),
                  style: AppTheme.figures.copyWith(fontSize: 15)))
        ]));
    return Container(
        padding: const EdgeInsets.fromLTRB(16, 6, 16, 16),
        decoration: BoxDecoration(
            borderRadius: BorderRadius.circular(14),
            gradient: const LinearGradient(
                colors: [Colors.white, Color(0xffe6f0ff)],
                end: Alignment.bottomRight)),
        child:
            Column(crossAxisAlignment: CrossAxisAlignment.stretch, children: [
          Row(children: [
            Text('账户余额  ${account.currency}',
                style: const TextStyle(fontSize: 13)),
            IconButton(
                onPressed: toggle,
                tooltip: hidden ? '显示金额' : '隐藏金额',
                icon: Icon(
                    hidden
                        ? Icons.visibility_off_outlined
                        : Icons.visibility_outlined,
                    size: 18)),
            const Spacer(),
            if (account.demo)
              const Text('DEMO',
                  style: TextStyle(
                      fontSize: 26,
                      color: Color(0xffcbdffa),
                      fontWeight: FontWeight.w900))
          ]),
          Align(
              alignment: Alignment.centerLeft,
              child: FittedBox(
                  child: Text(value('money'),
                      style: AppTheme.figures.copyWith(
                          fontSize: 27, fontWeight: FontWeight.bold)))),
          const SizedBox(height: 16),
          Row(children: [
            metric('全仓保证金', 'margin'),
            metric('逐仓保证金', 'isolatedMargin')
          ]),
          if (actions != null) ...[const SizedBox(height: 16), actions!]
        ]));
  }
}
