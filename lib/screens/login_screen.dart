import 'package:flutter/material.dart';
import 'package:fluttertoast/fluttertoast.dart';
import 'package:provider/provider.dart';
import 'package:shared_preferences/shared_preferences.dart';
import '../models/login_dto.dart';
import '../services/api_service.dart';
import '../services/token_manager.dart';
import '../services/transaction_service.dart';
import '../widgets/loading_button.dart';
import '../utils/constants.dart';
import 'register_screen.dart';

class LoginScreen extends StatefulWidget {
  const LoginScreen({super.key});

  @override
  State<LoginScreen> createState() => _LoginScreenState();
}

class _LoginScreenState extends State<LoginScreen> {
  final _formKey = GlobalKey<FormState>();
  final _identityController = TextEditingController();
  final _passwordController = TextEditingController();
  bool _obscurePassword = true;
  bool _loading = false;
  int _backendTapCount = 0;

  @override
  void dispose() {
    _identityController.dispose();
    _passwordController.dispose();
    super.dispose();
  }

  Future<void> _login() async {
    if (!_formKey.currentState!.validate()) return;

    setState(() => _loading = true);

    final apiService = context.read<ApiService>();
    final tokenManager = context.read<TokenManager>();
    final transactionService = context.read<TransactionService>();

    final loginDto = LoginDto(
      identity: _identityController.text.trim(),
      password: _passwordController.text.trim(),
    );

    final response = await apiService.login(loginDto);

    if (!mounted) return;
    setState(() => _loading = false);

    if (response.success && response.token != null) {
      int? userId;
      String? userName;
      String? email;
      String? phone;
      String? address;
      String? role;

      if (response.data is Map<String, dynamic>) {
        final userData = response.data as Map<String, dynamic>;
        userId = userData['id'];
        userName = userData['fullName'];
        email = userData['email'];
        phone = userData['phone'];
        address = userData['address'];
        role = userData['role'];
      }

      if (userId != null) {
        await tokenManager.saveToken(
          response.token!,
          userId,
          userName: userName,
          email: email,
          phone: phone,
          address: address,
          role: role,
        );
        apiService.setAuth(token: response.token!, userId: userId);
        transactionService.setAuth(token: response.token!, userId: userId);
        // Navigate to home
        Navigator.pushReplacementNamed(context, '/home');
        Fluttertoast.showToast(msg: 'Login successful!');
      } else {
        Fluttertoast.showToast(msg: 'User ID not found in response');
      }
    } else {
      Fluttertoast.showToast(
        msg: response.message,
        gravity: ToastGravity.BOTTOM,
        backgroundColor: Colors.red,
        textColor: Colors.white,
      );
    }
  }

  Future<String?> _showEditBaseUrlDialog(BuildContext context) {
    final controller = TextEditingController(text: AppConstants.baseUrl);
    return showDialog<String>(
      context: context,
      builder: (context) {
        return AlertDialog(
          title: const Text('Edit Backend URL'),
          content: TextField(
            controller: controller,
            decoration: const InputDecoration(
              labelText: 'Backend URL',
              hintText: 'http://192.168.x.x:8080',
            ),
          ),
          actions: [
            TextButton(
              onPressed: () => Navigator.of(context).pop(null),
              child: const Text('Cancel'),
            ),
            ElevatedButton(
              onPressed: () {
                final value = controller.text.trim();
                if (value.isNotEmpty) {
                  Navigator.of(context).pop(value);
                }
              },
              child: const Text('Save'),
            ),
          ],
        );
      },
    );
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      body: Center(
        child: SingleChildScrollView(
          padding: const EdgeInsets.all(24.0),
          child: Form(
            key: _formKey,
            child: Column(
              mainAxisSize: MainAxisSize.min,
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                // Logo / Title
                const Icon(
                  Icons.account_balance_wallet,
                  size: 80,
                  color: Colors.blue,
                ),
                const SizedBox(height: 16),
                const Text(
                  'CashFlow',
                  textAlign: TextAlign.center,
                  style: TextStyle(fontSize: 28, fontWeight: FontWeight.bold),
                ),
                const SizedBox(height: 8),
                const Text(
                  'Login to your account',
                  textAlign: TextAlign.center,
                  style: TextStyle(fontSize: 16, color: Colors.grey),
                ),
                const SizedBox(height: 32),

                // Identity (username/email/phone)
                TextFormField(
                  controller: _identityController,
                  decoration: const InputDecoration(
                    labelText: 'Username / Email / Phone',
                    prefixIcon: Icon(Icons.person),
                    border: OutlineInputBorder(),
                  ),
                  validator: (value) {
                    if (value == null || value.trim().isEmpty) {
                      return 'Please enter your identity';
                    }
                    return null;
                  },
                  textInputAction: TextInputAction.next,
                ),
                const SizedBox(height: 16),

                // Password
                TextFormField(
                  controller: _passwordController,
                  obscureText: _obscurePassword,
                  decoration: InputDecoration(
                    labelText: 'Password',
                    prefixIcon: const Icon(Icons.lock),
                    suffixIcon: IconButton(
                      icon: Icon(
                        _obscurePassword
                            ? Icons.visibility
                            : Icons.visibility_off,
                      ),
                      onPressed: () {
                        setState(() {
                          _obscurePassword = !_obscurePassword;
                        });
                      },
                    ),
                    border: const OutlineInputBorder(),
                  ),
                  validator: (value) {
                    if (value == null || value.trim().isEmpty) {
                      return 'Please enter your password';
                    }
                    return null;
                  },
                  textInputAction: TextInputAction.done,
                  onFieldSubmitted: (_) => _login(),
                ),
                const SizedBox(height: 24),

                // Login button with loading state
                LoadingButton(
                  onPressed: _loading ? null : _login,
                  loading: _loading,
                  text: 'Login',
                ),

                const SizedBox(height: 16),
                // For testing: show baseUrl and enable hidden edit after 5 taps
                GestureDetector(
                  onTap: () async {
                    _backendTapCount++;
                    if (_backendTapCount >= 5) {
                      _backendTapCount = 0;
                      final newUrl = await _showEditBaseUrlDialog(context);
                      if (newUrl != null && newUrl.isNotEmpty) {
                        AppConstants.baseUrl = newUrl;
                        final apiService = context.read<ApiService>();
                        apiService.setBaseUrl(newUrl);
                        final transactionService = context
                            .read<TransactionService>();
                        transactionService.setBaseUrl(newUrl);
                        final prefs = await SharedPreferences.getInstance();
                        await prefs.setString('base_url', newUrl);
                        if (mounted) {
                          Fluttertoast.showToast(msg: 'Backend URL updated');
                        }
                      }
                    }
                  },
                  child: Text(
                    'Backend: ${AppConstants.baseUrl}',
                    style: const TextStyle(fontSize: 12, color: Colors.grey),
                    textAlign: TextAlign.center,
                  ),
                ),

                Row(
                  mainAxisAlignment: MainAxisAlignment.center,
                  children: [
                    const Text("Don't have an account?"),
                    TextButton(
                      onPressed: () {
                        Navigator.push(
                          context,
                          MaterialPageRoute(
                            builder: (_) => const RegisterScreen(),
                          ),
                        );
                      },
                      child: const Text('Register'),
                    ),
                  ],
                ),
              ],
            ),
          ),
        ),
      ),
    );
  }
}
