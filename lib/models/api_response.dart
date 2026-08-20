class ApiResponse {
  final bool success;
  final String message;
  final dynamic data;
  final String? token;
  final int? status;
  final bool? expiredToken;

  ApiResponse({
    required this.success,
    required this.message,
    this.data,
    this.token,
    this.status,
    this.expiredToken,
  });

  factory ApiResponse.fromJson(Map<String, dynamic> json) {
    return ApiResponse(
      success: json['success'] ?? false,
      message: json['message'] ?? '',
      data: json['data'] ?? [],
      token: json['token'],
      status: json['status'],
      expiredToken: json['expiredToken'],
    );
  }
}