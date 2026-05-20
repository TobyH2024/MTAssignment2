package com.example.MTAssignment2;

import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.ImageDecoder;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.io.IOException;
import java.io.OutputStream;
import java.time.LocalDateTime;

public class EditActivity extends AppCompatActivity {

    private EditText subTextEdit;
    private ImageView editImageView;
    private Button buttonSave;
    private Uri imageFileUri;
    private String reader;
    private EditText editTextTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_edit);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        subTextEdit = findViewById(R.id.textViewEditSubMenu);
        editImageView = findViewById(R.id.imageViewEdit);
        buttonSave = findViewById(R.id.buttonSave);
        editTextTitle = findViewById(R.id.editTextMenu);

        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            String result = extras.getString("result");
            if (result != null)
                subTextEdit.setText(result);

            String uriString = extras.getString("uri");
            if (uriString != null) {
                imageFileUri = Uri.parse(uriString);
                editImageView.setImageURI(Uri.parse(uriString));
            }

         reader = extras.getString("reader");
            if (reader != null)
                editTextTitle.setText(reader);
        }
        buttonSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //  get image from the current imageFileUri
                Bitmap bitmap = getBitmapFromUri(imageFileUri);

                //  create a unique filename from the current date time
                String currentDateTime = LocalDateTime.now().toString();
                String imageFilename = currentDateTime.replaceAll("\\D+", "");

                // save the image to gallery with the unique filename
                saveImageToGallery(bitmap, imageFilename, EditActivity.this);

                // upload the reader, result and unique filename to Firebase realtime database
                DatabaseReference dbRef = FirebaseDatabase.getInstance().getReference("Storage");

                dbRef.child(imageFilename).child("reader").setValue(editTextTitle.getText().toString());
                dbRef.child(imageFilename).child("text").setValue(subTextEdit.getText().toString());
                dbRef.child(imageFilename).child("filename").setValue(imageFilename);

                // open List View activity
                Intent intent = new Intent(EditActivity.this, ListViewActivity.class);
                intent.putExtra("reader", editTextTitle.getText().toString());
                intent.putExtra("result", subTextEdit.getText().toString());
                intent.putExtra("filename", imageFilename);
                startActivity(intent);
            }
        });

    }

    private Bitmap getBitmapFromUri(Uri uri) {
        try {
            ImageDecoder.Source source =
                    ImageDecoder.createSource(getContentResolver(), uri);
            Bitmap bitmap = ImageDecoder.decodeBitmap(source);
            return bitmap;
        } catch (IOException e) {
            Log.e("URI_TO_BITMAP", "Failed to load image", e);
            return null;
        }
    }

    private void saveImageToGallery(Bitmap bitmap, String fileName, Context context) {
        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.DISPLAY_NAME, fileName);
        values.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
        values.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES);
        Uri imageUri = context.getContentResolver()
                .insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
        try {
            OutputStream outputStream =
                    context.getContentResolver().openOutputStream(imageUri);
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream);
            outputStream.flush();
            outputStream.close();
            Log.d("SAVE_GALLERY", "Image saved to gallery: " + imageUri.toString());
        } catch (IOException e) {
            Log.e("SAVE_GALLERY", "Error saving image", e);
        }
    }
}