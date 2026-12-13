package org.pc.helper;

import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.TextView;

/**
 * debug/w30-check: the test keyboard of {@link Ime} with a plain view 280 dp tall (no keys), so that the
 * keyboard takes the bottom of the screen like a real one; the letters and the action key come by broadcast.
 */
public class ImeKb extends Ime {
    @Override
    public View onCreateInputView() {
        TextView v = new TextView(this);
        int h = (int) (280 * getResources().getDisplayMetrics().density);
        v.setText("PC test keyboard (280 dp)");
        v.setGravity(Gravity.CENTER);
        v.setTextColor(Color.WHITE);
        v.setBackgroundColor(0xFF5E6A71);
        v.setMinHeight(h);
        v.setMinimumHeight(h);
        return v;
    }

    @Override
    public boolean onEvaluateInputViewShown() {
        return true;
    }
}
