package org.telegram.ui.Components.glass;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RecordingCanvas;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.math.MathUtils;

import org.telegram.messenger.LiteMode;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.blur3.BlurredBackgroundDrawableViewFactory;
import org.telegram.ui.Components.blur3.drawable.BlurredBackgroundDrawable;
import org.telegram.ui.Components.blur3.drawable.color.BlurredBackgroundColorProviderThemed;
import org.telegram.utils.glass.source.GlassSourceColor;
import org.telegram.utils.glass.source.GlassSourceRenderNode;

public class GlassTabsView extends FrameLayout {

    public final LinearLayout linearLayout;

    public GlassTabsView(@NonNull Context context) {
        super(context);
        setPadding(dp(8), dp(8), dp(8), dp(8));

        linearLayout = new LinearLayout(context);
        linearLayout.setOrientation(LinearLayout.HORIZONTAL);
        addView(linearLayout, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));
    }

    private float lensVisibility;

    private final Rect lensBounds = new Rect();
    private final Rect lensBoundsForeground = new Rect();
    private final Paint lensPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    protected void setLensColor(int lensBackgroundColor, int lensForegroundColor) {
        int _lm = org.telegram.messenger.LiteMode.getTgProAnimMode();
        boolean _dk = org.telegram.ui.ActionBar.Theme.isCurrentThemeDark();
        if (_lm == 2) {
            int _b = androidx.core.graphics.ColorUtils.blendARGB(lensBackgroundColor, _dk ? 0xFF10151E : 0xFF000000, _dk ? 0.52f : 0.05f);
            lensPaint.setColor(androidx.core.graphics.ColorUtils.setAlphaComponent(_b, _dk ? 68 : Math.min(255, Math.max(android.graphics.Color.alpha(lensBackgroundColor), 48))));
        } else if (_lm == 1) {
            int _b = androidx.core.graphics.ColorUtils.blendARGB(lensBackgroundColor, _dk ? 0xFF121720 : 0xFF000000, _dk ? 0.42f : 0.04f);
            lensPaint.setColor(androidx.core.graphics.ColorUtils.setAlphaComponent(_b, _dk ? 60 : Math.min(255, Math.max(android.graphics.Color.alpha(lensBackgroundColor), 44))));
        } else {
            int _bl = androidx.core.graphics.ColorUtils.blendARGB(lensBackgroundColor, _dk ? 0xFF141A24 : 0xFF000000, _dk ? 0.36f : 0.04f); lensPaint.setColor(androidx.core.graphics.ColorUtils.setAlphaComponent(_bl, _dk ? 58 : Math.min(255, Math.max(android.graphics.Color.alpha(lensBackgroundColor), 40))));
        }
    }

    protected void setLensBounds(int l, int t, int r, int b) {
        lensBounds.set(l, t, r, b);
        checkBounds();
    }

    protected void setLensVisibility(float visibility) {
        lensVisibility = visibility;
        checkBounds();
    }

    private void checkBounds() {
        int _tm = org.telegram.messenger.LiteMode.getTgProAnimMode();
        int i = dp((_tm == 2 ? 15.0f : (_tm == 1 ? 11.0f : 7.5f)) * lensVisibility);
        lensBoundsForeground.set(lensBounds);
        lensBoundsForeground.inset(-i, -i);
    }


    private android.graphics.Paint tgProDomeGlowPaint;
    private android.graphics.Paint tgProDomeRimPaint;
    private final android.graphics.RectF tgProDomeRect = new android.graphics.RectF();
    private android.graphics.LinearGradient tgProDomeGrad;
    private final android.graphics.Matrix tgProDomeMatrix = new android.graphics.Matrix();
    private int tgProLastAccent = 0;

    @Override
    protected void dispatchDraw(@NonNull Canvas canvas) {
        int _gm = LiteMode.getTgProAnimMode();
        if (_gm >= 0 && !lensBoundsForeground.isEmpty() && lensBoundsForeground.width() > 4 && lensBoundsForeground.height() > 4) {
            boolean _dk = Theme.isCurrentThemeDark();
            int _accent = Theme.getColor(Theme.key_chats_actionBackground);
            if (tgProDomeRimPaint == null) {
                tgProDomeGlowPaint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
                tgProDomeGlowPaint.setStyle(android.graphics.Paint.Style.FILL);
                tgProDomeRimPaint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
                tgProDomeRimPaint.setStyle(android.graphics.Paint.Style.STROKE);
            }
            if (tgProDomeGrad == null || tgProLastAccent != _accent) {
                tgProLastAccent = _accent;
                int _topGlow = androidx.core.graphics.ColorUtils.setAlphaComponent(
                        androidx.core.graphics.ColorUtils.blendARGB(_accent, 0xFF7DD3FC, 0.52f), 112);
                int _midGlow = androidx.core.graphics.ColorUtils.setAlphaComponent(androidx.core.graphics.ColorUtils.blendARGB(_accent, 0xFF38BDF8, 0.38f), 64);
                int _botGlow = androidx.core.graphics.ColorUtils.setAlphaComponent(_accent, 28);
                tgProDomeGrad = new android.graphics.LinearGradient(
                        0f, 0f, 0f, 1f,
                        new int[]{_topGlow, _midGlow, _botGlow},
                        new float[]{0f, 0.45f, 1f},
                        android.graphics.Shader.TileMode.CLAMP
                );
                tgProDomeGlowPaint.setShader(tgProDomeGrad);
            }
            float _vis = Math.max(0.76f, lensVisibility);
            float _sw = org.telegram.messenger.AndroidUtilities.dpf2(_gm == 2 ? (0.95f + 0.40f * lensVisibility) : 0.85f);
            float _padX = org.telegram.messenger.AndroidUtilities.dpf2(1.5f);
            tgProDomeRect.set(
                    Math.max(_padX, lensBoundsForeground.left + _sw * 0.5f),
                    lensBoundsForeground.top + _sw * 0.5f,
                    Math.min(getWidth() - _padX, lensBoundsForeground.right - _sw * 0.5f),
                    lensBoundsForeground.bottom - _sw * 0.5f
            );
            float _rad = tgProDomeRect.height() * 0.5f;
            tgProDomeMatrix.setScale(1f, Math.max(1f, tgProDomeRect.height()));
            tgProDomeMatrix.postTranslate(0f, tgProDomeRect.top);
            tgProDomeGrad.setLocalMatrix(tgProDomeMatrix);
            tgProDomeGlowPaint.setAlpha(Math.round((_gm == 2 ? 250 : (_gm == 1 ? 165 : 120)) * _vis));
            canvas.drawRoundRect(tgProDomeRect, _rad, _rad, tgProDomeGlowPaint);

            tgProDomeRimPaint.setStrokeWidth(_sw);
            int _rimColor = _dk
                    ? androidx.core.graphics.ColorUtils.blendARGB(0xFFFFFFFF, _accent, 0.25f)
                    : androidx.core.graphics.ColorUtils.blendARGB(0xFF000000, _accent, 0.35f);
            tgProDomeRimPaint.setColor(androidx.core.graphics.ColorUtils.setAlphaComponent(
                    _rimColor, Math.round((_gm == 2 ? 215 : (_gm == 1 ? 130 : 95)) * _vis)));
            canvas.drawRoundRect(tgProDomeRect, _rad, _rad, tgProDomeRimPaint);
        }
        super.dispatchDraw(canvas);
    }
}