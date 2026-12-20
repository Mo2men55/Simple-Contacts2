import 'package:flutter/material.dart';
import '../data/contact.dart';
import '../data/contact_repository.dart';
import 'contact_detail_screen.dart';
import 'contact_edit_screen.dart';

class ContactListScreen extends StatefulWidget {
  const ContactListScreen({super.key});

  @override
  State<ContactListScreen> createState() => _ContactListScreenState();
}

class _ContactListScreenState extends State<ContactListScreen> {
  final _query = TextEditingController();
  List<Contact> _contacts = [];

  @override
  void initState() {
    super.initState();
    _reload();
  }

  @override
  void dispose() {
    _query.dispose();
    super.dispose();
  }

  Future<void> _reload() async {
    await contactRepository.seedIfEmpty();
    final rows = await contactRepository.search(_query.text);
    if (mounted) setState(() => _contacts = rows);
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Flutter Contacts')),
      body: Column(
        children: [
          Padding(
            padding: const EdgeInsets.all(12),
            child: TextField(
              controller: _query,
              decoration: const InputDecoration(
                labelText: 'Search name or phone',
                prefixIcon: Icon(Icons.search),
              ),
              onChanged: (_) => _reload(),
            ),
          ),
          Expanded(
            child: _contacts.isEmpty
                ? const Center(child: Text('No contacts'))
                : ListView.builder(
                    itemCount: _contacts.length,
                    itemBuilder: (context, index) {
                      final contact = _contacts[index];
                      return ListTile(
                        title: Text(contact.name),
                        subtitle: Text(contact.phone),
                        trailing: Icon(contact.isFavorite ? Icons.star : Icons.star_border),
                        onTap: () async {
                          await Navigator.push(
                            context,
                            MaterialPageRoute(
                              builder: (_) => ContactDetailScreen(contactId: contact.id),
                            ),
                          );
                          _reload();
                        },
                      );
                    },
                  ),
          ),
        ],
      ),
      floatingActionButton: FloatingActionButton(
        onPressed: () async {
          await Navigator.push(
            context,
            MaterialPageRoute(builder: (_) => const ContactEditScreen()),
          );
          _reload();
        },
        child: const Icon(Icons.add),
      ),
    );
  }
}
