// VTS serializes large IDs as strings. The query DTO uses accountId while
// order payloads use tradeAccountId. Both must agree when both are present.
bool orderBelongsTo(Map row, String accountId) {
  if (accountId.isEmpty) return false;
  final owners =
      [row['accountId'], row['tradeAccountId']].where((id) => id != null);
  return owners.isNotEmpty &&
      owners.every((id) => (id is String || id is int) && '$id' == accountId);
}

bool validOrderReceipt(Map receipt, String accountId) {
  final id = receipt['id'];
  return (id is String || id is int) &&
      RegExp(r'^[1-9]\d*$').hasMatch('$id') &&
      (receipt['tradeAccountId'] == null && receipt['accountId'] == null ||
          orderBelongsTo(receipt, accountId));
}
