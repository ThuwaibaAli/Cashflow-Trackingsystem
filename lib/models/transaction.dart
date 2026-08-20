class Transaction {
  final int? id;
  final int? userId;
  final double? amount;
  final String? name;
  final String? type; // INCOME or EXPENSE
  final String? createAt;
  final String? updateAt;

  Transaction({
    this.id,
    this.userId,
    this.amount,
    this.name,
    this.type,
    this.createAt,
    this.updateAt,
  });

  factory Transaction.fromJson(Map<String, dynamic> json) {
    return Transaction(
      id: json['id'],
      userId: json['users'] != null ? json['users']['id'] : null,
      amount: json['amount']?.toDouble(),
      name: json['name'],
      type: json['type'],
      createAt: json['createAt'],
      updateAt: json['updateAt'],
    );
  }

  Map<String, dynamic> toJson() => {
    if (id != null) 'id': id,
    'amount': amount,
    'name': name,
    'type': type,
  };
}