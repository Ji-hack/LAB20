package com.dev.phonebook;

public class ServerReply {
    private boolean success;
    private String  message;
    private boolean duplicate;

    public boolean isSuccess()   { return success; }
    public String  getMessage()  { return message; }
    public boolean isDuplicate() { return duplicate; }
}
