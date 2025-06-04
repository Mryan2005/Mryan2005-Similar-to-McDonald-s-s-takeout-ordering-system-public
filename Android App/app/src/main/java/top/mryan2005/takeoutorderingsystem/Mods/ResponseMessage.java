package top.mryan2005.takeoutorderingsystem.Mods;

import com.google.gson.annotations.SerializedName;

public class ResponseMessage<T> {
    @SerializedName("code")
    private int code;
    @SerializedName("message")
    private String message;
    @SerializedName("data")
    private T data;

    public int getCode() { return code; }
    public String getMessage() { return message; }
    public T getData() { return data; }
}