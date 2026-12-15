import 'package:flutter/material.dart';

class RiskDisclosurePage extends StatefulWidget {
  const RiskDisclosurePage({super.key});

  @override
  State<RiskDisclosurePage> createState() => _RiskDisclosurePageState();
}

class _RiskDisclosurePageState extends State<RiskDisclosurePage> {
  final _answers = <int, int>{};
  final _questions = const [
    '我了解 CFD 杠杆会放大盈利和亏损。',
    '我能承受保证金不足导致的强制平仓。',
    '我会在下单前核对交易规则、费用和风险。'
  ];

  @override
  Widget build(BuildContext context) => Scaffold(
        appBar: AppBar(title: const Text('风险披露与适当性评估')),
        body: ListView(padding: const EdgeInsets.all(24), children: [
          const Card(
              child: Padding(
                  padding: EdgeInsets.all(16),
                  child: Text(
                      'CFD 属于高风险杠杆产品，可能损失全部保证金。市场快速波动时，止损可能无法按指定价格成交。请确认你已阅读产品说明、费用、投诉流程和适用地区的风险披露。'))),
          const SizedBox(height: 16),
          ..._questions.asMap().entries.map((entry) => Card(
                  child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                    Padding(
                        padding: const EdgeInsets.all(16),
                        child: Text(entry.value)),
                    RadioListTile<int>(
                        value: 1,
                        groupValue: _answers[entry.key],
                        onChanged: (value) =>
                            setState(() => _answers[entry.key] = value!),
                        title: const Text('是')),
                    RadioListTile<int>(
                        value: 0,
                        groupValue: _answers[entry.key],
                        onChanged: (value) =>
                            setState(() => _answers[entry.key] = value!),
                        title: const Text('否'))
                  ]))),
          const SizedBox(height: 16),
          FilledButton(
              onPressed: _answers.length == _questions.length &&
                      _answers.values.every((value) => value == 1)
                  ? () => Navigator.pop(context, true)
                  : null,
              child: const Text('确认并继续')),
        ]),
      );
}
