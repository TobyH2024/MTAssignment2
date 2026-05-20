package com.example.MTAssignment2;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class ItemViewActivity extends AppCompatActivity {

    private TextView textViewItemMenu;
    private TextView textViewItemSubMenu;
    private ImageView editImageView;
    private Uri imageFileUri;
    private String reader;
    private String result;

    private String filename;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_item_view);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // findViewById calls
        textViewItemMenu = findViewById(R.id.textViewItemMenu);
        textViewItemSubMenu = findViewById(R.id.textViewItemSubMenu);
        editImageView = findViewById(R.id.imageViewItemPage);

        // receive and display data
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            reader = extras.getString("reader");
            filename = extras.getString("filename");
            if (reader != null) textViewItemMenu.setText(reader);

            result = extras.getString("result");
            if (result != null) textViewItemSubMenu.setText(result);

            String uriString = extras.getString("uri");
            if (uriString != null) {
                imageFileUri = Uri.parse(uriString);
                editImageView.setImageURI(imageFileUri);
            }
        }


        Button buttonE = findViewById(R.id.buttonItemEdit);
        buttonE.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ItemViewActivity.this, EditActivity.class);
                intent.putExtra("reader", reader);
                intent.putExtra("result", result);
                intent.putExtra("uri", imageFileUri.toString());
                startActivity(intent);
            }
        });

        // delete button remove from Firebase then open ListViewActivity
        Button buttonD = findViewById(R.id.buttonItemDel);
        buttonD.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                DatabaseReference dbRef = FirebaseDatabase.getInstance().getReference("Storage");
                dbRef.child(filename).removeValue();


                Intent intent = new Intent(ItemViewActivity.this, ListViewActivity.class);
                startActivity(intent);
            }
        });

        // cancel button return to ListViewActivity
        Button buttonC = findViewById(R.id.buttonItemCancel);
        buttonC.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ItemViewActivity.this, ListViewActivity.class);
                startActivity(intent);
            }
        });
    }
}