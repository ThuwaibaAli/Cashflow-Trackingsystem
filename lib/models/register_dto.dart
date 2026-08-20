class RegisterDto {
  final String username;
  final String email;
  final String phone;
  final String fullName;
  final String address;
  final String password;
  final String gender;

  RegisterDto({
    required this.username,
    required this.email,
    required this.phone,
    required this.fullName,
    required this.address,
    required this.password,
    required this.gender,
  });

  Map<String, dynamic> toJson() => {
    'username': username,
    'email': email,
    'phone': phone,
    'fullName': fullName,
    'address': address,
    'password': password,
    'gender': gender,
  };
}