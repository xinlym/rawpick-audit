package cn.mccv.rawpick;

import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.view.View;

/** Small, density-independent studio marks and surfaces. */
final class Studio {
    static final int INK = 0xff202723, MUTED = 0xff626c67, TEAL = 0xff006d61,
            PAPER = 0xfff4f3ef, WHITE = Color.WHITE, LINE = 0xffdedfd9,
            MINT = 0xffe2f3ed, TRACK = 0xffeeefea;
    static final int[] STATUS = {TEAL, 0xffad3832, 0xff90510b};
    static final int[] TINT = {MINT, 0xfffcebe7, 0xfffcf0d9};

    static GradientDrawable surface(int fill, int radius, int edge) {
        GradientDrawable shape = new GradientDrawable();
        shape.setCornerRadius(radius);
        shape.setColor(fill);
        if (edge != 0) shape.setStroke(1, edge);
        return shape;
    }

    static StateListDrawable control(int fill, int radius, int edge) {
        StateListDrawable states = new StateListDrawable();
        boolean main = fill == TEAL;
        states.addState(new int[]{android.R.attr.state_pressed},
                surface(main ? 0xff004d44 : 0xffcae7de, radius, edge));
        GradientDrawable focus = surface(main ? 0xff005349 : MINT, radius, 0);
        focus.setStroke(Math.max(2, radius / 5), main ? 0xff69dfc7 : TEAL);
        states.addState(new int[]{android.R.attr.state_focused}, focus);
        states.addState(new int[]{android.R.attr.state_selected}, surface(WHITE, radius, LINE));
        states.addState(new int[0], surface(fill, radius, edge));
        return states;
    }

    enum Mark { BRAND, EMPTY, PHOTO, ARCHIVE, DOWN }

    static final class Symbol extends View {
        final Mark mark;
        final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        final Path path = new Path();

        Symbol(Context context, Mark mark) {
            super(context);
            this.mark = mark;
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            if (mark == Mark.PHOTO) {
                path.moveTo(4, 23); path.lineTo(11, 18); path.lineTo(15, 21);
                path.lineTo(21, 14); path.lineTo(29, 22);
            } else if (mark == Mark.DOWN) {
                path.moveTo(6, 11); path.lineTo(16, 21); path.lineTo(26, 11);
            } else {
                path.moveTo(16, 7); path.lineTo(23, 11); path.lineTo(18, 11);
                path.lineTo(13, 15); path.close();
            }
        }

        @Override protected void onDraw(Canvas canvas) {
            canvas.save();
            canvas.scale(getWidth() / 32f, getHeight() / 32f);
            paint.setColor(TEAL);
            paint.setStrokeWidth(2);
            paint.setStyle(Paint.Style.STROKE);
            if (mark == Mark.PHOTO) {
                canvas.drawRoundRect(3, 5, 29, 27, 5, 5, paint);
                canvas.drawPath(path, paint);
                paint.setStyle(Paint.Style.FILL);
                canvas.drawCircle(10, 12, 2.5f, paint);
            } else if (mark == Mark.ARCHIVE) {
                canvas.drawRoundRect(3, 5, 29, 12, 3, 3, paint);
                canvas.drawRect(5, 12, 27, 27, paint);
                canvas.drawLine(13, 17, 19, 17, paint);
            } else if (mark == Mark.DOWN) {
                canvas.drawPath(path, paint);
            } else {
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(mark == Mark.BRAND ? TEAL : MINT);
                canvas.drawRoundRect(0, 0, 32, 32, 9, 9, paint);
                paint.setColor(mark == Mark.BRAND ? WHITE : TEAL);
                paint.setStrokeWidth(1.5f);
                for (int i = 0; i < 4; i++) {
                    canvas.drawLine(6, 10, 6, 6, paint);
                    canvas.drawLine(6, 6, 10, 6, paint);
                    canvas.rotate(90, 16, 16);
                }
                for (int i = 0; i < 6; i++) {
                    canvas.drawPath(path, paint);
                    canvas.rotate(60, 16, 16);
                }
            }
            canvas.restore();
        }
    }

    static final class Meter extends View {
        final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        Audit.Report report;
        Meter(Context context) { super(context); }
        @Override protected void onDraw(Canvas canvas) {
            if (report == null || report.count(0) == 0) return;
            float left = 0;
            int sum = 0;
            for (int i = 0; i < 3; i++) {
                sum += report.count(i + 1);
                float right = getWidth() * ((float) sum / report.count(0));
                paint.setColor(STATUS[i]);
                canvas.drawRect(left, 0, right, getHeight(), paint);
                left = right;
            }
        }
    }
}
