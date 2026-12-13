package com.example.cs360abbeyreese;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.List;

public class InventoryActivity extends AppCompatActivity
        implements InventoryAdapter.OnItemActionListener {

    private static final int SMS_PERMISSION_CODE = 101;
    private static final String ALERT_PHONE_NUMBER = "5551234567";

    private RecyclerView recyclerView;
    private LinearLayout layoutEmpty;
    private ExtendedFloatingActionButton fabAddItem;
    private MaterialToolbar toolbar;

    private DatabaseHelper dbHelper;
    private List<InventoryItem> itemList;
    private InventoryAdapter adapter;
    private InventoryManager inventoryManager;

    private String pendingNotificationItem = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inventory);

        dbHelper = new DatabaseHelper(this);

        recyclerView = findViewById(R.id.recyclerViewInventory);
        layoutEmpty = findViewById(R.id.layoutEmpty);
        fabAddItem = findViewById(R.id.fabAddItem);
        toolbar = findViewById(R.id.toolbar);

        setSupportActionBar(toolbar);
        loadInventory();
        fabAddItem.setOnClickListener(v -> showAddItemDialog());
    }

    @Override
    public boolean onCreateOptionsMenu(android.view.Menu menu) {
        getMenuInflater().inflate(R.menu.menu_inventory, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void loadInventory() {
        itemList = dbHelper.getAllItems();
        inventoryManager = new InventoryManager();
        inventoryManager.loadAll(itemList);
        updateEmptyState();
        adapter = new InventoryAdapter(itemList, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void updateEmptyState() {
        if (itemList.isEmpty()) {
            layoutEmpty.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            layoutEmpty.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }

    private void showAddItemDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_item, null);
        TextInputEditText etName = dialogView.findViewById(R.id.etDialogItemName);
        TextInputEditText etQty = dialogView.findViewById(R.id.etDialogQuantity);

        new MaterialAlertDialogBuilder(this)
                .setTitle("Add Inventory Item")
                .setView(dialogView)
                .setPositiveButton("Add", (dialog, which) -> {
                    String name = etName.getText() != null
                            ? etName.getText().toString().trim() : "";
                    String qtyStr = etQty.getText() != null
                            ? etQty.getText().toString().trim() : "0";
                    if (name.isEmpty()) {
                        Toast.makeText(this, "Please enter an item name.",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    int qty;
                    try {
                        qty = qtyStr.isEmpty() ? 0 : Integer.parseInt(qtyStr);
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Please enter a whole number.",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    long newId = dbHelper.addItem(name, qty);
                    if (newId != -1) {
                        InventoryItem newItem = new InventoryItem((int) newId, name, qty);
                        itemList.add(newItem);
                        inventoryManager.add(newItem);
                        adapter.notifyItemInserted(itemList.size() - 1);
                        recyclerView.scrollToPosition(itemList.size() - 1);
                        updateEmptyState();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onIncrease(int position) {
        InventoryItem item = itemList.get(position);
        int newQty = item.getQuantity() + 1;
        inventoryManager.updateQuantity(item.getId(), newQty);
        dbHelper.updateQuantity(item.getId(), newQty);
        adapter.notifyItemChanged(position);
    }

    @Override
    public void onDecrease(int position) {
        InventoryItem item = itemList.get(position);
        int currentQty = item.getQuantity();
        if (currentQty <= 0) {
            Toast.makeText(this, item.getName() + " is already at zero.",
                    Toast.LENGTH_SHORT).show();
            return;
        }
        int newQty = currentQty - 1;
        boolean shouldAlert = inventoryManager.updateQuantity(item.getId(), newQty);
        dbHelper.updateQuantity(item.getId(), newQty);
        adapter.notifyItemChanged(position);
        if (shouldAlert) {
            checkSmsPermissionAndNotify(item.getName());
        }
    }

    @Override
    public void onDelete(int position) {
        InventoryItem item = itemList.get(position);
        new MaterialAlertDialogBuilder(this)
                .setTitle("Delete Item")
                .setMessage("Remove \"" + item.getName() + "\" from inventory?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    dbHelper.deleteItem(item.getId());
                    inventoryManager.remove(item.getId());
                    itemList.remove(position);
                    adapter.notifyItemRemoved(position);
                    updateEmptyState();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void checkSmsPermissionAndNotify(String itemName) {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
                == PackageManager.PERMISSION_GRANTED) {
            sendSmsNotification(itemName);
        } else {
            pendingNotificationItem = itemName;
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.SEND_SMS},
                    SMS_PERMISSION_CODE);
        }
    }

    private void sendSmsNotification(String itemName) {
        try {
            SmsManager smsManager = SmsManager.getDefault();
            String message = "StockTrack Alert: " + itemName + " is low on stock!";
            smsManager.sendTextMessage(ALERT_PHONE_NUMBER, null, message, null, null);
            Toast.makeText(this, "SMS alert sent for " + itemName,
                    Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Could not send SMS notification.",
                    Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == SMS_PERMISSION_CODE) {
            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                if (pendingNotificationItem != null) {
                    sendSmsNotification(pendingNotificationItem);
                }
            }
            pendingNotificationItem = null;
        }
    }
}