import 'package:flutter/material.dart';
import 'package:url_launcher/url_launcher.dart';
import '../data/contact.dart';
import '../data/contact_repository.dart';
import 'contact_edit_screen.dart';

class ContactDetailScreen extends StatefulWidget {
  final int contactId;
  const ContactDetailScreen({super.key, required this.contactId});

  @override
  State<ContactDetailScreen> createState() => _ContactDetailScreenState();
}

class _ContactDetailScreenState extends State<ContactDetailScreen> {
  Contact? _contact;

  @override
  void initState() {
    super.initState();
    _load();
  }

  Future<void> _load() async {
    final contact = await contactRepository.getById(widget.contactId);
    if (mounted) setState(() => _contact = contact);
  }

  Future<void> _open(Uri uri) async {
    if (!await launchUrl(uri)) {
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          const SnackBar(content: Text('No app can handle that action')),
        );
      }
    }
  }

  @override
  Widget build(BuildContext context) {
    final contact = _contact;
    return Scaffold(
      appBar: AppBar(
        title: const Text('Contact'),
        actions: [
          if (contact != null)
            IconButton(
              onPressed: () async {
                await contactRepository.toggleFavorite(contact);
                _load();
              },
              icon: Icon(contact.isFavorite ? Icons.star : Icons.star_border),
            ),
        ],
      ),
      body: contact == null
          ? const Center(child: Text('Contact not found'))
          : Padding(
              padding: const EdgeInsets.all(16),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(contact.name, style: Theme.of(context).textTheme.headlineSmall),
                  const SizedBox(height: 8),
                  Text(contact.phone),
                  Text(contact.email.isEmpty ? 'No email' : contact.email),
                  const SizedBox(height: 16),
                  Wrap(
                    spacing: 8,
                    children: [
                      FilledButton(onPressed: () => _open(Uri.parse('tel:${contact.phone}')), child: const Text('Call')),
                      FilledButton(onPressed: () => _open(Uri.parse('sms:${contact.phone}')), child: const Text('SMS')),
                      OutlinedButton(
                        onPressed: () async {
                          await Navigator.push(
                            context,
                            MaterialPageRoute(
                              builder: (_) => ContactEditScreen(contactId: contact.id),
                            ),
                          );
                          _load();
                        },
                        child: const Text('Edit'),
                      ),
                      OutlinedButton(
                        onPressed: () async {
                          await contactRepository.delete(contact.id);
                          if (context.mounted) Navigator.pop(context);
                        },
                        child: const Text('Delete'),
                      ),
                    ],
                  ),
                ],
              ),
            ),
    );
  }
}
