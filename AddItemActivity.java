package com.example.inventoryapplication;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

/**
 * Collects a new item's name and starting quantity and inserts it into the
 * inventory_items table. Closing the screen returns to the grid, which reloads
 * from the database in onResume().
 */
public class AddItemActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;
    private EditText itemNameInput;
    private EditText itemQuantityInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_item);

        databaseHelper = new DatabaseHelper(this);
        itemNameInput = findViewById(R.id.itemNameInput);
        itemQuantityInput = findViewById(R.id.itemQuantityInput);

        MaterialButton saveButton = findViewById(R.id.saveItemButton);
        MaterialButton cancelButton = findViewById(R.id.cancelButton);

        saveButton.setOnClickListener(v -> saveItem());
        cancelButton.setOnClickListener(v -> finish());
    }

    /** Validates the input, writes the new row, and returns to the grid. */
    private void saveItem() {
        String name = itemNameInput.getText().toString().trim();
        String quantityText = itemQuantityInput.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            Toast.makeText(this, R.string.msg_enter_item_name, Toast.LENGTH_SHORT).show();
            return;
        }

        // Empty quantity defaults to 0; otherwise parse the number the user typed.
        int quantity = TextUtils.isEmpty(quantityText) ? 0 : Integer.parseInt(quantityText);

        databaseHelper.addItem(name, quantity);
        Toast.makeText(this, R.string.msg_item_added, Toast.LENGTH_SHORT).show();
        finish();
    }
}
