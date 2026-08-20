import 'package:flutter/material.dart';
import 'package:shared_preferences/shared_preferences.dart';

class TokenManager extends ChangeNotifier {
  static const String _tokenKey = 'user_token';
  static const String _userIdKey = 'user_id';
  static const String _userNameKey = 'user_name';
  static const String _userEmailKey = 'user_email';
  static const String _userPhoneKey = 'user_phone';
  static const String _userAddressKey = 'user_address';
  static const String _userRoleKey = 'user_role';

  String? _token;
  int? _userId;
  String? _userName;
  String? _userEmail;
  String? _userPhone;
  String? _userAddress;
  String? _userRole;

  TokenManager() {
    _loadFromStorage();
  }

  String? get token => _token;
  int? get userId => _userId;
  String? get userName => _userName;
  String? get userEmail => _userEmail;
  String? get userPhone => _userPhone;
  String? get userAddress => _userAddress;
  String? get userRole => _userRole;
  bool get isAdmin => _userRole == 'admin';

  bool isLoggedIn() {
    return _token != null && _token!.isNotEmpty;
  }

  Future<void> saveToken(
    String token,
    int userId, {
    String? userName,
    String? email,
    String? phone,
    String? address,
    String? role,
  }) async {
    _token = token;
    _userId = userId;
    _userName = userName;
    _userEmail = email;
    _userPhone = phone;
    _userAddress = address;
    _userRole = role;

    final prefs = await SharedPreferences.getInstance();
    await prefs.setString(_tokenKey, token);
    await prefs.setInt(_userIdKey, userId);
    if (userName != null) await prefs.setString(_userNameKey, userName);
    if (email != null) await prefs.setString(_userEmailKey, email);
    if (phone != null) await prefs.setString(_userPhoneKey, phone);
    if (address != null) await prefs.setString(_userAddressKey, address);
    if (role != null) await prefs.setString(_userRoleKey, role);
    notifyListeners();
  }

  Future<void> clearToken() async {
    _token = null;
    _userId = null;
    _userName = null;
    _userEmail = null;
    _userPhone = null;
    _userAddress = null;
    _userRole = null;

    final prefs = await SharedPreferences.getInstance();
    await prefs.remove(_tokenKey);
    await prefs.remove(_userIdKey);
    await prefs.remove(_userNameKey);
    await prefs.remove(_userEmailKey);
    await prefs.remove(_userPhoneKey);
    await prefs.remove(_userAddressKey);
    await prefs.remove(_userRoleKey);
    notifyListeners();
  }

  Future<void> _loadFromStorage() async {
    final prefs = await SharedPreferences.getInstance();
    _token = prefs.getString(_tokenKey);
    _userId = prefs.getInt(_userIdKey);
    _userName = prefs.getString(_userNameKey);
    _userEmail = prefs.getString(_userEmailKey);
    _userPhone = prefs.getString(_userPhoneKey);
    _userAddress = prefs.getString(_userAddressKey);
    _userRole = prefs.getString(_userRoleKey);
    notifyListeners();
  }
}
