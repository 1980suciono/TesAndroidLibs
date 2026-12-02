package com.indolibs.libs;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import android.graphics.BitmapFactory;
import android.graphics.Bitmap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.indolibs.libs.HttpHandler2;
import com.indolibs.libs.Content;
import com.indolibs.libs.HttpDispatcherHelper.LoaderJob;
import com.indolibs.libs.HttpDispatcherHelper;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private ImageView imgPreview;
    private Button btnTest;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
		
        imgPreview = findViewById(R.id.imgPreview);
        btnTest = findViewById(R.id.btnTest);

        btnTest.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
					
					String[] headers = new String[]{
						"Content-Type:application/json; charset=utf-8",
						"Accept:application/json"
					};
					String[] dataPosting = new String[]{"buff:data"};
					
					Content<Bitmap> content =new Content<Bitmap>();
					
					HttpHandler2 handler=new HttpHandler2(content);
					
					HttpDispatcherHelper.LoaderJob<Bitmap, byte[]> loader=HttpDispatcherHelper.LoaderJob.<Bitmap> forBytes(
							HttpHandler2 handler,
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
								if (result != null && result.length > 0) {
									final Bitmap bmp = BitmapFactory.decodeByteArray(result, 0, result.length);
                                    if (bmp != null) {
                                        runOnUiThread(new Runnable() {
                                            @Override
                                            public void run() {
                                                imgPreview.setImageBitmap(bmp);
                                            }
                                        });
                                    }
								}
							}
							
						},
						new HttpDispatcherHelper.OnBatchComplete<Bitmap, byte[]>(){
							@Override
							public void onAllComplete(List<Content<T>> contents, List<R> results){
								
							}
							
						}
					);
					
                    // Panggil class/method dari AndroidImageSupport di sini
                    // Contoh:
                    // AndroidImageSupport.loadSample(imgPreview);

                    Toast.makeText(
                        MainActivity.this,
                        "Tombol ditekan, siap uji AndroidImageSupport",
                        Toast.LENGTH_SHORT
                    ).show();
                } catch (Exception e) {
                    Toast.makeText(
                        MainActivity.this,
                        "Error: " + e.getMessage(),
                        Toast.LENGTH_LONG
                    ).show();
                }
            }
        });
    }
}