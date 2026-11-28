package com.youlong.shield;

import android.app.Activity;
import android.view.ViewGroup;
import android.widget.ScrollView;

public class DeleteActivity extends Activity {
    @Override
    protected void onCreate(android.os.Bundle b) {
        super.onCreate(b);
        String pkg = getIntent().getStringExtra("pkg");
        if (pkg == null) pkg = "";
        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(android.graphics.Color.parseColor("#F4F6F7"));
        sv.addView(new DeleteView(this, pkg), new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        setContentView(sv);
    }
}
