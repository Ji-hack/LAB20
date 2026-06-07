package com.dev.phonebook;

public class PhoneEntry {
    private int    entryId;
    private String fullName;
    private String phoneNumber;
    private String origin;
    private String addedAt;

    public PhoneEntry() {}

    public PhoneEntry(String fullName, String phoneNumber) {
        this.fullName    = fullName;
        this.phoneNumber = phoneNumber;
    }

    // Getters
    public int    getId()        { return entryId; }
    public String getName()      { return fullName; }
    public String getPhone()     { return phoneNumber; }
    public String getSource()    { return origin; }
    public String getCreated_at(){ return addedAt; }

    // Setters
    public void setId(int id)              { this.entryId     = id; }
    public void setName(String n)          { this.fullName    = n; }
    public void setPhone(String p)         { this.phoneNumber = p; }
    public void setSource(String s)        { this.origin      = s; }
    public void setCreated_at(String d)    { this.addedAt     = d; }
}
