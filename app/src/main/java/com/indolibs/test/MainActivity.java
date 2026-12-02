package com.indolibs.test;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;
import android.widget.LinearLayout;

import android.graphics.BitmapFactory;
import android.graphics.Bitmap;
import java.util.ArrayList;
import java.util.List;

import com.indolibs.libs.HttpHandler2;
import com.indolibs.libs.Content;
import com.indolibs.libs.HttpDispatcherHelper.LoaderJob;
import com.indolibs.libs.HttpDispatcherHelper;
import com.indolibs.libs.AndroidImageSupport;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
	
    private ImageView imgPreview;
    private Button btnTest;
	private AndroidImageSupport imageSupport;
	
	// false = pencetan ke-1 (normal), true = pencetan ke-2 (center crop), lalu bergantian
    private boolean nextIsCenterCrop = false;
	private boolean isLoading = false;
    private byte[] cachedImageBytes = null;
	
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
		
        imgPreview = findViewById(R.id.imgPreview);
		imgPreview.post(new Runnable() {
			@Override
			public void run() {
				int width = imgPreview.getWidth();
				if (width > 0) {
					LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) imgPreview.getLayoutParams();
					params.width = width;
					params.height = width;
					imgPreview.setLayoutParams(params);
				}
			}
		});
        btnTest = findViewById(R.id.btnTest);
		imageSupport = new AndroidImageSupport(getCacheDir());

        btnTest.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
					
					if (isLoading) {
                        Toast.makeText(
                                MainActivity.this,
                                "Sedang memuat gambar...",
                                Toast.LENGTH_SHORT
                        ).show();
                        return;
                    }
					
					final boolean useCenterCrop = nextIsCenterCrop;
					// Toggle untuk klik berikutnya
					nextIsCenterCrop = !nextIsCenterCrop;

					if (cachedImageBytes != null && cachedImageBytes.length > 0) {
						renderBitmap(cachedImageBytes, useCenterCrop);
						return;
					}
					
					isLoading = true;
					
					String[] headers = new String[]{
						"Content-Type:application/json; charset=utf-8",
						"Accept:application/json"
					};
					String[] dataPosting = new String[]{"buff:data"};
					
					Content<Bitmap> content =new Content<Bitmap>();
					
					HttpHandler2 handler=new HttpHandler2(content);
					
					HttpDispatcherHelper.LoaderJob<Bitmap, byte[]> loader=HttpDispatcherHelper.LoaderJob.<Bitmap> forBytes(
							handler,
							content,
							"https://ithon.net/cpoint/myappdata/asset2/244511237_431023815109036_923652610012755928_n.jpg",
							headers,
							dataPosting,
							"POST"
						);
					List<HttpDispatcherHelper.LoaderJob<Bitmap, byte[]>> jobs =
                        new ArrayList<HttpDispatcherHelper.LoaderJob<Bitmap, byte[]>>();
                    jobs.add(loader);
					
					HttpDispatcherHelper dispatcher = new HttpDispatcherHelper(3); // misal max 3 job paralel
					dispatcher.dispatch(
						jobs,
						new HttpDispatcherHelper.OnItemComplete<Bitmap, byte[]>(){
							@Override
							public void onComplete(int index, Thread loader, Content<Bitmap> content, byte[] result){
								isLoading = false;
								if (result != null && result.length > 0) {
									cachedImageBytes = result;
									renderBitmap(result, useCenterCrop);
								} else {
									runOnUiThread(new Runnable() {
										@Override
										public void run() {
											Toast.makeText(
													MainActivity.this,
													"Data gambar kosong",
													Toast.LENGTH_SHORT
											).show();
										}
									});
								}
							}
							
						},
						new HttpDispatcherHelper.OnBatchComplete<Bitmap, byte[]>() {
							@Override
							public void onAllComplete(List<Content<Bitmap>> contents, List<byte[]> results) {
								isLoading = false;
								// isi logika setelah batch selesai
							}
						}
					
					
					);


                    Toast.makeText(
                            MainActivity.this,
                            useCenterCrop ? "Mode: Center Crop" : "Mode: Normal",
                            Toast.LENGTH_SHORT
                    ).show();
                } catch (Exception e) {
					isLoading = false;
                    Toast.makeText(
                        MainActivity.this,
                        "Error: " + e.getMessage(),
                        Toast.LENGTH_LONG
                    ).show();
                }
            }
        });
    }
	
	private void renderBitmap(final byte[] bytes, final boolean centerCrop) {
        int targetW = imgPreview.getWidth();
        int targetH = imgPreview.getHeight();

        if (targetW <= 0 || targetH <= 0) {
            targetW = getResources().getDisplayMetrics().widthPixels;
            targetH = getResources().getDisplayMetrics().heightPixels / 2;
        }

        final Bitmap bmp;
        if (centerCrop) {
            float zoomFactor = 1.5f; // ubah nilai ini (misal 1.3f - 2.0f) untuk mengatur tingkat zoom
			int cropReqW = Math.max(1, Math.round(targetW / zoomFactor));
			int cropReqH = Math.max(1, Math.round(targetH / zoomFactor));
			bmp = imageSupport.resizeCenterCrop(bytes, cropReqW, cropReqH);
        } else {
            bmp = imageSupport.resizeImage(bytes, targetW, targetH);
        }

        if (bmp != null) {
			runOnUiThread(new Runnable() {
				@Override
				public void run() {
					if (centerCrop) {
						float zoomFactor = 1.5f;
						imgPreview.setScaleType(ImageView.ScaleType.MATRIX);
						imgPreview.setImageBitmap(bmp);

						android.graphics.Matrix matrix = new android.graphics.Matrix();
						float scale = Math.max((float) viewW / bmp.getWidth(), (float) viewH / bmp.getHeight()) * zoomFactor;
						float dx = (viewW - bmp.getWidth() * scale) * 0.5f;
						float dy = (viewH - bmp.getHeight() * scale) * 0.5f;
						matrix.setScale(scale, scale);
						matrix.postTranslate(dx, dy);
						imgPreview.setImageMatrix(matrix);
					} else {
						imgPreview.setScaleType(ImageView.ScaleType.FIT_CENTER);
						imgPreview.setImageMatrix(new android.graphics.Matrix());
						imgPreview.setImageBitmap(bmp);
					}

					Toast.makeText(
							MainActivity.this,
							centerCrop ? "Ditampilkan: Center Crop" : "Ditampilkan: Normal",
							Toast.LENGTH_SHORT
					).show();
				}
			});
		}
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (imageSupport != null) {
            imageSupport.clearMemoryCache();
        }
    }
}