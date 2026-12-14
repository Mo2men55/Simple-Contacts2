import 'package:sqflite/sqflite.dart';
import 'contact.dart';
import 'contact_database.dart';

final contactRepository = ContactRepository();

class ContactRepository {
  Future<Database> get _db => ContactDatabase.instance();

  Future<void> seedIfEmpty() async {
    final db = await _db;

    final count = Sqflite.firstIntValue(
      await db.rawQuery('SELECT COUNT(*) FROM contacts'),
    );

    if (count != null && count > 0) return;

    await insert(
      const Contact(
        name: 'Ada Lovelace',
        phone: '01001112222',
        email: 'ada@example.com',
      ),
    );

    await insert(
      const Contact(
        name: 'Alan Turing',
        phone: '01003334444',
        isFavorite: true,
      ),
    );
  }

  Future<List<Contact>> search(String query) async {
    final db = await _db;
    final trimmed = query.trim();

    final rows = await db.query(
      'contacts',
      where: trimmed.isEmpty ? null : 'name LIKE ? OR phone LIKE ?',
      whereArgs: trimmed.isEmpty
          ? null
          : ['%$trimmed%', '%$trimmed%'],
      orderBy: 'isFavorite DESC, name COLLATE NOCASE ASC',
    );

    return rows.map(Contact.fromMap).toList();
  }

  Future<Contact?> getById(int id) async {
    final db = await _db;

    final rows = await db.query(
      'contacts',
      where: 'id = ?',
      whereArgs: [id],
      limit: 1,
    );

    if (rows.isEmpty) return null;

    return Contact.fromMap(rows.first);
  }

  Future<int> insert(Contact contact) async {
    final db = await _db;

    return db.insert(
      'contacts',
      contact.toMap(includeId: false),
    );
  }

  Future<void> update(Contact contact) async {
    final db = await _db;

    await db.update(
      'contacts',
      contact.toMap(),
      where: 'id = ?',
      whereArgs: [contact.id],
    );
  }

  Future<void> delete(int id) async {
    final db = await _db;

    await db.delete(
      'contacts',
      where: 'id = ?',
      whereArgs: [id],
    );
  }

  Future<void> toggleFavorite(Contact contact) async {
    await update(
      contact.copyWith(isFavorite: !contact.isFavorite),
    );
  }
}