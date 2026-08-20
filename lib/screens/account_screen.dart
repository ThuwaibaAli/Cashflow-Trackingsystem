import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import 'package:image_picker/image_picker.dart';
import 'package:fluttertoast/fluttertoast.dart';
import 'package:http/http.dart' as http;
import 'dart:io';
import '../services/token_manager.dart';
import '../services/api_service.dart';
import '../widgets/profile_image.dart';
import '../utils/constants.dart';

class AccountScreen extends StatefulWidget {
  const AccountScreen({super.key});

  @override
  State<AccountScreen> createState() => _AccountScreenState();
}

class _AccountScreenState extends State<AccountScreen> {
  bool _loading = false;
  String? _profileImageUrl;

  @override
  Widget build(BuildContext context) {
    final tokenManager = Provider.of<TokenManager>(context);
    final apiService = Provider.of<ApiService>(context);

    return Scaffold(
      appBar: AppBar(
        title: const Text('My Account'),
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
      body: SingleChildScrollView(
        padding: const EdgeInsets.all(16),
        child: Column(
          children: [
            // Profile Image
            Center(
              child: Stack(
                children: [
                  ProfileImage(userId: tokenManager.userId!, size: 120),
                  Positioned(
                    bottom: 0,
                    right: 0,
                    child: Container(
                      decoration: BoxDecoration(
                        color: Colors.blue,
                        shape: BoxShape.circle,
                        border: Border.all(color: Colors.white, width: 3),
                      ),
                      child: IconButton(
                        icon: const Icon(
                          Icons.camera_alt,
                          color: Colors.white,
                          size: 20,
                        ),
                        onPressed: () => _pickImage(tokenManager.userId!),
                        constraints: const BoxConstraints.tightFor(
                          width: 36,
                          height: 36,
                        ),
                        padding: EdgeInsets.zero,
                      ),
                    ),
                  ),
                ],
              ),
            ),
            const SizedBox(height: 24),

            // User info cards
            Card(
              child: ListTile(
                leading: const Icon(Icons.person),
                title: const Text('Full Name'),
                subtitle: Text(tokenManager.userName ?? 'Not set'),
              ),
            ),
            Card(
              child: ListTile(
                leading: const Icon(Icons.email),
                title: const Text('Email'),
                subtitle: Text(tokenManager.userEmail ?? 'Not set'),
              ),
            ),
            Card(
              child: ListTile(
                leading: const Icon(Icons.phone),
                title: const Text('Phone'),
                subtitle: Text(tokenManager.userPhone ?? 'Not set'),
              ),
            ),
            Card(
              child: ListTile(
                leading: const Icon(Icons.home),
                title: const Text('Address'),
                subtitle: Text(tokenManager.userAddress ?? 'Not set'),
              ),
            ),

            const SizedBox(height: 16),

            // Buttons
            SizedBox(
              width: double.infinity,
              child: ElevatedButton.icon(
                onPressed: () {
                  _showEditProfileDialog(context, tokenManager.userId!);
                },
                icon: const Icon(Icons.edit),
                label: const Text('Edit Profile'),
              ),
            ),
            const SizedBox(height: 8),
            SizedBox(
              width: double.infinity,
              child: OutlinedButton.icon(
                onPressed: () {
                  _showChangePasswordDialog(context, tokenManager.userId!);
                },
                icon: const Icon(Icons.lock),
                label: const Text('Change Password'),
              ),
            ),
          ],
        ),
      ),
    );
  }

  Future<void> _pickImage(int userId) async {
    final picker = ImagePicker();
    final image = await picker.pickImage(source: ImageSource.gallery);

    if (image == null) return;

    setState(() => _loading = true);

    try {
      // Upload profile image using chunk upload
      final tokenManager = context.read<TokenManager>();
      final file = File(image.path);
      final bytes = await file.readAsBytes();

      // Use the chunk upload endpoint
      final chunkSize = 1024 * 1024; // 1MB chunks
      final totalChunks = (bytes.length / chunkSize).ceil();
      final fileIdentifier = DateTime.now().millisecondsSinceEpoch.toString();

      for (int i = 0; i < totalChunks; i++) {
        final start = i * chunkSize;
        final end = (i + 1) * chunkSize;
        final chunk = bytes.sublist(
          start,
          end > bytes.length ? bytes.length : end,
        );

        final request = http.MultipartRequest(
          'POST',
          Uri.parse('${AppConstants.baseUrl}/api/attachments/upload-chunk'),
        );

        request.fields['chunkIndex'] = i.toString();
        request.fields['totalChunks'] = totalChunks.toString();
        request.fields['fileIdentifier'] = fileIdentifier;
        request.fields['originalFileName'] = image.name;
        request.fields['mimeType'] = 'image/jpeg';
        request.fields['userId'] = userId.toString();

        request.headers['Y-Token'] = tokenManager.token!;
        request.headers['X-User-Id'] = userId.toString();

        request.files.add(
          http.MultipartFile.fromBytes('chunk', chunk, filename: 'chunk_$i'),
        );

        final response = await request.send();
        final responseBody = await response.stream.bytesToString();

        if (response.statusCode != 200) {
          Fluttertoast.showToast(
            msg: 'Failed to upload image',
            backgroundColor: Colors.red,
            textColor: Colors.white,
          );
          setState(() => _loading = false);
          return;
        }
      }

      Fluttertoast.showToast(msg: 'Profile image updated successfully!');
      setState(() {
        _loading = false;
        _profileImageUrl = DateTime.now().millisecondsSinceEpoch.toString();
      });
    } catch (e) {
      Fluttertoast.showToast(
        msg: 'Error: $e',
        backgroundColor: Colors.red,
        textColor: Colors.white,
      );
      setState(() => _loading = false);
    }
  }

  void _showEditProfileDialog(BuildContext context, int userId) {
    final nameController = TextEditingController();
    final emailController = TextEditingController();
    final phoneController = TextEditingController();
    final addressController = TextEditingController();

    showDialog(
      context: context,
      builder: (context) {
        return AlertDialog(
          title: const Text('Edit Profile'),
          content: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              TextField(
                controller: nameController,
                decoration: const InputDecoration(labelText: 'Full Name'),
              ),
              TextField(
                controller: emailController,
                decoration: const InputDecoration(labelText: 'Email'),
                keyboardType: TextInputType.emailAddress,
              ),
              TextField(
                controller: phoneController,
                decoration: const InputDecoration(labelText: 'Phone'),
                keyboardType: TextInputType.phone,
              ),
              TextField(
                controller: addressController,
                decoration: const InputDecoration(labelText: 'Address'),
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
                // TODO: Implement update profile API
                Navigator.pop(context);
                Fluttertoast.showToast(msg: 'Profile update coming soon');
              },
              child: const Text('Save'),
            ),
          ],
        );
      },
    );
  }

  void _showChangePasswordDialog(BuildContext context, int userId) {
    final oldPasswordController = TextEditingController();
    final newPasswordController = TextEditingController();

    showDialog(
      context: context,
      builder: (context) {
        return AlertDialog(
          title: const Text('Change Password'),
          content: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              TextField(
                controller: oldPasswordController,
                obscureText: true,
                decoration: const InputDecoration(labelText: 'Old Password'),
              ),
              const SizedBox(height: 8),
              TextField(
                controller: newPasswordController,
                obscureText: true,
                decoration: const InputDecoration(labelText: 'New Password'),
              ),
            ],
          ),
          actions: [
            TextButton(
              onPressed: () => Navigator.pop(context),
              child: const Text('Cancel'),
            ),
            TextButton(
              onPressed: () async {
                // TODO: Implement change password API
                Navigator.pop(context);
                Fluttertoast.showToast(msg: 'Password change coming soon');
              },
              child: const Text('Update'),
            ),
          ],
        );
      },
    );
  }
}
