import 'package:flutter/material.dart';

import '../../core/theme/app_theme.dart';

const periodLabels = {
  '1': '1分',
  '5': '5分',
  '15': '15分',
  '30': '30分',
  '60': '1时',
  '240': '4时',
  '1D': '日',
  '1W': '周',
  '1M': '月'
};

class ChartIntervals extends StatelessWidget {
  const ChartIntervals(
      {required this.interval, required this.select, super.key});
  final String interval;
  final ValueChanged<String> select;
  @override
  Widget build(BuildContext context) => SizedBox(
      height: 42,
      child: Row(children: [
        for (final entry in periodLabels.entries)
          Expanded(
              flex: entry.value.length == 1 ? 4 : 5,
              child: Semantics(
                  selected: interval == entry.key,
                  button: true,
                  child: InkWell(
                      onTap: () => select(entry.key),
                      child: Container(
                          alignment: Alignment.center,
                          decoration: BoxDecoration(
                              border: Border(
                                  bottom: BorderSide(
                                      color: interval == entry.key
                                          ? context.palette.primary
                                          : Colors.transparent,
                                      width: 2))),
                          padding: const EdgeInsets.symmetric(horizontal: 3),
                          child: FittedBox(
                              fit: BoxFit.scaleDown,
                              child: Text(entry.value,
                                  style: TextStyle(
                                      fontSize: 14,
                                      fontWeight: interval == entry.key
                                          ? FontWeight.w700
                                          : FontWeight.w500,
                                      color: interval == entry.key
                                          ? context.palette.primary
                                          : context.muted)))))))
      ]));
}

typedef Tool = ({String label, IconData icon, String action, Object? value});
Tool _item(String label, IconData icon, String action, [Object? value]) =>
    (label: label, icon: icon, action: action, value: value);
final _main = [
  _item('图形', Icons.candlestick_chart_outlined, 'types'),
  _item('指标', Icons.functions, 'insertIndicator'),
  _item('画线', Icons.gesture_rounded, 'drawing'),
  _item('设置', Icons.settings_outlined, 'chartProperties'),
  _item('更多', Icons.more_horiz, 'more')
];
final _types = [
  _item('蜡烛图', Icons.candlestick_chart_outlined, 'style', 1),
  _item('空心蜡烛', Icons.candlestick_chart, 'style', 9),
  _item('美国线', Icons.bar_chart_rounded, 'style', 0),
  _item('折线图', Icons.show_chart_rounded, 'style', 2),
  _item('面积图', Icons.area_chart_outlined, 'style', 3),
  _item('高低价', Icons.align_vertical_center, 'style', 12),
];
final _drawings = [
  _item('趋势线', Icons.show_chart_rounded, 'draw', 'trend_line'),
  _item('水平线', Icons.horizontal_rule, 'draw', 'horizontal_line'),
  _item('垂直线', Icons.height_rounded, 'draw', 'vertical_line'),
  _item('斐波那契回撤', Icons.stacked_line_chart, 'draw', 'fib_retracement'),
  _item('平行通道', Icons.drag_handle_rounded, 'draw', 'parallel_channel'),
  _item('射线', Icons.north_east, 'draw', 'ray'),
  _item('矩形', Icons.crop_square, 'draw', 'rectangle'),
  _item('箭头', Icons.trending_flat, 'draw', 'arrow'),
  _item('文字', Icons.title, 'draw', 'text'),
  _item('光标', Icons.control_camera, 'draw', 'cursor'),
  _item('对象树', Icons.account_tree_outlined, 'paneObjectTree'),
  _item('绘图工具栏', Icons.view_sidebar_outlined, 'drawingToolbarAction')
];
final _more = [
  _item('撤销', Icons.undo, 'undo'),
  _item('重做', Icons.redo, 'redo'),
  _item('重置视图', Icons.center_focus_strong_outlined, 'chartReset'),
  _item('对象树', Icons.account_tree_outlined, 'paneObjectTree'),
  _item('显示/隐藏画线', Icons.visibility_outlined, 'lineHide'),
  _item('锁定/解锁画线', Icons.lock_outline, 'lineToggleLock'),
  _item('坐标轴设置', Icons.straighten, 'scalesProperties'),
  _item('K 线倒计时', Icons.timer_outlined, 'showCountdown'),
  _item('保存布局', Icons.save_outlined, 'save'),
  _item('合约详情', Icons.description_outlined, 'contract'),
  _item('刷新行情', Icons.refresh, 'reload'),
  _item('重载图表', Icons.sync_rounded, 'restart'),
];

class ChartTools extends StatelessWidget {
  const ChartTools(
      {required this.ready,
      required this.style,
      required this.onTool,
      super.key});
  final bool ready;
  final int style;
  final ValueChanged<Tool> onTool;

  Future<void> _select(BuildContext context, Tool item) async {
    final items = switch (item.action) {
      'types' => _types,
      'drawing' => _drawings,
      'more' => _more,
      _ => null
    };
    if (items == null) {
      onTool(item);
      return;
    }
    final picked = await showModalBottomSheet<Tool>(
        context: context,
        showDragHandle: true,
        isScrollControlled: true,
        useSafeArea: true,
        builder: (ctx) => SafeArea(
                child: SingleChildScrollView(
                    child: Column(
                        mainAxisSize: MainAxisSize.min,
                        crossAxisAlignment: CrossAxisAlignment.stretch,
                        children: [
                  Padding(
                      padding: const EdgeInsets.fromLTRB(18, 0, 18, 14),
                      child: Text(
                          switch (item.action) {
                            'types' => '图表类型',
                            'drawing' => '画线工具',
                            _ => '图表工具'
                          },
                          style: const TextStyle(
                              fontSize: 18, fontWeight: FontWeight.w600))),
                  Wrap(children: [
                    for (final option in items)
                      SizedBox(
                          width: MediaQuery.sizeOf(ctx).width / 3,
                          child: Builder(builder: (context) {
                            final selected = option.action == 'style' &&
                                option.value == style;
                            return Semantics(
                                button: true,
                                selected: selected,
                                child: InkWell(
                                    onTap: () => Navigator.pop(ctx, option),
                                    child: Padding(
                                        padding: const EdgeInsets.symmetric(
                                            vertical: 14, horizontal: 4),
                                        child: Column(
                                            mainAxisSize: MainAxisSize.min,
                                            children: [
                                              Icon(option.icon,
                                                  color: selected
                                                      ? ctx.palette.primary
                                                      : ctx.ink,
                                                  size: 24),
                                              const SizedBox(height: 6),
                                              Text(option.label,
                                                  textAlign: TextAlign.center,
                                                  style: TextStyle(
                                                      color: selected
                                                          ? ctx.palette.primary
                                                          : ctx.ink,
                                                      fontSize: 13))
                                            ]))));
                          }))
                  ]),
                  const SizedBox(height: 12)
                ]))));
    if (picked != null && context.mounted) onTool(picked);
  }

  @override
  Widget build(BuildContext context) => Container(
      decoration: BoxDecoration(
          color: context.panel,
          border: Border(top: BorderSide(color: context.line))),
      child: Row(children: [
        for (final action in _main)
          Expanded(
              child: Semantics(
                  button: true,
                  enabled: ready,
                  child: InkWell(
                      onTap: ready ? () => _select(context, action) : null,
                      child: Padding(
                          padding: const EdgeInsets.symmetric(vertical: 6),
                          child:
                              Column(mainAxisSize: MainAxisSize.min, children: [
                            Icon(action.icon,
                                size: 21,
                                color: ready
                                    ? context.ink
                                    : context.muted.withAlpha(140)),
                            const SizedBox(height: 2),
                            Text(action.label,
                                style: TextStyle(
                                    fontSize: 11,
                                    color: ready ? context.ink : context.muted))
                          ])))))
      ]));
}
