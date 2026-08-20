class LoginDto {
  final String identity;
  final String password;

  LoginDto({required this.identity, required this.password});

  Map<String, dynamic> toJson() => {
    'identity': identity,
    'password': password,
  };
}