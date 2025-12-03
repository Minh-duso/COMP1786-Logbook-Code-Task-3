package com.example.contactdatabases;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import android.graphics.Color;
import android.view.ViewGroup.LayoutParams;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

public class DetailsActivity extends AppCompatActivity {

    DatabaseHelper dbHelper;
    LinearLayout container;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_details);

        container = findViewById(R.id.container);
        dbHelper = new DatabaseHelper(getApplicationContext());

        // ✅ Lấy dữ liệu
        String[][] contacts = dbHelper.getAllDetailsArray();

        if (contacts == null || contacts.length == 0) {
            Toast.makeText(this, "No contacts found!", Toast.LENGTH_SHORT).show();
            return;
        }

        // ✅ Hiển thị từng người
        for (String[] person : contacts) {
            String name = person[0];
            String dob = person[1];
            String email = person[2];
            String avatar = person[3];
            addPersonView(name, dob, email, avatar);
        }
    }


    private void addPersonView(String name, String dob, String email, String avatar) {
        // Layout chính cho từng người (một hàng)
        LinearLayout personLayout = new LinearLayout(this);
        personLayout.setOrientation(LinearLayout.HORIZONTAL);
        personLayout.setPadding(0, 0, 0, 30);
        personLayout.setLayoutParams(new LayoutParams(
                LayoutParams.MATCH_PARENT,
                LayoutParams.WRAP_CONTENT
        ));

        // Layout bên trái: thông tin (Name, DOB, Email)
        LinearLayout infoLayout = new LinearLayout(this);
        infoLayout.setOrientation(LinearLayout.VERTICAL);
        infoLayout.setLayoutParams(new LinearLayout.LayoutParams(
                0,
                LayoutParams.WRAP_CONTENT,
                1f // chiếm phần lớn chiều ngang
        ));

        addLabel(infoLayout, "Name", name);
        addLabel(infoLayout, "DoB", dob);
        addLabel(infoLayout, "Email", email);

        // Layout bên phải: avatar
        ImageView avatarView = new ImageView(this);
        int resId = getResources().getIdentifier(avatar, "drawable", getPackageName());
        if (resId == 0) resId = android.R.drawable.sym_def_app_icon;
        avatarView.setImageResource(resId);
        LinearLayout.LayoutParams avatarParams = new LinearLayout.LayoutParams(400, 400);
        avatarParams.setMargins(16, 0, 0, 0);
        avatarView.setLayoutParams(avatarParams);

        // Thêm info + avatar vào hàng
        personLayout.addView(infoLayout);
        personLayout.addView(avatarView);

        // Thêm nút Delete dưới cùng
        Button btnDelete = new Button(this);
        btnDelete.setText("Delete");
        btnDelete.setBackgroundColor(Color.parseColor("#B00020"));
        btnDelete.setTextColor(Color.WHITE);
        btnDelete.setAllCaps(false);
        btnDelete.setLayoutParams(new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));
        btnDelete.setOnClickListener(v -> {
            boolean success = dbHelper.deleteContactByEmail(email);
            if (success) {
                container.removeView(personLayout);
                Toast.makeText(this, "Deleted: " + name, Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Delete failed for " + name, Toast.LENGTH_SHORT).show();
            }
        });

        // Tạo layout chứa toàn bộ (person row + delete button)
        LinearLayout wrapper = new LinearLayout(this);
        wrapper.setOrientation(LinearLayout.VERTICAL);
        wrapper.addView(personLayout);
        wrapper.addView(btnDelete);

        // Divider
        View divider = new View(this);
        divider.setLayoutParams(new LayoutParams(LayoutParams.MATCH_PARENT, 2));
        divider.setBackgroundColor(Color.parseColor("#DDDDDD"));

        // Thêm vào container
        container.addView(wrapper);
        container.addView(divider);
    }


    private void addLabel(LinearLayout layout, String label, String value) {
        TextView labelView = new TextView(this);
        labelView.setText(label);
        labelView.setTextColor(Color.parseColor("#2E7D32"));
        labelView.setTextSize(16);
        labelView.setTypeface(null, android.graphics.Typeface.BOLD);
        layout.addView(labelView);

        TextView valueView = new TextView(this);
        valueView.setText(value);
        valueView.setTextColor(Color.BLACK);
        valueView.setTextSize(16);
        layout.addView(valueView);
    }
}
