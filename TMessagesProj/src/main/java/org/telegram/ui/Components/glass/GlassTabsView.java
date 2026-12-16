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
            lensPaint.setColor(lensBackgroundColor);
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
        int i = dp((_tm == 2 ? 12.5f : (_tm == 1 ? 8.5f : 5.5f)) * lensVisibility);
        lensBoundsForeground.set(lensBounds);
        lensBoundsForeground.inset(-i, -i);
    }

}
