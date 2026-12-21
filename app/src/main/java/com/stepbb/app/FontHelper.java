package com.stepbb.app;

import android.content.Context;
import android.graphics.Typeface;

public class FontHelper {

    private static Typeface regular;
    private static Typeface semibold;
    private static Typeface bold;
    private static Typeface black;

    public static Typeface regular(Context ctx) {
        if (regular == null) {
            try {
                regular = Typeface.createFromAsset(ctx.getAssets(), "fonts/segoeui.ttf");
            } catch (Exception e) {
                regular = Typeface.SANS_SERIF;
            }
        }
        return regular;
    }

    public static Typeface semibold(Context ctx) {
        if (semibold == null) {
            try {
                semibold = Typeface.createFromAsset(ctx.getAssets(), "fonts/seguisb.ttf");
            } catch (Exception e) {
                semibold = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD);
            }
        }
        return semibold;
    }

    public static Typeface bold(Context ctx) {
        if (bold == null) {
            try {
                bold = Typeface.createFromAsset(ctx.getAssets(), "fonts/segoeuib.ttf");
            } catch (Exception e) {
                bold = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD);
            }
        }
        return bold;
    }

    public static Typeface black(Context ctx) {
        if (black == null) {
            try {
                black = Typeface.createFromAsset(ctx.getAssets(), "fonts/seguibl.ttf");
            } catch (Exception e) {
                black = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD);
            }
        }
        return black;
    }
}
