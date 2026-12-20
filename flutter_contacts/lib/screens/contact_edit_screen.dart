import 'package:flutter/material.dart';
import '../data/contact.dart';
import '../data/contact_repository.dart';

class ContactEditScreen extends StatefulWidget {
  final int? contactId;
  const ContactEditScreen({super.key, this.contactId});

  @override
  State<ContactEditScreen> createState() => _ContactEditScreenState();
}

class _ContactEditScreenState extends State<ContactEditScreen> {
  final _name = TextEditingController();
  final _phone = TextEditingController();
  final _email = TextEditingController();
  bool _favorite = false;
  String? _nameError;
  String? _phoneError;

  @override
  void initState() {
    super.initState();
    final id = widget.contactId;
    if (id != null) _load(id);
  }

  @override
  void dispose() {
    _name.dispose();
    _phone.dispose();
    _email.dispose();
    super.dispose();
  }

  Future<void> _load(int id) async {
    final contact = await contactRepository.getById(id);
    if (contact == null || !mounted) return;
    setState(() {
      _name.text = contact.name;
      _phone.text = contact.phone;
      _email.text = contact.email;
      _favorite = contact.isFavorite;
    });
  }

  Future<void> _save() async {
    final name = _name.text.trim();
    final phone = _phone.text.trim();
    setState(() {
      _nameError = name.isEmpty ? 'Name is required' : null;
      _phoneError = phone.isEmpty ? 'Phone is required' : null;
    });
    if (name.isEmpty || phone.isEmpty) return;
    final id = widget.contactId;
    if (id == null) {
      await contactRepository.insert(Contact(
        name: name,
        phone: phone,
        email: _email.text.trim(),
        isFavorite: _favorite,
      ));
    } else {
      await contactRepository.update(Contact(
        id: id,
        name: name,
        phone: phone,
        email: _email.text.trim(),
        isFavorite: _favorite,
      ));
    }
    if (mounted) Navigator.pop(context);
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: Text(widget.contactId == null ? 'New contact' : 'Edit contact')),
      body: ListView(
        padding: const EdgeInsets.all(16),
        children: [
          TextField(controller: _name, decoration: InputDecoration(labelText: 'Name', errorText: _nameError)),
          TextField(controller: _phone, decoration: InputDecoration(labelText: 'Phone', errorText: _phoneError), keyboardType: TextInputType.phone),
          TextField(controller: _email, decoration: const InputDecoration(labelText: 'Email'), keyboardType: TextInputType.emailAddress),
          SwitchListTile(title: const Text('Favorite'), value: _favorite, onChanged: (v) => setState(() => _favorite = v)),
          const SizedBox(height: 16),
          FilledButton(onPressed: _save, child: const Text('Save')),
        ],
      ),
    );
  }
}
