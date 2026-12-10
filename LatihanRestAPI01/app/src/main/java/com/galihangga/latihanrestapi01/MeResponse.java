package com.galihangga.latihanrestapi01;

import com.google.gson.annotations.SerializedName;

public class MeResponse {
    @SerializedName("success")
    private Boolean success;
    @SerializedName("data")
    private User data;

    public Boolean getSuccess() {
        return success;
    }

    public User getData() {
        return data;
    }
}
