import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import 'package:fl_chart/fl_chart.dart';
import 'package:intl/intl.dart';
import '../models/transaction_summary.dart';
import '../services/transaction_service.dart';
import '../services/token_manager.dart';
import '../widgets/profile_image.dart';

class DashboardScreen extends StatefulWidget {
  const DashboardScreen({super.key});

  @override
  State<DashboardScreen> createState() => _DashboardScreenState();
}

class _DashboardScreenState extends State<DashboardScreen> {
  String _selectedDateRange = 'this-month';

  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addPostFrameCallback((_) {
      final tokenManager = context.read<TokenManager>();
      final transactionService = context.read<TransactionService>();
      transactionService.getSummary(
        userId: tokenManager.userId,
        dateRange: _selectedDateRange,
      );
      transactionService.getTransactions(
        userId: tokenManager.userId,
        dateRange: _selectedDateRange,
      );
    });
  }

  @override
  Widget build(BuildContext context) {
    final transactionService = Provider.of<TransactionService>(context);
    final tokenManager = Provider.of<TokenManager>(context);
    final summary = transactionService.summary;

    return Scaffold(
      appBar: AppBar(
        title: const Text('Dashboard'),
        actions: [
          IconButton(
            icon: const Icon(Icons.refresh),
            onPressed: () {
              transactionService.getSummary(
                userId: tokenManager.userId,
                dateRange: _selectedDateRange,
              );
              transactionService.getTransactions(
                userId: tokenManager.userId,
                dateRange: _selectedDateRange,
              );
            },
          ),
          // Profile image in app bar
          Padding(
            padding: const EdgeInsets.all(8.0),
            child: ProfileImage(
              userId: tokenManager.userId!,
              size: 40,
            ),
          ),
        ],
      ),
      body: RefreshIndicator(
        onRefresh: () async {
          await transactionService.getSummary(
            userId: tokenManager.userId,
            dateRange: _selectedDateRange,
          );
          await transactionService.getTransactions(
            userId: tokenManager.userId,
            dateRange: _selectedDateRange,
          );
        },
        child: SingleChildScrollView(
          padding: const EdgeInsets.all(16),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              // Date range filter
              Row(
                children: [
                  Expanded(
                    child: DropdownButtonFormField<String>(
                      value: _selectedDateRange,
                      decoration: const InputDecoration(
                        labelText: 'Date Range',
                        border: OutlineInputBorder(),
                      ),
                      items: const [
                        DropdownMenuItem(value: 'today', child: Text('Today')),
                        DropdownMenuItem(value: 'yesterday', child: Text('Yesterday')),
                        DropdownMenuItem(value: 'this-week', child: Text('This Week')),
                        DropdownMenuItem(value: 'this-month', child: Text('This Month')),
                        DropdownMenuItem(value: 'this-year', child: Text('This Year')),
                      ],
                      onChanged: (value) {
                        setState(() {
                          _selectedDateRange = value!;
                        });
                        transactionService.getSummary(
                          userId: tokenManager.userId,
                          dateRange: _selectedDateRange,
                        );
                        transactionService.getTransactions(
                          userId: tokenManager.userId,
                          dateRange: _selectedDateRange,
                        );
                      },
                    ),
                  ),
                  const SizedBox(width: 8),
                  IconButton(
                    icon: const Icon(Icons.search),
                    onPressed: () {
                      _showFilterDialog(context, tokenManager.userId!);
                    },
                  ),
                ],
              ),
              const SizedBox(height: 16),

              // Summary cards
              if (summary != null) ...[
                Row(
                  children: [
                    Expanded(
                      child: _buildSummaryCard(
                        'Total Income',
                        summary.totalIn,
                        Colors.green,
                        Icons.arrow_upward,
                      ),
                    ),
                    const SizedBox(width: 8),
                    Expanded(
                      child: _buildSummaryCard(
                        'Total Expenses',
                        summary.totalOut,
                        Colors.red,
                        Icons.arrow_downward,
                      ),
                    ),
                  ],
                ),
                const SizedBox(height: 8),
                Row(
                  children: [
                    Expanded(
                      child: _buildSummaryCard(
                        'Balance',
                        summary.balance,
                        summary.balance >= 0 ? Colors.blue : Colors.orange,
                        Icons.account_balance,
                      ),
                    ),
                    const SizedBox(width: 8),
                    Expanded(
                      child: _buildSummaryCard(
                        'Transactions',
                        summary.transactionNumber.toDouble(),
                        Colors.purple,
                        Icons.receipt,
                      ),
                    ),
                  ],
                ),
                const SizedBox(height: 8),
                Card(
                  child: Padding(
                    padding: const EdgeInsets.all(16),
                    child: Column(
                      children: [
                        const Text(
                          'Before This Period',
                          style: TextStyle(fontWeight: FontWeight.bold),
                        ),
                        const SizedBox(height: 8),
                        Row(
                          mainAxisAlignment: MainAxisAlignment.spaceAround,
                          children: [
                            Column(
                              children: [
                                const Text('Income'),
                                Text(
                                  '${NumberFormat.currency(symbol: 'TSh ').format(summary.totalInBD)}',
                                  style: const TextStyle(
                                    color: Colors.green,
                                    fontWeight: FontWeight.bold,
                                  ),
                                ),
                              ],
                            ),
                            Column(
                              children: [
                                const Text('Expenses'),
                                Text(
                                  '${NumberFormat.currency(symbol: 'TSh ').format(summary.totalOutBD)}',
                                  style: const TextStyle(
                                    color: Colors.red,
                                    fontWeight: FontWeight.bold,
                                  ),
                                ),
                              ],
                            ),
                            Column(
                              children: [
                                const Text('Balance'),
                                Text(
                                  '${NumberFormat.currency(symbol: 'TSh ').format(summary.balanceBD)}',
                                  style: TextStyle(
                                    color: summary.balanceBD >= 0 ? Colors.blue : Colors.orange,
                                    fontWeight: FontWeight.bold,
                                  ),
                                ),
                              ],
                            ),
                          ],
                        ),
                      ],
                    ),
                  ),
                ),
                const SizedBox(height: 16),

                // Chart
                SizedBox(
                  height: 200,
                  child: _buildChart(summary),
                ),
              ],

              if (transactionService.loading)
                const Center(child: CircularProgressIndicator()),
              if (transactionService.error != null)
                Center(
                  child: Text(
                    'Error: ${transactionService.error}',
                    style: const TextStyle(color: Colors.red),
                  ),
                ),

              // Recent transactions
              const SizedBox(height: 16),
              const Text(
                'Recent Transactions',
                style: TextStyle(fontSize: 18, fontWeight: FontWeight.bold),
              ),
              const SizedBox(height: 8),
              if (transactionService.transactions.isEmpty)
                const Center(
                  child: Padding(
                    padding: EdgeInsets.all(32),
                    child: Text('No transactions found'),
                  ),
                )
              else
                ...transactionService.transactions.take(5).map((t) {
                  return Card(
                    child: ListTile(
                      leading: Icon(
                        t.type == 'INCOME' ? Icons.arrow_upward : Icons.arrow_downward,
                        color: t.type == 'INCOME' ? Colors.green : Colors.red,
                      ),
                      title: Text(t.name ?? ''),
                      subtitle: Text(
                        t.createAt != null
                            ? DateFormat('dd/MM/yyyy HH:mm').format(DateTime.parse(t.createAt!))
                            : '',
                      ),
                      trailing: Text(
                        '${NumberFormat.currency(symbol: 'TSh ').format(t.amount ?? 0)}',
                        style: TextStyle(
                          color: t.type == 'INCOME' ? Colors.green : Colors.red,
                          fontWeight: FontWeight.bold,
                        ),
                      ),
                    ),
                  );
                }),
              const SizedBox(height: 80),
            ],
          ),
        ),
      ),
    );
  }

  Widget _buildSummaryCard(String label, double value, Color color, IconData icon) {
    return Card(
      child: Padding(
        padding: const EdgeInsets.all(12),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Row(
              children: [
                Icon(icon, size: 16, color: color),
                const SizedBox(width: 4),
                Text(
                  label,
                  style: TextStyle(fontSize: 12, color: Colors.grey[600]),
                ),
              ],
            ),
            const SizedBox(height: 4),
            Text(
              NumberFormat.currency(symbol: 'TSh ').format(value),
              style: TextStyle(
                fontSize: 16,
                fontWeight: FontWeight.bold,
                color: color,
              ),
              overflow: TextOverflow.ellipsis,
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildChart(TransactionSummary summary) {
    return BarChart(
      BarChartData(
        alignment: BarChartAlignment.spaceAround,
        maxY: (summary.totalIn > summary.totalOut ? summary.totalIn : summary.totalOut) * 1.2,
        barTouchData: BarTouchData(enabled: false),
        titlesData: FlTitlesData(
          show: true,
          bottomTitles: AxisTitles(
            sideTitles: SideTitles(
              showTitles: true,
              getTitlesWidget: (value, meta) {
                const titles = ['Income', 'Expenses'];
                return Text(titles[value.toInt()]);
              },
            ),
          ),
          leftTitles: AxisTitles(
            sideTitles: SideTitles(showTitles: false),
          ),
          topTitles: AxisTitles(
            sideTitles: SideTitles(showTitles: false),
          ),
          rightTitles: AxisTitles(
            sideTitles: SideTitles(showTitles: false),
          ),
        ),
        gridData: FlGridData(show: true),
        borderData: FlBorderData(show: false),
        barGroups: [
          BarChartGroupData(
            x: 0,
            barRods: [
              BarChartRodData(
                toY: summary.totalIn,
                color: Colors.green,
                width: 30,
              ),
            ],
          ),
          BarChartGroupData(
            x: 1,
            barRods: [
              BarChartRodData(
                toY: summary.totalOut,
                color: Colors.red,
                width: 30,
              ),
            ],
          ),
        ],
      ),
    );
  }

  void _showFilterDialog(BuildContext context, int userId) {
    showDialog(
      context: context,
      builder: (context) {
        String? nameFilter;
        return AlertDialog(
          title: const Text('Filter Dashboard'),
          content: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              TextField(
                decoration: const InputDecoration(
                  labelText: 'Transaction Name',
                  border: OutlineInputBorder(),
                ),
                onChanged: (value) => nameFilter = value,
              ),
            ],
          ),
          actions: [
            TextButton(
              onPressed: () => Navigator.pop(context),
              child: const Text('Cancel'),
            ),
            TextButton(
              onPressed: () {
                Navigator.pop(context);
                final service = context.read<TransactionService>();
                service.getSummary(
                  userId: userId,
                  name: nameFilter,
                  dateRange: _selectedDateRange,
                );
                service.getTransactions(
                  userId: userId,
                  name: nameFilter,
                  dateRange: _selectedDateRange,
                );
              },
              child: const Text('Apply'),
            ),
          ],
        );
      },
    );
  }
}
