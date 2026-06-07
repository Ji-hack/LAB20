package com.dev.phonebook;

import java.util.List;

public class SyncResult {
    private List<PhoneEntry> missing_on_app;

    public List<PhoneEntry> getMissingOnApp() {
        return missing_on_app;
    }
}
