import 'package:dio/dio.dart';
import '../models/api_response.dart';
import '../models/register_dto.dart';
import '../models/login_dto.dart';
import '../utils/constants.dart';

String _baseUrl = AppConstants.baseUrl;

class ApiService {
  late Dio _dio;

  ApiService() {
    _dio = Dio(BaseOptions(baseUrl: _baseUrl));
  }

  void setBaseUrl(String url) {
    _baseUrl = url;
    _dio.options.baseUrl = url;
  }

  void setAuth({required String token, required int userId}) {
    _dio.options.headers['Y-Token'] = token;
    _dio.options.headers['X-User-Id'] = userId.toString();
  }

  void clearAuth() {
    _dio.options.headers.remove('Y-Token');
    _dio.options.headers.remove('X-User-Id');
  }

  void clearToken() {
    clearAuth();
  }

  Future<ApiResponse> login(LoginDto loginDto) async {
    try {
      final response = await _dio.post(
        '/api/users/login',
        data: loginDto.toJson(),
      );

      if (response.statusCode == 200) {
        return ApiResponse.fromJson(response.data);
      } else {
        return ApiResponse(
          success: false,
          message: 'Login failed: ${response.data['message']}',
          status: response.statusCode,
        );
      }
    } on DioException catch (e) {
      if (e.response != null) {
        // Server responded with error
        try {
          final errorData = e.response!.data;
          if (errorData is Map<String, dynamic>) {
            return ApiResponse.fromJson(errorData);
          } else {
            return ApiResponse(
              success: false,
              message: 'Login error: ${e.response?.data['message']}',
              status: e.response?.statusCode,
            );
          }
        } catch (_) {
          return ApiResponse(
            success: false,
            message: 'Login error: ${e.response?.data['message']}',
            status: e.response?.statusCode,
          );
        }
      } else {
        return ApiResponse(
          success: false,
          message: 'Network error: ${e.message}',
        );
      }
    } catch (e) {
      return ApiResponse(success: false, message: 'Unexpected error: $e');
    }
  }

  Future<ApiResponse> register(RegisterDto registerDto) async {
    try {
      final response = await _dio.post(
        '/api/users/register',
        data: registerDto.toJson(),
      );
      if (response.statusCode == 200 || response.statusCode == 201) {
        return ApiResponse.fromJson(response.data);
      } else {
        return ApiResponse(
          success: false,
          message: 'Registration failed: ${response.statusMessage}',
          status: response.statusCode,
        );
      }
    } on DioException catch (e) {
      if (e.response != null) {
        try {
          final errorData = e.response!.data;
          if (errorData is Map<String, dynamic>) {
            return ApiResponse.fromJson(errorData);
          } else {
            return ApiResponse(
              success: false,
              message: 'Registration error: ${e.response?.statusMessage}',
              status: e.response?.statusCode,
            );
          }
        } catch (_) {
          return ApiResponse(
            success: false,
            message: 'Registration error: ${e.response?.data}',
            status: e.response?.statusCode,
          );
        }
      } else {
        return ApiResponse(
          success: false,
          message: 'Network error: ${e.message}',
        );
      }
    } catch (e) {
      return ApiResponse(success: false, message: 'Unexpected error: $e');
    }
  }

  Future<ApiResponse> getUsers({
    required int currentUserId,
    int page = 0,
    int size = 50,
    String? fullName,
    String? status,
  }) async {
    try {
      final response = await _dio.get(
        '/api/users',
        queryParameters: {
          'userId': currentUserId,
          'page': page,
          'size': size,
          if (fullName != null && fullName.isNotEmpty) 'fullName': fullName,
          if (status != null && status.isNotEmpty) 'status': status,
        },
        options: Options(headers: {'X-User-Id': currentUserId}),
      );
      return ApiResponse.fromJson(response.data);
    } on DioException catch (e) {
      if (e.response?.data is Map<String, dynamic>) {
        return ApiResponse.fromJson(e.response!.data as Map<String, dynamic>);
      }
      return ApiResponse(success: false, message: 'Users error: ${e.message}');
    } catch (e) {
      return ApiResponse(success: false, message: 'Unexpected error: $e');
    }
  }

  Future<ApiResponse> changeUserStatus({
    required int currentUserId,
    required int userId,
    required String status,
  }) async {
    try {
      final response = await _dio.put(
        '/api/users/$userId/status',
        queryParameters: {'newStatus': status},
        options: Options(headers: {'X-User-Id': currentUserId}),
      );
      return ApiResponse.fromJson(response.data);
    } on DioException catch (e) {
      if (e.response?.data is Map<String, dynamic>) {
        return ApiResponse.fromJson(e.response!.data as Map<String, dynamic>);
      }
      return ApiResponse(success: false, message: 'Status error: ${e.message}');
    } catch (e) {
      return ApiResponse(success: false, message: 'Unexpected error: $e');
    }
  }
}
