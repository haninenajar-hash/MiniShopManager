import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';

import 'package:minishop_manager/added_list.dart';
import 'package:minishop_manager/main.dart';

void main() {
  // La liste est globale : on la remet à zéro avant chaque test
  setUp(() => addedProducts.clear());

  testWidgets('Le catalogue affiche les 5 produits imposés', (WidgetTester tester) async {
    await tester.pumpWidget(const MiniShopApp());

    expect(find.text('Catalogue MiniShop'), findsOneWidget);
    for (final nom in ['Téléphone', 'Casque Bluetooth', 'Montre connectée', 'Chargeur USB', 'Clavier Sans Fil']) {
      expect(find.text(nom), findsOneWidget);
    }
    expect(find.text('1200.0 DT'), findsOneWidget);
  });

  testWidgets('Ajout, consultation puis vidage de la liste', (WidgetTester tester) async {
    await tester.pumpWidget(const MiniShopApp());

    // Clic sur deux produits : ajout + SnackBar
    await tester.tap(find.text('Téléphone'));
    await tester.pump();
    expect(find.text('Produit ajouté : Téléphone'), findsOneWidget);
    await tester.tap(find.text('Chargeur USB'));
    await tester.pump();
    expect(addedProducts.length, 2);

    // Icône panier de l'AppBar : page des produits ajoutés
    await tester.tap(find.byIcon(Icons.shopping_cart));
    await tester.pumpAndSettle();
    expect(find.text('Produits ajoutés'), findsOneWidget);
    expect(find.text('Téléphone'), findsOneWidget);
    expect(find.text('Chargeur USB'), findsOneWidget);

    // Attendre la fin des 2 SnackBars "Produit ajouté" (1 s chacun, affichés l'un après l'autre)
    // qui recouvrent le bas de l'écran
    for (int i = 0; i < 5; i++) {
      await tester.pump(const Duration(seconds: 1));
    }
    await tester.pumpAndSettle();

    // Bouton "Vider la liste" : liste vide + message + SnackBar
    await tester.tap(find.text('Vider la liste'));
    await tester.pump();
    expect(addedProducts, isEmpty);
    expect(find.text('Aucun produit ajouté pour le moment'), findsOneWidget);
    expect(find.text('Liste vidée'), findsOneWidget);

    // Retour au catalogue
    await tester.pageBack();
    await tester.pumpAndSettle();
    expect(find.text('Catalogue MiniShop'), findsOneWidget);
  });
}
