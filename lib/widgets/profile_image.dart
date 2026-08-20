import 'package:flutter/material.dart';

class ProfileImage extends StatelessWidget {
  final int userId;
  final double size;

  const ProfileImage({
    super.key,
    required this.userId,
    this.size = 40,
  });

  @override
  Widget build(BuildContext context) {
    return CircleAvatar(
      radius: size / 2,
      backgroundColor: Colors.grey[300],
      child: Icon(
        Icons.person,
        size: size * 0.6,
        color: Colors.grey[600],
      ),
    );
  }
}
