import 'package:dio/dio.dart';
import 'package:flutter/material.dart';
import '../models/transaction.dart';
import '../models/transaction_summary.dart';
import '../models/api_response.dart';
import '../utils/constants.dart';

class TransactionService extends ChangeNotifier {
  final Dio _dio = Dio(
    BaseOptions(
      baseUrl: AppConstants.baseUrl,
      connectTimeout: const Duration(seconds: 30),
      receiveTimeout: const Duration(seconds: 30),
    ),
  );

  List<Transaction> _transactions = [];
  TransactionSummary? _summary;
  bool _loading = false;
  String? _error;

  List<Transaction> get transactions => _transactions;
  TransactionSummary? get summary => _summary;
  bool get loading => _loading;
  String? get error => _error;

  void setToken(String token) {
    _dio.options.headers['Y-Token'] = token;
  }

  void setUserId(int userId) {
    _dio.options.headers['X-User-Id'] = userId.toString();
  }

  void setAuth({required String token, required int userId}) {
    _dio.options.headers['Y-Token'] = token;
    _dio.options.headers['X-User-Id'] = userId.toString();
  }

  void setBaseUrl(String baseUrl) {
    _dio.options.baseUrl = baseUrl;
  }

  void clearToken() {
    _dio.options.headers.remove('Y-Token');
    _dio.options.headers.remove('X-User-Id');
  }

  Map<String, dynamic> _authHeaders(int userId) {
    final headers = <String, dynamic>{'X-User-Id': userId.toString()};
    if (_dio.options.headers.containsKey('Y-Token')) {
      headers['Y-Token'] = _dio.options.headers['Y-Token'];
    }
    return headers;
  }

  // Get filtered transactions with pagination
  Future<ApiResponse> getTransactions({
    int? userId,
    String? name,
    double? minAmount,
    double? maxAmount,
    String? type,
    String? dateRange,
    String? startDate,
    String? endDate,
    int page = 0,
    int size = 20,
    String sortBy = 'createAt',
    String sortDir = 'desc',
  }) async {
    try {
      _loading = true;
      notifyListeners();

      final queryParams = <String, dynamic>{};
      if (userId != null) queryParams['userId'] = userId;
      if (name != null && name.isNotEmpty) queryParams['name'] = name;
      if (minAmount != null) queryParams['minAmount'] = minAmount;
      if (maxAmount != null) queryParams['maxAmount'] = maxAmount;
      if (type != null) queryParams['type'] = type;
      if (dateRange != null && dateRange.isNotEmpty)
        queryParams['dateRange'] = dateRange;
      if (startDate != null) queryParams['startDate'] = startDate;
      if (endDate != null) queryParams['endDate'] = endDate;
      queryParams['page'] = page;
      queryParams['size'] = size;
      queryParams['sortBy'] = sortBy;
      queryParams['sortDir'] = sortDir;

      final response = await _dio.get(
        '/api/transactions',
        queryParameters: queryParams,
        options: userId == null ? null : Options(headers: _authHeaders(userId)),
      );

      _loading = false;

      if (response.statusCode == 200) {
        final apiResponse = ApiResponse.fromJson(response.data);
        if (apiResponse.success && apiResponse.data != null) {
          final data = apiResponse.data as Map<String, dynamic>;
          final content = data['content'] as List?;
          if (content != null) {
            final loaded = content
                .map((json) => Transaction.fromJson(json))
                .toList();
            _transactions = page == 0 ? loaded : [..._transactions, ...loaded];
          }
          notifyListeners();
          return apiResponse;
        }
        return apiResponse;
      }
      return ApiResponse(
        success: false,
        message: 'Failed to load transactions',
      );
    } catch (e) {
      _loading = false;
      _error = e.toString();
      notifyListeners();
      return ApiResponse(success: false, message: 'Error: $e');
    }
  }

  // Get transaction summary
  Future<ApiResponse> getSummary({
    int? userId,
    String? name,
    int? id,
    String? dateRange,
    String? startDate,
    String? endDate,
  }) async {
    try {
      final queryParams = <String, dynamic>{};
      if (userId != null) queryParams['userId'] = userId;
      if (name != null && name.isNotEmpty) queryParams['name'] = name;
      if (id != null) queryParams['id'] = id;
      if (dateRange != null && dateRange.isNotEmpty)
        queryParams['dateRange'] = dateRange;
      if (startDate != null) queryParams['startDate'] = startDate;
      if (endDate != null) queryParams['endDate'] = endDate;

      final response = await _dio.get(
        '/api/transactions/summary',
        queryParameters: queryParams,
        options: userId == null ? null : Options(headers: _authHeaders(userId)),
      );

      if (response.statusCode == 200) {
        final apiResponse = ApiResponse.fromJson(response.data);
        if (apiResponse.success && apiResponse.data != null) {
          _summary = TransactionSummary.fromJson(
            apiResponse.data as Map<String, dynamic>,
          );
          notifyListeners();
        }
        return apiResponse;
      }
      return ApiResponse(success: false, message: 'Failed to load summary');
    } catch (e) {
      return ApiResponse(success: false, message: 'Error: $e');
    }
  }

  // Create or update transaction
  Future<ApiResponse> saveTransaction({
    required int userId,
    int? id,
    required String name,
    required double amount,
    required String type,
  }) async {
    try {
      final body = {
        if (id != null) 'id': id,
        'name': name,
        'amount': amount,
        'type': type,
      };

      final response = await _dio.post(
        '/api/transactions',
        data: body,
        options: Options(headers: _authHeaders(userId)),
      );

      if (response.statusCode == 200 || response.statusCode == 201) {
        return ApiResponse.fromJson(response.data);
      }
      return ApiResponse(success: false, message: 'Failed to save transaction');
    } on DioException catch (e) {
      if (e.response != null && e.response?.data is Map<String, dynamic>) {
        return ApiResponse.fromJson(e.response!.data as Map<String, dynamic>);
      }
      return ApiResponse(success: false, message: 'Error: ${e.message}');
    } catch (e) {
      return ApiResponse(success: false, message: 'Error: $e');
    }
  }

  // Delete transaction
  Future<ApiResponse> deleteTransaction({
    required int userId,
    required int transactionId,
  }) async {
    try {
      final response = await _dio.delete(
        '/api/transactions/$transactionId',
        queryParameters: {'catId': userId},
        options: Options(headers: _authHeaders(userId)),
      );

      if (response.statusCode == 200) {
        return ApiResponse.fromJson(response.data);
      }
      return ApiResponse(
        success: false,
        message: 'Failed to delete transaction',
      );
    } catch (e) {
      return ApiResponse(success: false, message: 'Error: $e');
    }
  }

  // Clear transactions
  void clear() {
    _transactions = [];
    _summary = null;
    _loading = false;
    _error = null;
    notifyListeners();
  }
}
