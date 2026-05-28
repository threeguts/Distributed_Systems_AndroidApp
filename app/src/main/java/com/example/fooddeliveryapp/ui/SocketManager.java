package com.example.fooddeliveryapp.ui;

import com.example.fooddeliveryapp.Model.Store;
import com.example.fooddeliveryapp.Requests.FilterSearch;
import com.example.fooddeliveryapp.Requests.Purchase;
import com.example.fooddeliveryapp.Requests.Review;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import android.util.Log;

public class SocketManager {

    private static final String HOST = "10.0.2.2";
    private static final int PORT = 9090;

    private static SocketManager instance;
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private final AtomicBoolean isConnected = new AtomicBoolean(false);
    public final ExecutorService networkExecutor = Executors.newSingleThreadExecutor();

    private SocketManager(){
    }

    public static synchronized SocketManager getInstance() {
        if (instance == null) {
            instance = new SocketManager();
        }
        return instance;
    }

    public void connect() {
        if (isConnected.get()) {
            Log.d("SocketManager", "Already connected.");
            return;
        }

        networkExecutor.execute(() -> {
            try {
                if (socket == null || socket.isClosed()) {
                    Log.d("SocketManager", "Attempting to connect to " + HOST + ":" + PORT);
                    socket = new Socket(HOST, PORT);
                    out = new ObjectOutputStream(socket.getOutputStream());
                    out.flush();
                    in = new ObjectInputStream(socket.getInputStream());
                    isConnected.set(true);
                    Log.i("SocketManager", "Successfully connected to server.");
                }
            } catch (IOException e) {
                isConnected.set(false);
                Log.e("SocketManager", "Failed to connect to server: " + e.getMessage(), e);
            }
        });
    }

    public void disconnect() {
        if (!isConnected.get()) {
            Log.d("SocketManager", "Not connected, no need to disconnect.");
            return;
        }

        networkExecutor.execute(()->{
            try {
                if (out != null) {
                    out.close();
                }
                if (in != null) {
                    in.close();
                }
                if (socket != null && !socket.isClosed()) {
                    socket.close();
                }
                isConnected.set(false);
                Log.i("SocketManager", "Disconnected from server.");
            } catch (IOException e) {
                Log.e("SocketManager", "Error during disconnect: " + e.getMessage(), e);
            } finally {
                out = null;
                in = null;
                socket = null;

            }
        });
    }

    public boolean isConnected() {
        return isConnected.get();
    }

    public synchronized Object sendRequestAndReceiveResponse(Object request) throws IOException, ClassNotFoundException, IllegalStateException {
        if (!isConnected.get() || out == null || in == null) {
            throw new IllegalStateException("Not connected to server. Please call connect() first.");
        }

        out.reset();
        out.writeObject(request);
        out.flush();
        Log.d("SocketManager", "Sent request: " + request.getClass().getSimpleName());

        Object response = in.readObject();
        Log.d("SocketManager", "Received response: " + (response != null ? response.getClass().getSimpleName() : "null"));
        return response;
    }

    public ArrayList<Store> getAllStores() throws IOException, ClassNotFoundException, IllegalStateException {
        FilterSearch allStoresRequest = new FilterSearch(null, 0.0f, 0);
        Object response = sendRequestAndReceiveResponse(allStoresRequest);
        if (response instanceof ArrayList) {
            return (ArrayList<Store>) response;
        } else {
            throw new IOException("Unexpected response type for getAllStores: " + (response != null ? response.getClass().getName() : "null"));
        }
    }

    public ArrayList<Store> getFilteredStores(float lan, float lon) throws IOException, ClassNotFoundException, IllegalStateException {
        FilterSearch FilteredStoresRequest = new FilterSearch(lan, lon);
        Object response = sendRequestAndReceiveResponse(FilteredStoresRequest);
        if(response instanceof ArrayList){
            return (ArrayList<Store>) response;
        }else{
            throw new IOException("Unexpected response type for getAllStores: " + (response != null ? response.getClass().getName() : "null"));
        }
    }

    public ArrayList<Store> getFilteredStores(String foodCategory, float stars, int priceRange) throws IOException, ClassNotFoundException, IllegalStateException {
        FilterSearch filterRequest = new FilterSearch(foodCategory, stars, priceRange);
        Object response = sendRequestAndReceiveResponse(filterRequest);
        if (response instanceof ArrayList) {
            return (ArrayList<Store>) response;
        } else {
            throw new IOException("Unexpected response type for getFilteredStores: " + (response != null ? response.getClass().getName() : "null"));
        }
    }

    public String makePurchase(Purchase purchase) throws IOException, ClassNotFoundException, IllegalStateException {
        Object response = sendRequestAndReceiveResponse(purchase);
        if (response instanceof String) {
            return (String) response;
        } else {
            throw new IOException("Unexpected response type for makePurchase: " + (response != null ? response.getClass().getName() : "null"));
        }
    }

    public String submitReview(Review review) throws IOException, ClassNotFoundException, IllegalStateException {
        Object response = sendRequestAndReceiveResponse(review);
        if(response instanceof String){
            return (String) response;
        }else{
            throw new IOException("Unexpected response type for submitReview: " + (response != null ? response.getClass().getName() : "null"));
        }
    }

}