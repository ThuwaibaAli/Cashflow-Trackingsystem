import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import '../services/token_manager.dart';
import '../services/api_service.dart';
import '../services/transaction_service.dart';
import 'dashboard_screen.dart';
import 'transactions_screen.dart';
import 'account_screen.dart';
import 'add_edit_transaction_screen.dart';
import 'admin_users_screen.dart';

class MainScreen extends StatefulWidget {
  const MainScreen({super.key});

  @override
  State<MainScreen> createState() => _MainScreenState();
}

class _MainScreenState extends State<MainScreen> {
  int _selectedIndex = 0;

  @override
  void initState() {
    super.initState();
    _loadData();
  }

  Future<void> _loadData() async {
    final tokenManager = context.read<TokenManager>();
    final transactionService = context.read<TransactionService>();
    final apiService = context.read<ApiService>();

    if (tokenManager.isLoggedIn() && tokenManager.userId != null) {
      final userId = tokenManager.userId!;
      apiService.setAuth(token: tokenManager.token!, userId: userId);
      transactionService.setAuth(token: tokenManager.token!, userId: userId);
      await transactionService.getSummary(userId: userId);
      await transactionService.getTransactions(userId: userId);
    }
  }

  @override
  Widget build(BuildContext context) {
    final tokenManager = context.watch<TokenManager>();
    final pages = [
      const DashboardScreen(),
      const TransactionsScreen(),
      if (tokenManager.isAdmin) const AdminUsersScreen(),
      const AccountScreen(),
    ];

    return Scaffold(
      body: pages[_selectedIndex],
      bottomNavigationBar: BottomNavigationBar(
        currentIndex: _selectedIndex,
        type: BottomNavigationBarType.fixed,
        selectedItemColor: Colors.blue,
        unselectedItemColor: Colors.grey,
        onTap: (index) {
          setState(() {
            _selectedIndex = index;
          });
        },
        items: [
          const BottomNavigationBarItem(
            icon: Icon(Icons.dashboard),
            label: 'Dashboard',
          ),
          const BottomNavigationBarItem(
            icon: Icon(Icons.receipt_long),
            label: 'Transactions',
          ),
          if (tokenManager.isAdmin)
            const BottomNavigationBarItem(
              icon: Icon(Icons.people),
              label: 'Users',
            ),
          const BottomNavigationBarItem(
            icon: Icon(Icons.person),
            label: 'My Account',
          ),
        ],
      ),
      floatingActionButton: _selectedIndex == 1
          ? FloatingActionButton(
              onPressed: () {
                Navigator.push(
                  context,
                  MaterialPageRoute(
                    builder: (_) => const AddEditTransactionScreen(),
                  ),
                ).then((_) => _loadData());
              },
              child: const Icon(Icons.add),
            )
          : null,
    );
  }
}
