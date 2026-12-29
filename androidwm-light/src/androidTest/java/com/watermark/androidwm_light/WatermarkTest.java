package com.watermark.androidwm_light;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.watermark.androidwm_light.bean.WatermarkImage;

import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.assertEquals;

@RunWith(AndroidJUnit4.class)
public class WatermarkTest {
    @Test
    public void tileWithoutResizing() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        Bitmap base = Bitmap.createBitmap(64, 32, Bitmap.Config.ARGB_8888);
        Bitmap mark = Bitmap.createBitmap(8, 8, Bitmap.Config.ARGB_8888);
        mark.eraseColor(Color.RED);
        Bitmap output = WatermarkBuilder.create(context, base)
                .loadWatermarkImage(new WatermarkImage(mark).setImageAlpha(255))
                .setTileMode(true).getWatermark().getOutputImage();
        assertEquals(64, output.getWidth());
        assertEquals(32, output.getHeight());
        assertEquals(Color.RED, output.getPixel(63, 31));
        assertEquals(Color.TRANSPARENT, base.getPixel(0, 0));
    }
}
