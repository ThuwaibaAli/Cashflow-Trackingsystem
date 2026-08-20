import 'package:flutter/material.dart';
import 'package:fluttertoast/fluttertoast.dart';
import 'package:provider/provider.dart';
import '../models/user.dart';
import '../services/api_service.dart';
import '../services/token_manager.dart';

class AdminUsersScreen extends StatefulWidget {
  const AdminUsersScreen({super.key});

  @override
  State<AdminUsersScreen> createState() => _AdminUsersScreenState();
}

class _AdminUsersScreenState extends State<AdminUsersScreen> {
  final _searchController = TextEditingController();
  List<User> _users = [];
  bool _loading = false;
  String? _error;

  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addPostFrameCallback((_) => _loadUsers());
  }

  @override
  void dispose() {
    _searchController.dispose();
    super.dispose();
  }

  Future<void> _loadUsers() async {
    final tokenManager = context.read<TokenManager>();
    final apiService = context.read<ApiService>();
    final currentUserId = tokenManager.userId;
    if (currentUserId == null) return;

    setState(() {
      _loading = true;
      _error = null;
    });

    final response = await apiService.getUsers(
      currentUserId: currentUserId,
      fullName: _searchController.text.trim(),
    );

    if (!mounted) return;
    setState(() {
      _loading = false;
      if (response.success && response.data is Map<String, dynamic>) {
        final data = response.data as Map<String, dynamic>;
        final content = data['content'] as List? ?? [];
        _users = content
            .whereType<Map<String, dynamic>>()
            .map(User.fromJson)
            .toList();
      } else {
        _error = response.message;
      }
    });
  }

  Future<void> _changeStatus(User user, String status) async {
    final tokenManager = context.read<TokenManager>();
    final apiService = context.read<ApiService>();
    final currentUserId = tokenManager.userId;
    final userId = user.id;
    if (currentUserId == null || userId == null) return;

    final response = await apiService.changeUserStatus(
      currentUserId: currentUserId,
      userId: userId,
      status: status,
    );

    Fluttertoast.showToast(
      msg: response.message,
      backgroundColor: response.success ? null : Colors.red,
      textColor: response.success ? null : Colors.white,
    );
    if (response.success) {
      await _loadUsers();
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('Manage Users'),
        actions: [
          IconButton(
            icon: const Icon(Icons.refresh),
            onPressed: _loadUsers,
          ),
        ],
      ),
      body: RefreshIndicator(
        onRefresh: _loadUsers,
        child: Column(
          children: [
            Padding(
              padding: const EdgeInsets.all(12),
              child: TextField(
                controller: _searchController,
                decoration: InputDecoration(
                  labelText: 'Search users',
                  prefixIcon: const Icon(Icons.search),
                  suffixIcon: IconButton(
                    icon: const Icon(Icons.clear),
                    onPressed: () {
                      _searchController.clear();
                      _loadUsers();
                    },
                  ),
                  border: const OutlineInputBorder(),
                ),
                textInputAction: TextInputAction.search,
                onSubmitted: (_) => _loadUsers(),
              ),
            ),
            if (_loading)
              const Expanded(child: Center(child: CircularProgressIndicator()))
            else if (_error != null)
              Expanded(child: Center(child: Text(_error!)))
            else if (_users.isEmpty)
              const Expanded(child: Center(child: Text('No users found')))
            else
              Expanded(
                child: ListView.builder(
                  itemCount: _users.length,
                  itemBuilder: (context, index) {
                    final user = _users[index];
                    final blocked = user.status == 'block';
                    final displayName = user.fullName ?? user.username ?? '?';
                    return ListTile(
                      leading: CircleAvatar(
                        child: Text(displayName.isEmpty ? '?' : displayName.substring(0, 1).toUpperCase()),
                      ),
                      title: Text(displayName),
                      subtitle: Text('${user.email ?? ''}\n${user.role ?? 'user'} - ${user.status ?? 'active'}'),
                      isThreeLine: true,
                      trailing: PopupMenuButton<String>(
                        onSelected: (status) => _changeStatus(user, status),
                        itemBuilder: (context) => [
                          if (blocked)
                            const PopupMenuItem(value: 'active', child: Text('Activate')),
                          if (!blocked)
                            const PopupMenuItem(value: 'block', child: Text('Block')),
                          const PopupMenuItem(value: 'inactive', child: Text('Set inactive')),
                        ],
                      ),
                    );
                  },
                ),
              ),
          ],
        ),
      ),
    );
  }
}
