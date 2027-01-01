package vn.luuly.arcwidgets;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.ImageDecoder;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.net.Uri;
import android.util.AtomicFile;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

final class PhotoStore {
    private static final int SIZE = 320;
    private static AtomicFile file(Context context) {
        return new AtomicFile(new File(context.getFilesDir(), "widget_photo.png"));
    }
    static void save(Context context, Uri uri) throws IOException {
        Bitmap source = ImageDecoder.decodeBitmap(ImageDecoder.createSource(
            context.getContentResolver(), uri), (decoder, info, ignored) -> {
                int w = info.getSize().getWidth(), h = info.getSize().getHeight();
                if (w < 1 || h < 1) throw new IllegalArgumentException("Invalid image");
                // Scale the long side down; cap memory even for panoramic photos.
                double ratio = Math.min(1d, 640d / Math.max(w, h));
                decoder.setTargetSize(Math.max(1, (int)Math.round(w * ratio)),
                    Math.max(1, (int)Math.round(h * ratio)));
                decoder.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);
            });
        Bitmap result = Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(result);
        float scale = Math.max((float)SIZE / source.getWidth(), (float)SIZE / source.getHeight());
        float w = source.getWidth() * scale, h = source.getHeight() * scale;
        Path clip = new Path();
        clip.addRoundRect(new RectF(0, 0, SIZE, SIZE), 42, 42, Path.Direction.CW);
        canvas.clipPath(clip);
        canvas.drawBitmap(source, null, new RectF((SIZE-w)/2, (SIZE-h)/2,
            (SIZE+w)/2, (SIZE+h)/2), new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG));
        source.recycle();
        try {
            synchronized (PhotoStore.class) {
                AtomicFile file = file(context);
                FileOutputStream out = file.startWrite();
                try {
                    if (!result.compress(Bitmap.CompressFormat.PNG, 100, out))
                        throw new IOException("Could not save photo");
                    file.finishWrite(out);
                } catch (IOException | RuntimeException failure) {
                    file.failWrite(out); throw failure;
                }
            }
        } finally { result.recycle(); }
    }

    static synchronized Bitmap read(Context context) {
        try (java.io.FileInputStream input = file(context).openRead()) {
            return BitmapFactory.decodeStream(input);
        } catch (IOException | RuntimeException ignored) { return null; }
    }

    static synchronized void clear(Context context) { file(context).delete(); }
}
