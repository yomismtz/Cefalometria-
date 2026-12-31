package com.cefalo.angulos;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.List;

/** Mobile player-card selector backed by the same offline 30-bird catalogue. */
public final class BirdSelectionActivity extends AppCompatActivity {
    private int dp(float value) { return (int)(value * getResources().getDisplayMetrics().density + .5f); }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        BirdPaletteCatalog.Palette active = BirdPaletteCatalog.selected(this);
        int accent = active == null ? Color.rgb(45,120,105) : active.color("primary", Color.rgb(45,120,105));
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(16),dp(18),dp(16),dp(24));
        page.setBackgroundColor(Color.rgb(247,248,246));
        scroll.addView(page);
        TextView heading = new TextView(this);
        heading.setText("ELIGE TU AVE");
        heading.setTextSize(24);
        heading.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        heading.setTextColor(Color.rgb(35,48,47));
        heading.setGravity(Gravity.CENTER);
        page.addView(heading,new LinearLayout.LayoutParams(-1,dp(48)));
        TextView intro = new TextView(this);
        intro.setText("Selecciona una tarjeta para aplicar su identidad visual. Toca el botón para escuchar su sonido.");
        intro.setTextSize(14);
        intro.setTextColor(Color.rgb(90,100,98));
        intro.setGravity(Gravity.CENTER);
        intro.setPadding(dp(8),0,dp(8),dp(18));
        page.addView(intro);
        List<BirdPaletteCatalog.Palette> birds = BirdPaletteCatalog.all(this);
        for (int start=0; start<birds.size(); start+=2) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int col=0; col<2 && start+col<birds.size(); col++) {
                BirdPaletteCatalog.Palette bird=birds.get(start+col);
                LinearLayout card=new LinearLayout(this);
                card.setOrientation(LinearLayout.VERTICAL);
                card.setGravity(Gravity.CENTER_HORIZONTAL);
                card.setPadding(dp(10),dp(12),dp(10),dp(12));
                GradientDrawable bg=new GradientDrawable();
                bg.setColor(Color.WHITE);
                bg.setCornerRadius(dp(18));
                bg.setStroke(dp(1), bird.color("border",0xFFD8DFDC));
                card.setBackground(bg);
                card.setElevation(dp(2));
                ImageView image=new ImageView(this);
                image.setImageResource(bird.birdDrawable);
                image.setScaleType(ImageView.ScaleType.FIT_CENTER);
                card.addView(image,new LinearLayout.LayoutParams(dp(112),dp(112)));
                TextView name=new TextView(this);
                name.setText(bird.name);
                name.setTextSize(16);
                name.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
                name.setTextColor(bird.color("text",0xFF293431));
                name.setGravity(Gravity.CENTER);
                name.setPadding(0,dp(6),0,dp(8));
                card.addView(name);
                LinearLayout swatches=new LinearLayout(this);
                swatches.setGravity(Gravity.CENTER);
                for(String color:bird.swatches){
                    View dot=new View(this);
                    GradientDrawable circle=new GradientDrawable();
                    try { circle.setColor(Color.parseColor(color)); } catch(Exception ignored) { circle.setColor(accent); }
                    circle.setShape(GradientDrawable.OVAL);
                    dot.setBackground(circle);
                    LinearLayout.LayoutParams dotLp=new LinearLayout.LayoutParams(dp(11),dp(11));
                    dotLp.setMargins(dp(2),0,dp(2),0);
                    swatches.addView(dot,dotLp);
                }
                card.addView(swatches);
                Button sound=new Button(this);
                sound.setText("▶ Escuchar");
                sound.setTextSize(11);
                sound.setAllCaps(false);
                sound.setOnClickListener(v -> BirdPaletteCatalog.play(this,bird));
                card.addView(sound,new LinearLayout.LayoutParams(-1,dp(42)));
                card.setOnClickListener(v -> {
                    BirdPaletteCatalog.select(this,bird);
                    BirdPaletteCatalog.play(this,bird);
                    setResult(RESULT_OK);
                    finish();
                });
                LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(0,-2,1f);
                cp.setMargins(dp(4),dp(4),dp(4),dp(10));
                row.addView(card,cp);
            }
            page.addView(row,new LinearLayout.LayoutParams(-1,-2));
        }
        setContentView(scroll);
    }
}