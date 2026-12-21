import 'dart:io' show Platform;
import 'package:path/path.dart' as p;
import 'package:sqflite_common_ffi/sqflite_ffi.dart';

class ContactDatabase {
  static Database? _db;

  static Future<Database> instance() async {
    if (_db != null) return _db!;

    try {
      if (Platform.isWindows || Platform.isLinux || Platform.isMacOS) {
        sqfliteFfiInit();
        databaseFactory = databaseFactoryFfi;
      }
    } catch (_) {}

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
