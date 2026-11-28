import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';

import 'package:hello_world/main.dart';

void main() {
  testWidgets('Affiche le titre et le texte Hello World', (WidgetTester tester) async {
    await tester.pumpWidget(const MyApp());

    // La barre de titre et le texte centré sont affichés
    expect(find.text('Mon Premier Projet Flutter'), findsOneWidget);
    expect(find.text('Hello World !'), findsOneWidget);
    expect(find.byType(AppBar), findsOneWidget);
  });
}
