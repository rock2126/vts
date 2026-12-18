/// A receipt is a reason to open a list, never a replacement for its data.
enum PortfolioTab {
  positions('持仓', 'BAG'),
  pending('挂单', 'ENTRUST'),
  closed('已平仓', 'FINISH'),
  cancelled('已撤单', 'CANCEL');

  const PortfolioTab(this.label, this.status);
  final String label, status;
}
