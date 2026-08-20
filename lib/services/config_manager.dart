import 'package:flutter/material.dart';
import 'package:shared_preferences/shared_preferences.dart';
import '../utils/constants.dart';

class ConfigManager extends ChangeNotifier {
  static const String _baseUrlKey = 'base_url';
  String _baseUrl = AppConstants.baseUrl;

  String get baseUrl => _baseUrl;

  Future<void> load() async {
    final prefs = await SharedPreferences.getInstance();
    _baseUrl = prefs.getString(_baseUrlKey) ?? AppConstants.baseUrl;
    AppConstants.baseUrl = _baseUrl;
    notifyListeners();
  }

  Future<void> saveBaseUrl(String newBaseUrl) async {
    final prefs = await SharedPreferences.getInstance();
    _baseUrl = newBaseUrl;
    AppConstants.baseUrl = newBaseUrl;
    await prefs.setString(_baseUrlKey, newBaseUrl);
    notifyListeners();
  }
}
