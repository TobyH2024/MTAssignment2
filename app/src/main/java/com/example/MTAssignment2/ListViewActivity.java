package com.example.MTAssignment2;

import android.content.ContentUris;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ListView;
import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ListViewActivity extends AppCompatActivity {

    List<MLKitResult> mlKitResults = new ArrayList<>();
    MLKitAdapter mlKitAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_list_view);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // adapter and listView set up before Firebase loads data
        ListView listView = findViewById(R.id.listView);
        mlKitAdapter = new MLKitAdapter(ListViewActivity.this, R.layout.list_item, mlKitResults);
        listView.setAdapter(mlKitAdapter);

        DatabaseReference dbRef = FirebaseDatabase.getInstance().getReference("Storage");
        dbRef.addChildEventListener(new ChildEventListener() {

            @Override
            public void onChildAdded(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {
                // download reader, result and filename from each Firebase child node
                String reader = snapshot.child("reader").getValue(String.class);
                String result = snapshot.child("text").getValue(String.class);

                String filename = snapshot.child("filename").getValue(String.class);

                // look up the image in gallery using the saved filename
                Uri uri = null;
                try {
                    uri = loadImageFromGallery(filename + ".png");
                } catch (IOException e) {
                    e.printStackTrace();
                }

                // add each item to the list and refresh the ListView
                mlKitResults.add(new MLKitResult(reader, result, uri, filename));
                mlKitAdapter.notifyDataSetChanged();
            }


            @Override
            public void onChildChanged(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) { }

            @Override
            public void onChildRemoved(@NonNull DataSnapshot snapshot) { }

            @Override
            public void onChildMoved(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) { }

            @Override
            public void onCancelled(@NonNull DatabaseError error) { }
        });

        // tap item to open ItemViewActivity
        listView.setOnItemClickListener(
                new AdapterView.OnItemClickListener() {
                    @Override
                    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                        MLKitResult res = mlKitResults.get(position);
                        Intent intent = new Intent(view.getContext(), ItemViewActivity.class);
                        intent.putExtra("reader", res.getReader());
                        intent.putExtra("result", res.getResult());
                        intent.putExtra("uri", res.getImageUri().toString());
                        intent.putExtra("filename", res.getFilename());
                        startActivity(intent);
                    }
                });


        Button buttonA = findViewById(R.id.buttonAddList);
        buttonA.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ListViewActivity.this, MainActivity.class);
                startActivity(intent);
            }
        });
    }

    // look up saved image in gallery by filename
    private Uri loadImageFromGallery(String filename) throws IOException {
        Uri uri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
        String[] projection = {MediaStore.Images.Media._ID,
                MediaStore.Images.Media.DISPLAY_NAME};
        String selection = MediaStore.Images.Media.DISPLAY_NAME + "=?";
        String[] selectionArgs = {filename};
        try (Cursor cursor = getContentResolver().query(uri, projection,
                selection, selectionArgs, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int idColumn =
                        cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID);
                long imageId = cursor.getLong(idColumn);
                return ContentUris.withAppendedId(uri, imageId);
            }
        }
        return null;
    }
}
