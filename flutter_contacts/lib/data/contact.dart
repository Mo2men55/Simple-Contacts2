class Contact {
  final int id;
  final String name;
  final String phone;
  final String email;
  final bool isFavorite;

  const Contact({
    this.id = 0,
    required this.name,
    required this.phone,
    this.email = '',
    this.isFavorite = false,
  });

  factory Contact.fromMap(Map<String, Object?> map) {
    return Contact(
      id: map['id'] as int,
      name: map['name'] as String,
      phone: map['phone'] as String,
      email: (map['email'] as String?) ?? '',
      isFavorite: (map['isFavorite'] as int? ?? 0) == 1,
    );
  }

  Map<String, Object?> toMap({bool includeId = true}) {
    final map = <String, Object?>{
      'name': name,
      'phone': phone,
      'email': email,
      'isFavorite': isFavorite ? 1 : 0,
    };

    if (includeId && id != 0) {
      map['id'] = id;
    }

    return map;
  }

  Contact copyWith({
    int? id,
    String? name,
    String? phone,
    String? email,
    bool? isFavorite,
  }) {
    return Contact(
      id: id ?? this.id,
      name: name ?? this.name,
      phone: phone ?? this.phone,
      email: email ?? this.email,
      isFavorite: isFavorite ?? this.isFavorite,
    );
  }
}