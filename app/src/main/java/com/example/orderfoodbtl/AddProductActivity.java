package com.example.orderfoodbtl;

import android.content.ContentResolver;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.View;
import android.webkit.MimeTypeMap;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.orderfoodbtl.Model.Product;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.UUID;

public class AddProductActivity extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 1;

    private EditText edtName, edtRating, edtPrice, edtQuantity, edtDescription;
    private Button btnAdd, btnSelectImage;
    private TextView tvImageName;
    private ImageView imgPreview;
    ImageButton back;
    Button goBack;
    private Uri selectedImageUri;
    private String imagePath = "";

    private DatabaseReference productRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_product);

        back = findViewById(R.id.back);
        edtName = findViewById(R.id.edtName);
        edtRating = findViewById(R.id.edtRating);
        edtPrice = findViewById(R.id.edtPrice);
        edtQuantity = findViewById(R.id.edtQuantity);
        edtDescription = findViewById(R.id.edtDescription);
        tvImageName = findViewById(R.id.tvImageName);
        btnAdd = findViewById(R.id.btnAdd);
        btnSelectImage = findViewById(R.id.btnSelectImage);
        imgPreview = findViewById(R.id.imgPreview);

        productRef = FirebaseDatabase.getInstance().getReference("products");
        btnSelectImage.setOnClickListener(v -> openFileChooser());

        // Quay lại màn hình trước đó
        back.setOnClickListener(v -> finish());

        Spinner spinnerCategory = findViewById(R.id.spinnerCategory);
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.product_categories,
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);

        btnAdd.setOnClickListener(v -> {
            if (validateInput()) {
                addProductToFirebase();
            }
        });
    }

    private void openFileChooser() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            selectedImageUri = data.getData();

            // Lưu ảnh vào bộ nhớ trong
            imagePath = saveImageToInternalStorage(selectedImageUri);

            tvImageName.setText("Đã chọn ảnh");
            imgPreview.setImageURI(Uri.fromFile(new File(imagePath)));
        }
    }

    private String saveImageToInternalStorage(Uri uri) {
        try {
            ContentResolver resolver = getContentResolver();
            String fileName = "product_" + System.currentTimeMillis() + "." + getFileExtension(uri);
            File file = new File(getFilesDir(), fileName);

            try (InputStream inputStream = resolver.openInputStream(uri);
                 FileOutputStream outputStream = new FileOutputStream(file)) {

                byte[] buffer = new byte[4096];
                int length;
                while ((length = inputStream.read(buffer)) > 0) {
                    outputStream.write(buffer, 0, length);
                }
            }

            return file.getAbsolutePath();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Lỗi lưu ảnh: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            return "";
        }
    }

    private String getFileExtension(Uri uri) {
        ContentResolver resolver = getContentResolver();
        MimeTypeMap mime = MimeTypeMap.getSingleton();
        return mime.getExtensionFromMimeType(resolver.getType(uri));
    }

    private boolean validateInput() {
        return !edtName.getText().toString().isEmpty()
                && !edtRating.getText().toString().isEmpty()
                && !edtPrice.getText().toString().isEmpty()
                && !edtQuantity.getText().toString().isEmpty()
                && !edtDescription.getText().toString().isEmpty()
                && !imagePath.isEmpty();
    }

    private void addProductToFirebase() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Chưa đăng nhập", Toast.LENGTH_SHORT).show();
            return;
        }
        String sellerId = currentUser.getUid();

        String id = UUID.randomUUID().toString();
        String name = edtName.getText().toString();
        Spinner spinnerCategory = findViewById(R.id.spinnerCategory);
        String category = spinnerCategory.getSelectedItem().toString();
        double rating = Double.parseDouble(edtRating.getText().toString());
        double price = Double.parseDouble(edtPrice.getText().toString());
        int quantity = Integer.parseInt(edtQuantity.getText().toString());
        String description = edtDescription.getText().toString();

        Product product = new Product(id, category, "", name, description, rating, price, quantity, sellerId);
        product.setImagePath(imagePath);
        product.setImageName(new File(imagePath).getName());

        productRef.child(id).setValue(product)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Đã đăng sản phẩm thành công!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

}
