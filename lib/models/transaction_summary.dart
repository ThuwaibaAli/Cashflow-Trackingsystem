class TransactionSummary {
  final double totalInBD;
  final double totalOutBD;
  final double totalIn;
  final double totalOut;
  final int transactionNumber;

  TransactionSummary({
    required this.totalInBD,
    required this.totalOutBD,
    required this.totalIn,
    required this.totalOut,
    required this.transactionNumber,
  });

  double get balanceBD => totalInBD - totalOutBD;
  double get balance => totalIn - totalOut;
  double get balanceCD => balanceBD + balance;

  factory TransactionSummary.fromJson(Map<String, dynamic> json) {
    return TransactionSummary(
      totalInBD: (json['totalInBD'] ?? 0.0).toDouble(),
      totalOutBD: (json['totalOutBD'] ?? 0.0).toDouble(),
      totalIn: (json['totalIn'] ?? 0.0).toDouble(),
      totalOut: (json['totalOut'] ?? 0.0).toDouble(),
      transactionNumber: json['transactionNumber'] ?? 0,
    );
  }
}