class User {
  final int? id;
  final String? username;
  final String? email;
  final String? phone;
  final String? fullName;
  final String? address;
  final String? gender;
  final String? role;
  final String? status;

  User({
    this.id,
    this.username,
    this.email,
    this.phone,
    this.fullName,
    this.address,
    this.gender,
    this.role,
    this.status,
  });

  factory User.fromJson(Map<String, dynamic> json) {
    return User(
      id: json['id'],
      username: json['username'],
      email: json['email'],
      phone: json['phone'],
      fullName: json['fullName'],
      address: json['address'],
      gender: json['gender'],
      role: json['role'],
      status: json['status'],
    );
  }
}