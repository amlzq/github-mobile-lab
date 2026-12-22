import 'package:flutter/material.dart';

import '../../core/themes/colors.dart';
import '../view_models/home_viewmodel.dart';

/// Line glyph drawn inside a colored tile or circle for a [MyWorkItem].
///
/// Issues, Pull Requests and Projects have no close Material equivalent
/// and are painted by hand; the others map to Material line icons.
class WorkItemGlyph extends StatelessWidget {
  const WorkItemGlyph({
    super.key,
    required this.item,
    this.size = 16,
    this.color = AppColors.textPrimary,
  });

  final MyWorkItem item;
  final double size;
  final Color color;

  @override
  Widget build(BuildContext context) {
    final size = Size.square(this.size);

    return switch (item) {
      MyWorkItem.issues => CustomPaint(
        size: size,
        painter: _IssueOpenPainter(color),
      ),
      MyWorkItem.pullRequests => CustomPaint(
        size: size,
        painter: _PullRequestPainter(color),
      ),
      MyWorkItem.projects => CustomPaint(
        size: size,
        painter: _ProjectsPainter(color),
      ),
      MyWorkItem.discussions => Icon(
        Icons.insert_comment_outlined,
        size: this.size,
        color: color,
      ),
      MyWorkItem.topRepositories => Icon(
        Icons.menu_book_outlined,
        size: this.size,
        color: color,
      ),
      MyWorkItem.organizations => Icon(
        Icons.apartment_outlined,
        size: this.size,
        color: color,
      ),
      MyWorkItem.starred => Icon(
        Icons.star_outline,
        size: this.size,
        color: color,
      ),
    };
  }
}

/// Stroke width shared by the hand-painted glyphs.
double _stroke(double size) => size * 0.09;

/// Open issue: a circle with a filled dot in the center.
class _IssueOpenPainter extends CustomPainter {
  const _IssueOpenPainter(this.color);

  final Color color;

  @override
  void paint(Canvas canvas, Size size) {
    final center = size.center(Offset.zero);
    final radius = size.shortestSide * 0.36;

    canvas
      ..drawCircle(
        center,
        radius,
        Paint()
          ..color = color
          ..style = PaintingStyle.stroke
          ..strokeWidth = _stroke(size.shortestSide),
      )
      ..drawCircle(center, size.shortestSide * 0.11, Paint()..color = color);
  }

  @override
  bool shouldRepaint(_IssueOpenPainter oldDelegate) =>
      oldDelegate.color != color;
}

/// Pull request: two commits joined by a vertical line plus a curved
/// line leading to the head commit on the right.
class _PullRequestPainter extends CustomPainter {
  const _PullRequestPainter(this.color);

  final Color color;

  @override
  void paint(Canvas canvas, Size size) {
    final s = size.shortestSide;
    final stroke = Paint()
      ..color = color
      ..style = PaintingStyle.stroke
      ..strokeWidth = _stroke(s)
      ..strokeCap = StrokeCap.round;
    final fill = Paint()..color = color;
    final nodeRadius = s * 0.13;
    final top = Offset(s * 0.27, s * 0.25);
    final bottom = Offset(s * 0.27, s * 0.75);
    final head = Offset(s * 0.73, s * 0.75);

    canvas
      ..drawLine(top, bottom, stroke)
      ..drawPath(
        Path()
          ..moveTo(top.dx + nodeRadius, top.dy)
          ..cubicTo(s * 0.6, top.dy, head.dx, s * 0.45, head.dx, head.dy),
        stroke,
      )
      ..drawCircle(top, nodeRadius, fill)
      ..drawCircle(bottom, nodeRadius, fill)
      ..drawCircle(head, nodeRadius, fill);
  }

  @override
  bool shouldRepaint(_PullRequestPainter oldDelegate) =>
      oldDelegate.color != color;
}

/// Project (table): a frame split into a narrow column and two rows.
class _ProjectsPainter extends CustomPainter {
  const _ProjectsPainter(this.color);

  final Color color;

  @override
  void paint(Canvas canvas, Size size) {
    final s = size.shortestSide;
    final paint = Paint()
      ..color = color
      ..style = PaintingStyle.stroke
      ..strokeWidth = _stroke(s);
    final frame = Rect.fromLTWH(s * 0.1, s * 0.1, s * 0.8, s * 0.8);

    canvas
      ..drawRRect(
        RRect.fromRectAndRadius(frame, Radius.circular(s * 0.08)),
        paint,
      )
      ..drawLine(
        Offset(frame.left + frame.width * 0.4, frame.top),
        Offset(frame.left + frame.width * 0.4, frame.bottom),
        paint,
      )
      ..drawLine(
        Offset(frame.left + frame.width * 0.4, frame.center.dy),
        Offset(frame.right, frame.center.dy),
        paint,
      );
  }

  @override
  bool shouldRepaint(_ProjectsPainter oldDelegate) =>
      oldDelegate.color != color;
}

/// Deterministic pixel-art avatar in GitHub identicon style: a 5×5 grid
/// mirrored around the vertical axis.
///
/// The signed-in account is not modelled yet, so a fixed pattern is used
/// until account data is available.
class IdenticonAvatar extends StatelessWidget {
  const IdenticonAvatar({super.key, this.size = 18});

  final double size;

  /// Left three columns of the 5×5 grid; `1` marks a colored cell.
  static const _pattern = <List<int>>[
    [1, 0, 1],
    [1, 0, 1],
    [0, 1, 0],
    [0, 1, 1],
    [1, 0, 0],
  ];

  static const _background = Color(0xFFF0F0F0);
  static const _foreground = Color(0xFFB455D5);

  @override
  Widget build(BuildContext context) {
    return ClipOval(
      child: CustomPaint(
        size: Size.square(size),
        painter: const _IdenticonPainter(
          pattern: _pattern,
          background: _background,
          foreground: _foreground,
        ),
      ),
    );
  }
}

class _IdenticonPainter extends CustomPainter {
  const _IdenticonPainter({
    required this.pattern,
    required this.background,
    required this.foreground,
  });

  final List<List<int>> pattern;
  final Color background;
  final Color foreground;

  @override
  void paint(Canvas canvas, Size size) {
    canvas.drawRect(Offset.zero & size, Paint()..color = background);

    final cell = size.shortestSide / 5;
    final columns = pattern.first.length;
    final paint = Paint()..color = foreground;

    for (var row = 0; row < pattern.length; row++) {
      for (var col = 0; col < 5; col++) {
        final mirrored = col < columns ? col : 5 - 1 - col;
        if (pattern[row][mirrored] == 1) {
          canvas.drawRect(
            Rect.fromLTWH(col * cell, row * cell, cell, cell),
            paint,
          );
        }
      }
    }
  }

  @override
  bool shouldRepaint(_IdenticonPainter oldDelegate) =>
      oldDelegate.pattern != pattern ||
      oldDelegate.background != background ||
      oldDelegate.foreground != foreground;
}
