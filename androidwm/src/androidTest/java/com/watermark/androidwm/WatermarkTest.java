package com.watermark.androidwm;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.watermark.androidwm.bean.WatermarkImage;
import com.watermark.androidwm.bean.WatermarkPosition;
import com.watermark.androidwm.bean.WatermarkText;
import com.watermark.androidwm.listener.BuildFinishListener;
import com.watermark.androidwm.listener.DetectFinishListener;
import com.watermark.androidwm.task.DetectionReturnValue;
import com.watermark.androidwm.utils.BitmapUtils;
import com.watermark.androidwm.utils.StringUtils;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Arrays;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;

@RunWith(AndroidJUnit4.class)
public class WatermarkTest {
    private final Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();

    private static Bitmap solid(int size, int color) {
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        bitmap.eraseColor(color);
        return bitmap;
    }

    @Test
    public void resizingIsOptional() {
        Bitmap base = solid(64, Color.WHITE);
        assertSame(base, WatermarkBuilder.create(context, base, false).getWatermark().getOutputImage());
        assertEquals(1024, WatermarkBuilder.create(context, base).getWatermark().getOutputImage().getWidth());
    }

    @Test
    public void centeredAndTiledImages() {
        Bitmap base = solid(64, Color.WHITE);
        WatermarkImage image = new WatermarkImage(solid(8, Color.RED))
                .setSize(0.25).setImageAlpha(255)
                .setPosition(new WatermarkPosition(0.5, 0.5))
                .setOrigin(new WatermarkPosition(0.5, 0.5));
        WatermarkBuilder builder = WatermarkBuilder.create(context, base, false).loadWatermarkImage(image);
        Bitmap single = builder.getWatermark().getOutputImage();
        assertEquals(Color.WHITE, single.getPixel(23, 32));
        assertEquals(Color.RED, single.getPixel(24, 32));
        assertEquals(Color.RED, single.getPixel(39, 32));
        assertEquals(Color.WHITE, single.getPixel(40, 32));
        Bitmap tiled = builder.setTileMode(true).getWatermark().getOutputImage();
        assertEquals(Color.RED, tiled.getPixel(0, 0));
        assertEquals(Color.RED, tiled.getPixel(63, 63));
        assertEquals(Color.WHITE, base.getPixel(32, 32));
    }

    @Test
    public void composeTextAndImages() {
        Bitmap base = solid(256, Color.WHITE);
        Bitmap output = WatermarkBuilder.create(context, base, false)
                .loadWatermarkImages(Arrays.asList(
                        new WatermarkImage(solid(8, Color.RED)).setImageAlpha(255),
                        new WatermarkImage(solid(8, Color.BLUE)).setImageAlpha(255).setPositionX(0.5)))
                .loadWatermarkText(new WatermarkText("WM").setTextAlpha(255).setPositionY(0.5))
                .getWatermark().getOutputImage();
        assertEquals(Color.RED, output.getPixel(8, 8));
        assertEquals(Color.BLUE, output.getPixel(136, 8));
        assertFalse(Bitmap.createBitmap(output, 0, 128, 128, 128).sameAs(solid(128, Color.WHITE)));
        assertEquals(Color.WHITE, base.getPixel(8, 8));
    }

    @Test
    public void legacyBitOrder() {
        assertEquals("01000001111001101011000010110100", StringUtils.stringToBinary("A水"));
        assertEquals("A水", StringUtils.binaryToString("01000001111001101011000010110100"));
    }

    @Test
    public void invisibleTextPngRoundTrip() throws Exception {
        String text = "AndroidWM 水印";
        DetectionReturnValue result = roundTrip(WatermarkBuilder.create(context, solid(128, Color.WHITE), false)
                .loadWatermarkText(text));
        assertEquals(text, result.getWatermarkString());
    }

    @Test
    public void invisibleImagePngRoundTrip() throws Exception {
        DetectionReturnValue result = roundTrip(WatermarkBuilder.create(context, solid(128, Color.WHITE), false)
                .loadWatermarkImage(new WatermarkImage(solid(8, Color.RED)).setSize(0.125)));
        assertEquals(16, result.getWatermarkBitmap().getWidth());
        assertEquals(Color.RED, result.getWatermarkBitmap().getPixel(8, 8));
    }

    private static DetectionReturnValue roundTrip(WatermarkBuilder builder) throws Exception {
        CompletableFuture<Bitmap> built = new CompletableFuture<>();
        builder.setInvisibleWMListener(true, new BuildFinishListener<Bitmap>() {
            @Override
            public void onSuccess(Bitmap bitmap) {
                built.complete(bitmap);
            }

            @Override
            public void onFailure(String message) {
                built.completeExceptionally(new AssertionError(message));
            }
        });

        Bitmap png = BitmapUtils.stringToBitmap(BitmapUtils.bitmapToString(built.get(15, TimeUnit.SECONDS)));
        CompletableFuture<DetectionReturnValue> detected = new CompletableFuture<>();
        WatermarkDetector.create(png, true).detect(new DetectFinishListener() {
            @Override
            public void onSuccess(DetectionReturnValue value) {
                detected.complete(value);
            }

            @Override
            public void onFailure(String message) {
                detected.completeExceptionally(new AssertionError(message));
            }
        });
        return detected.get(15, TimeUnit.SECONDS);
    }
}
