import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import 'package:intl/intl.dart';
import '../services/transaction_service.dart';
import '../services/token_manager.dart';
import '../models/transaction.dart';
import '../widgets/filter_dialog.dart';
import 'add_edit_transaction_screen.dart';

class TransactionsScreen extends StatefulWidget {
  const TransactionsScreen({super.key});

  @override
  State<TransactionsScreen> createState() => _TransactionsScreenState();
}

class _TransactionsScreenState extends State<TransactionsScreen> {
  String _selectedDateRange = 'this-month';
  String? _selectedType;
  String? _selectedName;
  double? _minAmount;
  double? _maxAmount;
  int _currentPage = 0;
  bool _hasMore = true;

  final ScrollController _scrollController = ScrollController();

  @override
  void initState() {
    super.initState();
    _loadTransactions();
    _scrollController.addListener(_onScroll);
  }

  @override
  void dispose() {
    _scrollController.dispose();
    super.dispose();
  }

  Future<void> _loadTransactions({bool loadMore = false}) async {
    final tokenManager = context.read<TokenManager>();
    final service = context.read<TransactionService>();

    if (loadMore && !_hasMore) return;

    final response = await service.getTransactions(
      userId: tokenManager.userId,
      name: _selectedName,
      minAmount: _minAmount,
      maxAmount: _maxAmount,
      type: _selectedType,
      dateRange: _selectedDateRange,
      page: loadMore ? _currentPage + 1 : 0,
    );

    if (response.success) {
      setState(() {
        if (loadMore) {
          _currentPage++;
        } else {
          _currentPage = 0;
        }
        // Check if we have more (simplified)
        _hasMore = service.transactions.length >= 20;
      });
    }
  }

  void _onScroll() {
    if (_scrollController.position.pixels >=
        _scrollController.position.maxScrollExtent - 200) {
      _loadTransactions(loadMore: true);
    }
  }

  @override
  Widget build(BuildContext context) {
    final service = Provider.of<TransactionService>(context);
    final tokenManager = Provider.of<TokenManager>(context);

    return Scaffold(
      appBar: AppBar(
        title: const Text('Transactions'),
        actions: [
          IconButton(
            icon: const Icon(Icons.filter_list),
            onPressed: () {
              showDialog(
                context: context,
                builder: (context) => FilterDialog(
                  onApply: (filters) {
                    setState(() {
                      _selectedType = filters['type'];
                      _selectedName = filters['name'];
                      _minAmount = filters['minAmount'];
                      _maxAmount = filters['maxAmount'];
                      _selectedDateRange = filters['dateRange'] ?? _selectedDateRange;
                    });
                    _loadTransactions();
                  },
                ),
              );
            },
          ),
        ],
      ),
      body: RefreshIndicator(
        onRefresh: _loadTransactions,
        child: Column(
          children: [
            // Quick filters
            Padding(
              padding: const EdgeInsets.all(8.0),
              child: SingleChildScrollView(
                scrollDirection: Axis.horizontal,
                child: Row(
                  children: [
                    _buildFilterChip('All', null),
                    _buildFilterChip('Income', 'INCOME'),
                    _buildFilterChip('Expense', 'EXPENSE'),
                    _buildFilterChip('Today', 'today', isDateRange: true),
                    _buildFilterChip('This Month', 'this-month', isDateRange: true),
                  ],
                ),
              ),
            ),
            Expanded(
              child: service.loading && service.transactions.isEmpty
                  ? const Center(child: CircularProgressIndicator())
                  : service.transactions.isEmpty
                      ? const Center(child: Text('No transactions found'))
                      : ListView.builder(
                          controller: _scrollController,
                          itemCount: service.transactions.length + (_hasMore ? 1 : 0),
                          itemBuilder: (context, index) {
                            if (index == service.transactions.length) {
                              return const Center(child: CircularProgressIndicator());
                            }
                            final transaction = service.transactions[index];
                            return _buildTransactionCard(transaction, tokenManager.userId!);
                          },
                        ),
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildFilterChip(String label, String? value, {bool isDateRange = false}) {
    bool isSelected = isDateRange
        ? _selectedDateRange == value
        : (value == null ? _selectedType == null : _selectedType == value);

    return Padding(
      padding: const EdgeInsets.only(right: 8),
      child: FilterChip(
        label: Text(label),
        selected: isSelected,
        onSelected: (selected) {
          setState(() {
            if (isDateRange) {
              _selectedDateRange = selected ? value! : 'this-month';
            } else {
              _selectedType = selected ? value : null;
            }
          });
          _loadTransactions();
        },
      ),
    );
  }

  Widget _buildTransactionCard(Transaction transaction, int userId) {
    return Card(
      margin: const EdgeInsets.symmetric(horizontal: 8, vertical: 4),
      child: Dismissible(
        key: Key(transaction.id.toString()),
        background: Container(
          color: Colors.red,
          alignment: Alignment.centerRight,
          padding: const EdgeInsets.only(right: 16),
          child: const Icon(Icons.delete, color: Colors.white),
        ),
        onDismissed: (direction) async {
          final service = context.read<TransactionService>();
          final response = await service.deleteTransaction(
            userId: userId,
            transactionId: transaction.id!,
          );
          if (response.success) {
            await _loadTransactions();
          }
        },
        child: ListTile(
          onTap: () {
            Navigator.push(
              context,
              MaterialPageRoute(
                builder: (_) => AddEditTransactionScreen(
                  transaction: transaction,
                ),
              ),
            ).then((_) => _loadTransactions());
          },
          leading: CircleAvatar(
            backgroundColor: transaction.type == 'INCOME' ? Colors.green : Colors.red,
            child: Icon(
              transaction.type == 'INCOME' ? Icons.arrow_upward : Icons.arrow_downward,
              color: Colors.white,
            ),
          ),
          title: Text(transaction.name ?? ''),
          subtitle: Text(
            transaction.createAt != null
                ? DateFormat('dd/MM/yyyy HH:mm').format(DateTime.parse(transaction.createAt!))
                : '',
          ),
          trailing: Text(
            '${NumberFormat.currency(symbol: 'TSh ').format(transaction.amount ?? 0)}',
            style: TextStyle(
              color: transaction.type == 'INCOME' ? Colors.green : Colors.red,
              fontWeight: FontWeight.bold,
            ),
          ),
        ),
      ),
    );
  }
}