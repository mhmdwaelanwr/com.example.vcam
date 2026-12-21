package com.mhmdwaelanwr.vstreamlab;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.VideoView;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Local media fixture lab. Never modifies or impersonates a camera in another app. */
public final class MainActivity extends Activity {
    private static final int PICK = 101, EXPORT = 102;
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private Uri source;
    private FixtureMedia.Kind kind = FixtureMedia.Kind.UNKNOWN;
    private int selection;
    private byte[] snapshot;
    private VideoView video;
    private ImageView image;
    private TextView status;
    private Button capture, save;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        ScrollView scroll = new ScrollView(this);
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(20), dp(16), dp(20), dp(16));
        scroll.addView(panel);

        TextView title = new TextView(this);
        title.setText("VStream Lab");
        title.setTextSize(26);
        panel.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Local media fixture preview and JPEG export. Test media, not a live camera feed.");
        panel.addView(subtitle);

        Button choose = new Button(this);
        choose.setText("Choose test image or video");
        choose.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("*/*");
            intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"image/*", "video/*"});
            startActivityForResult(intent, PICK);
        });
        panel.addView(choose);

        video = new VideoView(this);
        video.setVisibility(View.GONE);
        panel.addView(video, new LinearLayout.LayoutParams(-1, dp(240)));

        image = new ImageView(this);
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        image.setVisibility(View.GONE);
        panel.addView(image, new LinearLayout.LayoutParams(-1, dp(240)));

        capture = new Button(this);
        capture.setText("Capture test frame");
        capture.setEnabled(false);
        capture.setOnClickListener(v -> captureFrame());
        panel.addView(capture);

        save = new Button(this);
        save.setText("Export test JPEG");
        save.setEnabled(false);
        save.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("image/jpeg");
            intent.putExtra(Intent.EXTRA_TITLE, "vstream-test-frame.jpg");
            startActivityForResult(intent, EXPORT);
        });
        panel.addView(save);

        status = new TextView(this);
        status.setText("Select a local test fixture.");
        panel.addView(status);
        setContentView(scroll);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (result != RESULT_OK || data == null || data.getData() == null) return;
        if (request == PICK) {
            source = data.getData();
            kind = FixtureMedia.kind(getContentResolver().getType(source));
            final int token = ++selection;
            snapshot = null;
            save.setEnabled(false);
            capture.setEnabled(false);
            video.stopPlayback();
            video.setVisibility(View.GONE);
            image.setImageDrawable(null);
            image.setVisibility(View.GONE);
            if (kind == FixtureMedia.Kind.VIDEO) {
                video.setVisibility(View.VISIBLE);
                video.setOnPreparedListener(player -> {
                    if (token != selection) return;
                    player.setLooping(true);
                    capture.setEnabled(true);
                    status.setText("Video fixture ready: capture samples the current playback position.");
                    video.start();
                });
                video.setOnErrorListener((player, what, extra) -> {
                    if (token == selection) {
                        capture.setEnabled(false);
                        status.setText("Video preview failed: " + what + "/" + extra);
                    }
                    return true;
                });
                video.setVideoURI(source);
            } else if (kind == FixtureMedia.Kind.IMAGE) {
                status.setText("Loading image fixture...");
                captureFrame();
            } else {
                status.setText("Unsupported or unknown media type.");
            }
        } else if (request == EXPORT && snapshot != null) {
            final byte[] bytes = snapshot;
            final Uri destination = data.getData();
            worker.execute(() -> {
                try (OutputStream out = getContentResolver().openOutputStream(destination)) {
                    if (out == null) throw new IllegalStateException("No output stream");
                    out.write(bytes);
                    runOnUiThread(() -> status.setText("Exported test JPEG: " + bytes.length + " bytes"));
                } catch (Exception e) {
                    runOnUiThread(() -> status.setText("Export failed: " + e.getClass().getSimpleName()));
                }
            });
        }
    }

    private void captureFrame() {
        if (source == null || kind == FixtureMedia.Kind.UNKNOWN) return;
        final Uri uri = source;
        final FixtureMedia.Kind selectedKind = kind;
        final int token = selection;
        final long position = selectedKind == FixtureMedia.Kind.VIDEO ? video.getCurrentPosition() : 0;
        final long duration = selectedKind == FixtureMedia.Kind.VIDEO ? video.getDuration() : 0;
        capture.setEnabled(false);
        save.setEnabled(false);
        worker.execute(() -> {
            Bitmap frame = null;
            try {
                if (selectedKind == FixtureMedia.Kind.IMAGE) {
                    frame = decodeImage(uri);
                } else {
                    MediaMetadataRetriever retriever = new MediaMetadataRetriever();
                    try {
                        retriever.setDataSource(this, uri);
                        frame = retriever.getFrameAtTime(FixtureMedia.frameTimeUs(position, duration),
                                MediaMetadataRetriever.OPTION_CLOSEST);
                    } finally {
                        retriever.release();
                    }
                }
                if (frame == null) throw new IllegalStateException("No decoded frame");
                ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                if (!frame.compress(Bitmap.CompressFormat.JPEG, 92, bytes))
                    throw new IllegalStateException("JPEG compression failed");
                final byte[] encoded = bytes.toByteArray();
                final int width = frame.getWidth(), height = frame.getHeight();
                final Bitmap result = frame;
                runOnUiThread(() -> {
                    if (token != selection || isFinishing()) {
                        result.recycle();
                        return;
                    }
                    snapshot = encoded;
                    image.setImageBitmap(result);
                    image.setVisibility(View.VISIBLE);
                    capture.setEnabled(true);
                    save.setEnabled(true);
                    status.setText("Test JPEG: " + width + " x " + height + ", " + encoded.length + " bytes");
                });
            } catch (Exception e) {
                if (frame != null) frame.recycle();
                runOnUiThread(() -> {
                    if (token != selection || isFinishing()) return;
                    snapshot = null;
                    capture.setEnabled(true);
                    status.setText("Frame capture failed: " + e.getClass().getSimpleName());
                });
            }
        });
    }

    private Bitmap decodeImage(Uri uri) throws Exception {
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inJustDecodeBounds = true;
        try (InputStream in = getContentResolver().openInputStream(uri)) {
            if (in == null) throw new IllegalStateException("No input stream");
            BitmapFactory.decodeStream(in, null, opts);
        }
        if (opts.outWidth <= 0 || opts.outHeight <= 0)
            throw new IllegalArgumentException("Unsupported image");
        opts.inSampleSize = 1;
        while (Math.max(opts.outWidth, opts.outHeight) / opts.inSampleSize > 2048)
            opts.inSampleSize *= 2;
        opts.inJustDecodeBounds = false;
        try (InputStream in = getContentResolver().openInputStream(uri)) {
            if (in == null) throw new IllegalStateException("No input stream");
            return BitmapFactory.decodeStream(in, null, opts);
        }
    }

    @Override protected void onDestroy() {
        selection++;
        video.stopPlayback();
        worker.shutdownNow();
        super.onDestroy();
    }
}
