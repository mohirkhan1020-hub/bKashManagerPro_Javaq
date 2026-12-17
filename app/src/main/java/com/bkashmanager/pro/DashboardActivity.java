package com.bkashmanager.pro;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import org.json.JSONArray;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class DashboardActivity extends AppCompatActivity {

    private PrefsManager prefs;
    private TextView tvLifetimeTurnover, tvTotalDue, tvActiveLenden, tvTotalPaid, tvActiveUsers, tvLiveStatus;
    private TextView tvBkashLenden, tvBkashJama, tvNagadLenden, tvNagadJama;
    private TextView tvVipLenden, tvVipJama, tvCashLenden, tvCashJama;
    private TextView tvAllUsersCount, tvUserListHeaderCount;
    private Button btnFilterAll, btnFilterDue, btnFilterPaid;
    private EditText etSearchUser;
    private LinearLayout containerUserCards;

    private String currentFilter = "ALL"; // ALL, DUE, PAID
    private String currentSearch = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        prefs = new PrefsManager(this);
        tvLifetimeTurnover = findViewById(R.id.tvLifetimeTurnover);
        tvTotalDue = findViewById(R.id.tvTotalDue);
        tvActiveLenden = findViewById(R.id.tvActiveLenden);
        tvTotalPaid = findViewById(R.id.tvTotalPaid);
        tvActiveUsers = findViewById(R.id.tvActiveUsers);
        tvLiveStatus = findViewById(R.id.tvLiveStatus);

        tvBkashLenden = findViewById(R.id.tvBkashLenden);
        tvBkashJama = findViewById(R.id.tvBkashJama);
        tvNagadLenden = findViewById(R.id.tvNagadLenden);
        tvNagadJama = findViewById(R.id.tvNagadJama);
        tvVipLenden = findViewById(R.id.tvVipLenden);
        tvVipJama = findViewById(R.id.tvVipJama);
        tvCashLenden = findViewById(R.id.tvCashLenden);
        tvCashJama = findViewById(R.id.tvCashJama);

        tvAllUsersCount = findViewById(R.id.tvAllUsersCount);
        tvUserListHeaderCount = findViewById(R.id.tvUserListHeaderCount);
        btnFilterAll = findViewById(R.id.btnFilterAll);
        btnFilterDue = findViewById(R.id.btnFilterDue);
        btnFilterPaid = findViewById(R.id.btnFilterPaid);
        etSearchUser = findViewById(R.id.etSearchUser);
        containerUserCards = findViewById(R.id.containerUserCards);

        Button btnRateCalc = findViewById(R.id.btnRateCalc);
        btnRateCalc.setOnClickListener(v -> showKdCalculatorDialog());

        btnFilterAll.setOnClickListener(v -> {
            currentFilter = "ALL";
            updateFilterButtonStyles();
            refreshDashboard();
        });
        btnFilterDue.setOnClickListener(v -> {
            currentFilter = "DUE";
            updateFilterButtonStyles();
            refreshDashboard();
        });
        btnFilterPaid.setOnClickListener(v -> {
            currentFilter = "PAID";
            updateFilterButtonStyles();
            refreshDashboard();
        });

        etSearchUser.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentSearch = s.toString().trim().toLowerCase(Locale.getDefault());
                renderFilteredUsers();
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        findViewById(R.id.navHome).setOnClickListener(v -> refreshDashboard());
        findViewById(R.id.navAddUser).setOnClickListener(v ->
                startActivity(new Intent(this, AddUserActivity.class)));
        findViewById(R.id.navTrans).setOnClickListener(v ->
                startActivity(new Intent(this, TransactionsActivity.class)));
        findViewById(R.id.navLog).setOnClickListener(v ->
                startActivity(new Intent(this, ActivityLogActivity.class)));
        findViewById(R.id.navSettings).setOnClickListener(v ->
                startActivity(new Intent(this, SettingsActivity.class)));

        updateFilterButtonStyles();
        refreshDashboard();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshDashboard();
    }

    private void updateFilterButtonStyles() {
        btnFilterAll.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                "ALL".equals(currentFilter) ? Color.parseColor("#D1146A") : Color.parseColor("#E5E7EB")));
        btnFilterAll.setTextColor("ALL".equals(currentFilter) ? Color.WHITE : Color.parseColor("#1F2937"));

        btnFilterDue.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                "DUE".equals(currentFilter) ? Color.parseColor("#D97706") : Color.parseColor("#E5E7EB")));
        btnFilterDue.setTextColor("DUE".equals(currentFilter) ? Color.WHITE : Color.parseColor("#1F2937"));

        btnFilterPaid.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                "PAID".equals(currentFilter) ? Color.parseColor("#16A34A") : Color.parseColor("#E5E7EB")));
        btnFilterPaid.setTextColor("PAID".equals(currentFilter) ? Color.WHITE : Color.parseColor("#1F2937"));
    }

    private void refreshDashboard() {
        JSONArray users = prefs.getUsers();
        double totalLenden = 0.0;
        double totalPaid = 0.0;
        int dueUsers = 0;
        int paidUsers = 0;

        Map<String, double[]> methodTotals = new HashMap<>();
        methodTotals.put("bKash", new double[]{0.0, 0.0});
        methodTotals.put("Nagad", new double[]{0.0, 0.0});
        methodTotals.put("VIP", new double[]{0.0, 0.0});
        methodTotals.put("Cash", new double[]{0.0, 0.0});

        for (int i = 0; i < users.length(); i++) {
            JSONObject u = users.optJSONObject(i);
            if (u != null) {
                double lenden = u.optDouble("lenden", 0.0);
                double paid = u.optDouble("paid", 0.0);
                double due = Math.max(0.0, lenden - paid);
                String method = u.optString("method", "bKash");
                if (!methodTotals.containsKey(method)) {
                    method = "bKash";
                }
                double[] pair = methodTotals.get(method);
                pair[0] += lenden;
                pair[1] += paid;

                totalLenden += lenden;
                totalPaid += paid;
                if (due > 0.005) dueUsers++;
                else paidUsers++;
            }
        }

        double totalDue = Math.max(0.0, totalLenden - totalPaid);

        tvLifetimeTurnover.setText(String.format(Locale.getDefault(), "৳%.2f", prefs.getLifetimeTurnover()));
        tvTotalDue.setText(String.format(Locale.getDefault(), "৳%.2f", totalDue));
        tvActiveLenden.setText(String.format(Locale.getDefault(), "৳%.2f", totalLenden));
        tvTotalPaid.setText(String.format(Locale.getDefault(), "৳%.2f", totalPaid));
        tvActiveUsers.setText(String.valueOf(users.length()));
        tvLiveStatus.setText(prefs.hasFirebaseConfig() ? "Live Cloud" : "Offline Ready");

        tvBkashLenden.setText(String.format(Locale.getDefault(), "৳%.2f", methodTotals.get("bKash")[0]));
        tvBkashJama.setText(String.format(Locale.getDefault(), "৳%.2f", methodTotals.get("bKash")[1]));
        tvNagadLenden.setText(String.format(Locale.getDefault(), "৳%.2f", methodTotals.get("Nagad")[0]));
        tvNagadJama.setText(String.format(Locale.getDefault(), "৳%.2f", methodTotals.get("Nagad")[1]));
        tvVipLenden.setText(String.format(Locale.getDefault(), "৳%.2f", methodTotals.get("VIP")[0]));
        tvVipJama.setText(String.format(Locale.getDefault(), "৳%.2f", methodTotals.get("VIP")[1]));
        tvCashLenden.setText(String.format(Locale.getDefault(), "৳%.2f", methodTotals.get("Cash")[0]));
        tvCashJama.setText(String.format(Locale.getDefault(), "৳%.2f", methodTotals.get("Cash")[1]));

        tvAllUsersCount.setText(String.format(Locale.getDefault(), "সবাই (%d)", users.length()));
        btnFilterAll.setText(String.format(Locale.getDefault(), "সবাই (%d)", users.length()));
        btnFilterDue.setText(String.format(Locale.getDefault(), "বাকি আছে (%d)", dueUsers));
        btnFilterPaid.setText(String.format(Locale.getDefault(), "পরিশোধিত (%d)", paidUsers));

        renderFilteredUsers();
    }

    private void renderFilteredUsers() {
        containerUserCards.removeAllViews();
        JSONArray users = prefs.getUsers();
        LayoutInflater inflater = LayoutInflater.from(this);
        List<Integer> matchedIndices = new ArrayList<>();

        for (int i = 0; i < users.length(); i++) {
            JSONObject u = users.optJSONObject(i);
            if (u == null) continue;
            String name = u.optString("name", "");
            String mobile = u.optString("mobile", "");
            double lenden = u.optDouble("lenden", 0.0);
            double paid = u.optDouble("paid", 0.0);
            double due = Math.max(0.0, lenden - paid);

            boolean matchesSearch = currentSearch.isEmpty()
                    || name.toLowerCase(Locale.getDefault()).contains(currentSearch)
                    || mobile.toLowerCase(Locale.getDefault()).contains(currentSearch);

            boolean matchesFilter = "ALL".equals(currentFilter)
                    || ("DUE".equals(currentFilter) && due > 0.005)
                    || ("PAID".equals(currentFilter) && due <= 0.005);

            if (matchesSearch && matchesFilter) {
                matchedIndices.add(i);
            }
        }

        tvUserListHeaderCount.setText(String.format(Locale.getDefault(), "%d user", matchedIndices.size()));

        for (int idx : matchedIndices) {
            JSONObject u = users.optJSONObject(idx);
            if (u == null) continue;

            View cardView = inflater.inflate(R.layout.item_user_card, containerUserCards, false);
            TextView tvName = cardView.findViewById(R.id.tvCardUserName);
            TextView tvMobile = cardView.findViewById(R.id.tvCardMobile);
            TextView tvBadge = cardView.findViewById(R.id.tvCardStatusBadge);
            TextView tvLenden = cardView.findViewById(R.id.tvCardLenden);
            TextView tvPaid = cardView.findViewById(R.id.tvCardPaid);
            TextView tvBaki = cardView.findViewById(R.id.tvCardBaki);
            Button btnTagada = cardView.findViewById(R.id.btnCardTagada);
            Button btnEdit = cardView.findViewById(R.id.btnCardEdit);
            Button btnDelete = cardView.findViewById(R.id.btnCardDelete);

            String name = u.optString("name", "Unknown");
            String mobile = u.optString("mobile", "");
            double lenden = u.optDouble("lenden", 0.0);
            double paid = u.optDouble("paid", 0.0);
            double due = Math.max(0.0, lenden - paid);

            tvName.setText(name);
            tvMobile.setText(mobile.isEmpty() ? "No mobile" : mobile);
            tvLenden.setText(String.format(Locale.getDefault(), "৳%.2f", lenden));
            tvPaid.setText(String.format(Locale.getDefault(), "৳%.2f", paid));
            tvBaki.setText(String.format(Locale.getDefault(), "৳%.2f", due));

            if (due > 0.005) {
                tvBadge.setText("! বাকি");
                tvBadge.setBackgroundColor(Color.parseColor("#FEE2E2"));
                tvBadge.setTextColor(Color.parseColor("#DC2626"));
            } else {
                tvBadge.setText("✓ পরিশোধিত");
                tvBadge.setBackgroundColor(Color.parseColor("#DCFCE7"));
                tvBadge.setTextColor(Color.parseColor("#16A34A"));
            }

            btnTagada.setOnClickListener(v -> sendTagadaReminder(name, mobile, due));
            btnEdit.setOnClickListener(v -> showEditUserDialog(idx, u));
            btnDelete.setOnClickListener(v -> confirmDeleteUser(idx, name));

            containerUserCards.addView(cardView);
        }
    }

    private void sendTagadaReminder(String name, String mobile, double due) {
        String msg = String.format(Locale.getDefault(),
                "প্রিয় %s, আপনার বকেয়া (বাকি) টাকার পরিমাণ ৳%.2f। অনুগ্রহ করে দ্রুত পরিশোধ করুন।",
                name, due);
        Intent sendIntent = new Intent(Intent.ACTION_SEND);
        sendIntent.setType("text/plain");
        sendIntent.putExtra(Intent.EXTRA_TEXT, msg);
        if (!mobile.isEmpty()) {
            sendIntent.putExtra("address", mobile);
        }
        startActivity(Intent.createChooser(sendIntent, "তাগাদা পাঠান"));
    }

    private void showEditUserDialog(int index, JSONObject userObj) {
        String name = userObj.optString("name", "");
        String method = userObj.optString("method", "bKash");
        double currentLenden = userObj.optDouble("lenden", 0.0);
        double currentPaid = userObj.optDouble("paid", 0.0);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 24, 40, 12);

        final EditText etAddPayment = new EditText(this);
        etAddPayment.setHint("জমা নেওয়া টাকা (Add Payment ৳)");
        etAddPayment.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);

        final EditText etAddLenden = new EditText(this);
        etAddLenden.setHint("নতুন ধার যোগ (Add Lenden ৳)");
        etAddLenden.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);

        layout.addView(etAddPayment);
        layout.addView(etAddLenden);

        new AlertDialog.Builder(this)
                .setTitle("Edit — " + name)
                .setView(layout)
                .setPositiveButton("Save", (d, w) -> {
                    try {
                        double addPay = etAddPayment.getText().toString().trim().isEmpty()
                                ? 0.0 : Double.parseDouble(etAddPayment.getText().toString().trim());
                        double addLen = etAddLenden.getText().toString().trim().isEmpty()
                                ? 0.0 : Double.parseDouble(etAddLenden.getText().toString().trim());

                        userObj.put("paid", currentPaid + addPay);
                        userObj.put("lenden", currentLenden + addLen);

                        JSONArray users = prefs.getUsers();
                        users.put(index, userObj);
                        prefs.saveUsers(users);

                        String nowTime = new SimpleDateFormat("hh:mm:ss a", Locale.getDefault()).format(new Date());
                        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

                        if (addPay > 0) {
                            prefs.addTransaction(name, today, method, addPay, "PAYMENT");
                            prefs.addLog("ADD_PAYMENT", name,
                                    String.format(Locale.getDefault(), "জমা নেওয়া: ৳%.2f (%s)", addPay, method), nowTime);
                        }
                        if (addLen > 0) {
                            prefs.addTransaction(name, today, method, -addLen, "LENDEN");
                            prefs.addLog("ADD_LENDEN", name,
                                    String.format(Locale.getDefault(), "নতুন ধার: ৳%.2f (%s)", addLen, method), nowTime);
                        }

                        if (prefs.hasFirebaseConfig()) {
                            FirebaseDynamicHelper.initFromPrefs(this, prefs);
                        }
                        refreshDashboard();
                        Toast.makeText(this, "Updated!", Toast.LENGTH_SHORT).show();
                    } catch (Exception e) {
                        Toast.makeText(this, "Invalid input", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void confirmDeleteUser(int index, String name) {
        new AlertDialog.Builder(this)
                .setTitle("Delete User")
                .setMessage(name + " এর হিসাব মুছে ফেলতে চান? (Lifetime Turnover অপরিবর্তিত থাকবে)")
                .setPositiveButton("Delete", (d, w) -> {
                    JSONArray users = prefs.getUsers();
                    JSONArray updated = new JSONArray();
                    for (int i = 0; i < users.length(); i++) {
                        if (i != index) {
                            updated.put(users.opt(i));
                        }
                    }
                    prefs.saveUsers(updated);
                    String nowTime = new SimpleDateFormat("hh:mm:ss a", Locale.getDefault()).format(new Date());
                    prefs.addLog("DELETE_USER", name, "গ্রাহক হিসাব মুছে ফেলা হয়েছে", nowTime);
                    if (prefs.hasFirebaseConfig()) {
                        FirebaseDynamicHelper.initFromPrefs(this, prefs);
                    }
                    refreshDashboard();
                    Toast.makeText(this, "User deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showKdCalculatorDialog() {
        final EditText inputBdt = new EditText(this);
        inputBdt.setHint("BD Taka লিখুন (যেমন 1500)");
        inputBdt.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);

        final TextView tvResult = new TextView(this);
        tvResult.setPadding(32, 24, 32, 8);
        tvResult.setText("0.000 KD (1 KD = 400 ৳)");

        inputBdt.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                try {
                    double bdt = Double.parseDouble(s.toString().trim());
                    double kd = bdt / 400.0;
                    tvResult.setText(String.format(Locale.getDefault(), "%.3f KD", kd));
                } catch (Exception e) {
                    tvResult.setText("0.000 KD");
                }
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(40, 24, 40, 16);
        box.addView(inputBdt);
        box.addView(tvResult);

        new AlertDialog.Builder(this)
                .setTitle("অটো রেট ও KD হিসাব")
                .setView(box)
                .setPositiveButton("Close", null)
                .show();
    }
}
