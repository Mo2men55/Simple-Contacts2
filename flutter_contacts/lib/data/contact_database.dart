import 'package:path/path.dart' as p;
import 'package:sqflite/sqflite.dart';

class ContactDatabase {
  static Database? _db;

  static Future<Database> instance() async {
    if (_db != null) return _db!;

    final dir = await getDatabasesPath();

    _db = await openDatabase(
      p.join(dir, 'flutter_contacts.db'),
      version: 1,
      onCreate: (db, version) async {
        await db.execute('''
          CREATE TABLE contacts (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            name TEXT NOT NULL,
            phone TEXT NOT NULL,
            email TEXT NOT NULL DEFAULT '',
            isFavorite INTEGER NOT NULL DEFAULT 0
          )
        ''');
      },
    );

    return _db!;
  }
}