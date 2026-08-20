import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import '../services/token_manager.dart';
import '../services/api_service.dart';

class HomeScreen extends StatelessWidget {
  const HomeScreen({super.key});

  @override
  Widget build(BuildContext context) {
    final tokenManager = Provider.of<TokenManager>(context);
    final apiService = Provider.of<ApiService>(context);

    return Scaffold(
      appBar: AppBar(
        title: const Text('CashFlow'),
        actions: [
          IconButton(
            icon: const Icon(Icons.logout),
            onPressed: () async {
              await tokenManager.clearToken();
              apiService.clearToken();
              if (context.mounted) {
                Navigator.pushReplacementNamed(context, '/login');
              }
            },
          ),
        ],
      ),
      body: Center(
        child: Column(
          mainAxisAlignment: MainAxisAlignment.center,
          children: [
            const Text('Welcome to CashFlow!', style: TextStyle(fontSize: 24)),
            const SizedBox(height: 16),
            Text('User ID: ${tokenManager.userId}'),
          ],
        ),
      ),
    );
  }
}