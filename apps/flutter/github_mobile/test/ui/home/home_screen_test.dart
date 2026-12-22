import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:github_mobile/routing/routes.dart';
import 'package:github_mobile/ui/core/themes/theme.dart';
import 'package:github_mobile/ui/home/widgets/home_screen.dart';
import 'package:github_mobile/ui/home/widgets/my_work_section.dart';
import 'package:go_router/go_router.dart';

Widget _wrap(Widget home) {
  return MaterialApp(theme: AppTheme.dark, home: home);
}

void main() {
  testWidgets('shows the app bar with title and four actions', (
    WidgetTester tester,
  ) async {
    await tester.pumpWidget(_wrap(const HomeScreen()));

    expect(find.widgetWithText(AppBar, 'Home'), findsOneWidget);
    expect(find.byIcon(Icons.search), findsOneWidget);
    expect(find.byIcon(Icons.refresh), findsOneWidget);
    expect(find.byIcon(Icons.add_circle_outline), findsOneWidget);
    expect(find.byTooltip('Account'), findsOneWidget);
  });

  testWidgets('lists the seven My Work rows in order', (tester) async {
    await tester.pumpWidget(_wrap(const HomeScreen()));

    final labels = [
      'Issues',
      'Pull Requests',
      'Discussions',
      'Projects',
      'Top Repositories',
      'Organizations',
      'Starred',
    ];
    for (final label in labels) {
      expect(find.text(label), findsOneWidget);
    }
    expect(
      tester
          .widgetList<MyWorkRow>(find.byType(MyWorkRow))
          .map((row) => row.item.label),
      labels,
    );
  });

  testWidgets('renders the Favorites and Shortcuts empty states', (
    tester,
  ) async {
    await tester.pumpWidget(_wrap(const HomeScreen()));

    expect(find.text('Favorites'), findsOneWidget);
    expect(
      find.text(
        'Add favorite repositories for quick access at any time, without '
        'having to search',
      ),
      findsOneWidget,
    );
    expect(find.text('ADD FAVORITES'), findsOneWidget);

    await tester.scrollUntilVisible(find.text('GET STARTED'), 200);

    expect(find.text('Shortcuts'), findsOneWidget);
    expect(find.text('The things you need, one tap away'), findsOneWidget);
    expect(
      find.text(
        'Fast access your lists of Issues, Pull Requests, or Discussions',
      ),
      findsOneWidget,
    );
    expect(find.text('GET STARTED'), findsOneWidget);
  });

  testWidgets('search action pushes the search route', (tester) async {
    final router = GoRouter(
      routes: [
        GoRoute(path: '/', builder: (_, _) => const HomeScreen()),
        GoRoute(path: Routes.search, builder: (_, _) => const Text('Search')),
      ],
    );
    await tester.pumpWidget(
      MaterialApp.router(theme: AppTheme.dark, routerConfig: router),
    );
    await tester.tap(find.byIcon(Icons.search));
    await tester.pumpAndSettle();

    expect(find.text('Search'), findsOneWidget);
  });
}
