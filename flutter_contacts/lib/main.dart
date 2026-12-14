import 'package:flutter/material.dart';
import 'data/contact.dart';
import 'data/contact_repository.dart';

void main() {
  runApp(const FlutterContactsApp());
}

class FlutterContactsApp extends StatelessWidget {
  const FlutterContactsApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'Flutter Contacts',
      home: const _SeededList(),
    );
  }
}

class _SeededList extends StatefulWidget {
  const _SeededList();

  @override
  State<_SeededList> createState() => _SeededListState();
}

class _SeededListState extends State<_SeededList> {
  List<Contact> contacts = [];

  @override
  void initState() {
    super.initState();
    _load();
  }

  Future<void> _load() async {
    await contactRepository.seedIfEmpty();

    final rows = await contactRepository.search('');

    if (mounted) {
      setState(() => contacts = rows);
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('Flutter Contacts'),
      ),
      body: ListView(
        children: [
          for (final contact in contacts)
            ListTile(
              title: Text(contact.name),
              subtitle: Text(contact.phone),
              trailing: Icon(
                contact.isFavorite ? Icons.star : Icons.star_border,
              ),
            ),
        ],
      ),
    );
  }
}