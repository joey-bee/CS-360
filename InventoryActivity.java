package com.example.inventoryapplication;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

/**
 * Main screen after login. Reads every item from the database and shows it in
 * the grid, and lets the user add, delete, and change the quantity of items.
 * When an item's quantity reaches zero, a low-inventory SMS is sent (only if
 * the user granted SEND_SMS permission on the previous screen).
 */
public class InventoryActivity extends AppCompatActivity {

    // Destination for low-stock alerts. In a real deployment this would be the
    // warehouse manager's number; hardcoded here so the feature is testable.
    private static final String NOTIFICATION_NUMBER = "5556";

    private DatabaseHelper databaseHelper;
    private final List<InventoryItem> items = new ArrayList<>();
    private InventoryAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inventory);

        databaseHelper = new DatabaseHelper(this);

        RecyclerView recyclerView = findViewById(R.id.inventoryRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new InventoryAdapter();
        recyclerView.setAdapter(adapter);

        FloatingActionButton addItemFab = findViewById(R.id.addItemFab);
        addItemFab.setOnClickListener(v ->
                startActivity(new Intent(InventoryActivity.this, AddItemActivity.class)));
    }

    /** Reload from the database every time the screen is shown (e.g. after adding an item). */
    @Override
    protected void onResume() {
        super.onResume();
        loadItems();
    }

    private void loadItems() {
        items.clear();
        items.addAll(databaseHelper.getAllItems());
        adapter.notifyDataSetChanged();
    }

    /**
     * Sends a low-inventory SMS, but only if permission was granted. If it
     * wasn't, the app simply skips the alert and keeps working.
     */
    private void notifyOutOfStock(String itemName) {
        boolean hasPermission = ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
                == PackageManager.PERMISSION_GRANTED;
        if (!hasPermission) {
            return;
        }

        String message = getString(R.string.sms_low_stock, itemName);
        SmsManager.getDefault().sendTextMessage(NOTIFICATION_NUMBER, null, message, null, null);
        Toast.makeText(this, getString(R.string.toast_low_stock, itemName), Toast.LENGTH_SHORT).show();
    }

    /** Binds inventory rows to the grid and handles the per-row actions. */
    private class InventoryAdapter extends RecyclerView.Adapter<InventoryAdapter.ViewHolder> {

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_inventory, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            InventoryItem item = items.get(position);

            holder.name.setText(item.getName());
            holder.qty.setText(String.valueOf(item.getQuantity()));

            // Live stock status — visually flags an item that has reached zero.
            if (item.getQuantity() == 0) {
                holder.status.setText(R.string.status_out_of_stock);
                holder.status.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.error_red));
                holder.status.setBackgroundResource(R.color.stock_out_bg);
            } else {
                holder.status.setText(R.string.status_in_stock);
                holder.status.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.success));
                holder.status.setBackgroundResource(R.color.stock_ok_bg);
            }

            // Accessibility: announce which item each action affects.
            holder.increase.setContentDescription(getString(R.string.cd_increase, item.getName()));
            holder.decrease.setContentDescription(getString(R.string.cd_decrease, item.getName()));
            holder.delete.setContentDescription(getString(R.string.cd_delete, item.getName()));

            holder.increase.setOnClickListener(v -> changeQuantity(item, item.getQuantity() + 1));
            holder.decrease.setOnClickListener(v -> changeQuantity(item, item.getQuantity() - 1));
            holder.delete.setOnClickListener(v -> deleteItem(item));
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView name, qty, status;
            ImageButton increase, decrease, delete;

            ViewHolder(View itemView) {
                super(itemView);
                name = itemView.findViewById(R.id.itemName);
                qty = itemView.findViewById(R.id.itemQuantity);
                status = itemView.findViewById(R.id.itemStatus);
                increase = itemView.findViewById(R.id.increaseButton);
                decrease = itemView.findViewById(R.id.decreaseButton);
                delete = itemView.findViewById(R.id.deleteButton);
            }
        }
    }

    /** Persists a new quantity (never below zero) and fires the SMS alert when it hits zero. */
    private void changeQuantity(InventoryItem item, int requestedQuantity) {
        int newQuantity = Math.max(0, requestedQuantity);
        databaseHelper.updateQuantity(item.getId(), newQuantity);

        if (newQuantity == 0) {
            notifyOutOfStock(item.getName());
        }
        loadItems();
    }

    /** Removes the item from the database and refreshes the grid. */
    private void deleteItem(InventoryItem item) {
        databaseHelper.deleteItem(item.getId());
        Toast.makeText(this, R.string.msg_item_deleted, Toast.LENGTH_SHORT).show();
        loadItems();
    }
}
