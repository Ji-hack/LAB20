package com.dev.phonebook;

import java.util.List;
import java.util.Map;
import retrofit2.Call;
import retrofit2.http.*;

public interface PhoneApi {

    @POST("addContact.php")
    Call<ServerReply> addContact(@Body PhoneEntry entry);

    @GET("listContacts.php")
    Call<List<PhoneEntry>> listContacts();

    @GET("findContact.php")
    Call<List<PhoneEntry>> findContacts(@Query("q") String query);

    @POST("removeContact.php")
    Call<ServerReply> removeContact(@Body Map<String, Integer> body);

    @POST("checkSync.php")
    Call<SyncResult> checkSync(@Body Map<String, List<String>> body);
}
