import 'package:flutter/material.dart';
import 'screens/contact_list_screen.dart';

void main() {
  runApp(const FlutterContactsApp());
}

class FlutterContactsApp extends StatelessWidget {
  const FlutterContactsApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'Flutter Contacts',
      theme: ThemeData(colorScheme: ColorScheme.fromSeed(seedColor: const Color(0xFF1565C0))),
      home: const ContactListScreen(),
    );
  }
}
