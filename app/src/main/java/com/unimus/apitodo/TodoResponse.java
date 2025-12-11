


package com.unimus.apitodo;
import java.util.List;
public class TodoResponse {
    private boolean status;
    private List<Todo> data;
    // Tambahkan getter method
    public boolean isStatus() {
        return status;
    }
    public List<Todo> getData() {
        return data;
    }
}
