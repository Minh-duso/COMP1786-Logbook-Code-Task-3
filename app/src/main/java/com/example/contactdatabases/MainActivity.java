package com.example.contactdatabases;

import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private Spinner avatarSpinner;
    private ImageView avatarPreview;
    private String selectedAvatar = "ech1"; // mặc định

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);


        // Ánh xạ các view
        avatarPreview = findViewById(R.id.avatarPreview);
        avatarSpinner = findViewById(R.id.avatarSpinner);
        Button savebtn = findViewById(R.id.button);
        Button viewbtn = findViewById(R.id.button2);

        // Danh sách avatar (tên file trong res/drawable)
        String[] avatars = {"ech1", "ech2", "ech3"};

        // Gắn adapter cho spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, avatars);
        avatarSpinner.setAdapter(adapter);

        // Sự kiện chọn avatar
        avatarSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedAvatar = avatars[position];
                int resId = getResources().getIdentifier(selectedAvatar, "drawable", getPackageName());
                avatarPreview.setImageResource(resId);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedAvatar = "ech1";
            }
        });

        // Nút lưu
        savebtn.setOnClickListener(v -> saveDetails());

        // Nút xem danh sách
        viewbtn.setOnClickListener(v -> {
            Intent i = new Intent(MainActivity.this, DetailsActivity.class);
            startActivity(i);
        });
    }

    private void saveDetails() {
        DatabaseHelper dbHelper = new DatabaseHelper(getApplicationContext());
        EditText nameTxt = findViewById(R.id.editTextText);
        EditText dobTxt = findViewById(R.id.editTextText2);
        EditText emailTxt = findViewById(R.id.editTextText3);

        String name = nameTxt.getText().toString().trim();
        String dob = dobTxt.getText().toString().trim();
        String email = emailTxt.getText().toString().trim();

        if (name.isEmpty() || dob.isEmpty() || email.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields!", Toast.LENGTH_SHORT).show();
            return;
        }

        long personId = dbHelper.insertDetails(name, dob, email, selectedAvatar);

        if (personId > 0) {
            Toast.makeText(this, "Saved successfully (ID: " + personId + ")", Toast.LENGTH_LONG).show();
            nameTxt.setText("");
            dobTxt.setText("");
            emailTxt.setText("");
            avatarSpinner.setSelection(0);
        } else {
            Toast.makeText(this, "Error saving person!", Toast.LENGTH_SHORT).show();
        }
    }
}
