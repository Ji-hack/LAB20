package com.dev.phonebook;

import android.Manifest;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.*;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.*;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity
        implements EntryListAdapter.ActionHandler {

    private Button      btnImport, btnUpload, btnFind;
    private EditText    etSearch;
    private RecyclerView rvList;
    private EntryListAdapter adapter;
    private List<PhoneEntry> entries = new ArrayList<>();
    private PhoneApi    api;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnImport = findViewById(R.id.btnLoadContacts);
        btnUpload = findViewById(R.id.btnSyncContacts);
        btnFind   = findViewById(R.id.btnSearch);
        etSearch  = findViewById(R.id.etKeyword);
        rvList    = findViewById(R.id.recyclerViewContacts);

        rvList.setLayoutManager(new LinearLayoutManager(this));
        adapter = new EntryListAdapter(entries, this);
        rvList.setAdapter(adapter);

        api = NetworkClient.getInstance().create(PhoneApi.class);

        btnImport.setOnClickListener(v -> requestAndLoad());
        btnUpload.setOnClickListener(v -> uploadEntries());
        btnFind.setOnClickListener(v -> remoteSearch());

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void afterTextChanged(Editable s) {}
            @Override
            public void onTextChanged(CharSequence s, int st, int b, int c) {
                adapter.applyFilter(s.toString().trim());
            }
        });
    }

    // ── Permission handling ──────────────────────────────────────────────────

    private void requestAndLoad() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS)
                == PackageManager.PERMISSION_GRANTED) {
            importFromDevice();
        } else {
            permLauncher.launch(Manifest.permission.READ_CONTACTS);
        }
    }

    private final androidx.activity.result.ActivityResultLauncher<String> permLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), ok -> {
                if (ok) importFromDevice();
                else    Toast.makeText(this, "Permission denied", Toast.LENGTH_SHORT).show();
            });

    // ── Read device phonebook ────────────────────────────────────────────────

    private void importFromDevice() {
        entries.clear();
        Cursor cur = getContentResolver().query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                null, null, null,
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC"
        );
        if (cur != null) {
            while (cur.moveToNext()) {
                String name  = cur.getString(cur.getColumnIndexOrThrow(
                        ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME));
                String phone = cur.getString(cur.getColumnIndexOrThrow(
                        ContactsContract.CommonDataKinds.Phone.NUMBER));
                entries.add(new PhoneEntry(name, sanitize(phone)));
            }
            cur.close();
        }
        adapter.refresh(entries);
        ((TextView) findViewById(R.id.tvContactCount)).setText(entries.size() + " contacts");
        Toast.makeText(this, entries.size() + " contacts imported", Toast.LENGTH_SHORT).show();
    }

    private String sanitize(String raw) {
        return raw.replaceAll("[\\s\\-()]", "");
    }

    // ── Upload to server ─────────────────────────────────────────────────────

    private void uploadEntries() {
        if (entries.isEmpty()) {
            Toast.makeText(this, "Import contacts first", Toast.LENGTH_SHORT).show();
            return;
        }

        final int[] ok = {0}, dup = {0}, err = {0};
        final int   total = entries.size();

        for (PhoneEntry e : entries) {
            api.addContact(e).enqueue(new Callback<ServerReply>() {
                @Override
                public void onResponse(@NonNull Call<ServerReply> call,
                                       @NonNull Response<ServerReply> resp) {
                    if (resp.isSuccessful() && resp.body() != null) {
                        ServerReply r = resp.body();
                        if (r.isDuplicate())   dup[0]++;
                        else if (r.isSuccess()) ok[0]++;
                        else                    err[0]++;
                    } else {
                        err[0]++;
                    }
                    onUploadProgress(total, ok[0], dup[0], err[0]);
                }
                @Override
                public void onFailure(@NonNull Call<ServerReply> call, @NonNull Throwable t) {
                    err[0]++;
                    onUploadProgress(total, ok[0], dup[0], err[0]);
                }
            });
        }
    }

    private void onUploadProgress(int total, int ok, int dup, int err) {
        if (ok + dup + err < total) return;
        runOnUiThread(() -> {
            Toast.makeText(this,
                    ok + " added, " + dup + " duplicates, " + err + " errors",
                    Toast.LENGTH_LONG).show();
            pullMissingEntries();
        });
    }

    // ── Bidirectional sync ───────────────────────────────────────────────────

    private void pullMissingEntries() {
        List<String> localPhones = new ArrayList<>();
        for (PhoneEntry e : entries) localPhones.add(e.getPhone());

        Map<String, List<String>> payload = new HashMap<>();
        payload.put("phones", localPhones);

        api.checkSync(payload).enqueue(new Callback<SyncResult>() {
            @Override
            public void onResponse(@NonNull Call<SyncResult> call,
                                   @NonNull Response<SyncResult> resp) {
                if (resp.isSuccessful() && resp.body() != null) {
                    List<PhoneEntry> incoming = resp.body().getMissingOnApp();
                    if (incoming != null && !incoming.isEmpty()) {
                        for (PhoneEntry e : incoming) {
                            entries.add(e);
                            adapter.append(e);
                        }
                        Toast.makeText(MainActivity.this,
                                incoming.size() + " contact(s) pulled from server",
                                Toast.LENGTH_SHORT).show();
                    }
                }
            }
            @Override
            public void onFailure(@NonNull Call<SyncResult> call, @NonNull Throwable t) {}
        });
    }

    // ── Server search ────────────────────────────────────────────────────────

    private void remoteSearch() {
        String term = etSearch.getText().toString().trim();
        if (term.isEmpty()) {
            Toast.makeText(this, "Enter a name or number", Toast.LENGTH_SHORT).show();
            return;
        }
        api.findContacts(term).enqueue(new Callback<List<PhoneEntry>>() {
            @Override
            public void onResponse(@NonNull Call<List<PhoneEntry>> call,
                                   @NonNull Response<List<PhoneEntry>> resp) {
                if (resp.isSuccessful() && resp.body() != null) {
                    adapter.refresh(resp.body());
                    Toast.makeText(MainActivity.this,
                            resp.body().size() + " result(s)", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(@NonNull Call<List<PhoneEntry>> call, @NonNull Throwable t) {
                Toast.makeText(MainActivity.this, "Search failed", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ── Item tap: show details ───────────────────────────────────────────────

    @Override
    public void onTap(PhoneEntry entry, int pos) {
        String info =
                "Name   : " + entry.getName()  + "\n" +
                "Number : " + entry.getPhone() + "\n" +
                "Origin : " + (entry.getSource()    != null ? entry.getSource()    : "device") + "\n" +
                "Saved  : " + (entry.getCreated_at() != null ? entry.getCreated_at() : "—");

        new AlertDialog.Builder(this)
                .setTitle("Contact Details")
                .setMessage(info)
                .setPositiveButton("Close", null)
                .setNegativeButton("Delete", (d, w) -> doDelete(entry, pos))
                .show();
    }

    // ── Long press: confirm delete ───────────────────────────────────────────

    @Override
    public void onHold(PhoneEntry entry, int pos) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Contact")
                .setMessage("Remove " + entry.getName() + " from the server?")
                .setPositiveButton("Yes", (d, w) -> doDelete(entry, pos))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void doDelete(PhoneEntry entry, int pos) {
        if (entry.getId() <= 0) {
            adapter.deleteAt(pos);
            entries.remove(entry);
            return;
        }
        Map<String, Integer> body = new HashMap<>();
        body.put("id", entry.getId());

        api.removeContact(body).enqueue(new Callback<ServerReply>() {
            @Override
            public void onResponse(@NonNull Call<ServerReply> call,
                                   @NonNull Response<ServerReply> resp) {
                if (resp.isSuccessful() && resp.body() != null && resp.body().isSuccess()) {
                    adapter.deleteAt(pos);
                    entries.remove(entry);
                    Toast.makeText(MainActivity.this, "Contact removed", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(@NonNull Call<ServerReply> call, @NonNull Throwable t) {
                Toast.makeText(MainActivity.this, "Delete failed", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
