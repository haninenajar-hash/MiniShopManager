import 'package:flutter_test/flutter_test.dart';

import 'package:navigation_app/main.dart';

void main() {
  testWidgets('Navigation aller (push) et retour (pop)', (WidgetTester tester) async {
    await tester.pumpWidget(const MyApp());

    // Écran 1
    expect(find.text('Bienvenue dans Flutter'), findsOneWidget);

    // Clic sur le bouton : ouverture de l'écran 2
    await tester.tap(find.text('Aller à la page suivante'));
    await tester.pumpAndSettle();
    expect(find.text('Vous êtes sur le deuxième écran'), findsOneWidget);
    expect(find.text('Écran 2 : Message'), findsOneWidget);

    // Clic sur Retour : retour à l'écran 1
    await tester.tap(find.text('Retour'));
    await tester.pumpAndSettle();
    expect(find.text('Bienvenue dans Flutter'), findsOneWidget);
    expect(find.text('Vous êtes sur le deuxième écran'), findsNothing);
  });
}
