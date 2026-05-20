package com.example.MTAssignment2;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageView buttonB = findViewById(R.id.imageViewBarcode);
        buttonB.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, MLKitActivity.class);
                intent.putExtra("ImageID", R.drawable.barcode); // send image ID to MLKitActivity to display
                intent.putExtra("reader", "Barcode Reader");
                startActivity(intent);

            }
        });

        ImageView buttonC = findViewById(R.id.imageViewContent);
        buttonC.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, MLKitActivity.class);
                intent.putExtra("ImageID", R.drawable.content); // send image ID to MLKitActivity to display
                intent.putExtra("reader", "Content Reader");
                startActivity(intent);

            }
        });
        ImageView buttonT = findViewById(R.id.imageViewText);
        buttonT.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, MLKitActivity.class);
                intent.putExtra("ImageID", R.drawable.text); // send image ID to MLKitActivity to display
                intent.putExtra("reader", "Text Reader");
                startActivity(intent);

            }
        });
        Button buttonL = findViewById(R.id.buttonStartList);
        buttonL.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, ListViewActivity.class);
                intent.putExtra("message", "list button");
                startActivity(intent);

            }
        });


    }

}