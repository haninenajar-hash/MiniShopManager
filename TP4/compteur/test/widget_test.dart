import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';

import 'package:compteur/main.dart';

void main() {
  testWidgets('Le compteur passe de 0 à 3 après 3 clics', (WidgetTester tester) async {
    await tester.pumpWidget(const MyApp());

    // Au démarrage le compteur vaut 0
    expect(find.text('Flutter Demo Home Page'), findsOneWidget);
    expect(find.text('0'), findsOneWidget);

    // Trois appuis sur le bouton "+"
    for (int i = 0; i < 3; i++) {
      await tester.tap(find.byIcon(Icons.add));
      await tester.pump();
    }

    expect(find.text('0'), findsNothing);
    expect(find.text('3'), findsOneWidget);
  });
}
