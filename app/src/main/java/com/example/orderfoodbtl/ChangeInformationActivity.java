package com.example.orderfoodbtl;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentTransaction;

import com.example.orderfoodbtl.Model.Account;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class ChangeInformationActivity extends AppCompatActivity {

    Button change;
    EditText edName, edPass, edEmail;
    ImageView goback;

    // Khởi tạo Firebase Realtime Database reference
    DatabaseReference mDatabase;
    FirebaseAuth mAuth;


    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_infor);

        edName = findViewById(R.id.nameUser);
        edEmail = findViewById(R.id.emailUser);
        edPass = findViewById(R.id.passUser);
        change = findViewById(R.id.change);
        goback = findViewById(R.id.goBack);

        // Khởi tạo Firebase Authentication và Database
        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference("users");

        // Lấy thông tin từ Firebase Authentication
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            String userId = user.getUid();
            String email = user.getEmail();

            // Hiển thị thông tin vào các EditText
            edEmail.setText(email);
            edEmail.setEnabled(false);  // Không cho phép chỉnh sửa email

            // Lấy thông tin từ Firebase Realtime Database
            mDatabase.child(userId).get().addOnCompleteListener(task -> {
                if (task.isSuccessful() && task.getResult() != null) {
                    Account account = task.getResult().getValue(Account.class);
                    if (account != null) {
                        edName.setText(account.getName());
                    }
                }
            });
        }
        // Sự kiện khi nhấn "Change"
        change.setOnClickListener(v -> updateUserInfo());

        // Quay lại màn hình trước
        goback.setOnClickListener(v -> finish());
    }
    private void updateUserInfo() {
        String newName = edName.getText().toString().trim();
        String newPass = edPass.getText().toString().trim();

        if (TextUtils.isEmpty(newName) || TextUtils.isEmpty(newPass)) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Lấy thông tin từ Firebase Authentication
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            String userId = user.getUid();

            // Cập nhật thông tin vào Firebase Realtime Database
            Account updatedAccount = new Account(userId, newName, user.getEmail());

            mDatabase.child(userId).setValue(updatedAccount)
                    .addOnSuccessListener(aVoid -> {
                        // Cập nhật mật khẩu nếu cần
                        user.updatePassword(newPass).addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                Toast.makeText(ChangeInformationActivity.this, "Cập nhật thành công!", Toast.LENGTH_SHORT).show();
                                startActivity(new Intent(ChangeInformationActivity.this, SignInActivity.class));
                                finish();
                            } else {
                                Toast.makeText(ChangeInformationActivity.this, "Cập nhật mật khẩu thất bại!", Toast.LENGTH_SHORT).show();
                            }
                        });
                    })
                    .addOnFailureListener(e -> Toast.makeText(ChangeInformationActivity.this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        }
    }
}
