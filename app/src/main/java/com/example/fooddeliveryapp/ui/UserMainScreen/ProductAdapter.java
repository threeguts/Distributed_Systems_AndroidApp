package com.example.fooddeliveryapp.ui.UserMainScreen;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatImageButton;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fooddeliveryapp.Model.Product;
import com.example.fooddeliveryapp.Model.Store;
import com.example.fooddeliveryapp.R;
import com.example.fooddeliveryapp.Requests.Purchase;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;


public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {
    Context context;
    ArrayList<Product> productModel;
    private final HashMap<Product, Integer> selectedProductQuantities = new HashMap<>();


    public ProductAdapter(Context context, ArrayList<Product> productModel){
        this.context=context;
        this.productModel=productModel;

        for(Product product : productModel){
            selectedProductQuantities.put(product, 0);
        }
    }


    @NonNull
    @Override
    public ProductAdapter.ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(context);
        View view = inflater.inflate(R.layout.restaurant_products_recycler_item, parent, false);
        return new ProductAdapter.ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductAdapter.ProductViewHolder holder, int position) {
        Product product = productModel.get(position);
        final int[] quantity = {0};
        holder.productName.setText(productModel.get(position).getProductName());
        float priceRange = productModel.get(position).getPrice();
        holder.productPrice.setText(String.valueOf(priceRange));


        holder.addButton.setOnClickListener(v->{
            if(quantity[0] < product.AvailableAmount) {
                quantity[0]++;
                //selectedProductQuantities.put(product, quantity[0] + 1);
                selectedProductQuantities.put(product, quantity[0]);
                holder.counter.setText(String.valueOf(quantity[0]));
            }
        });

        holder.deleteButton.setOnClickListener(v -> {
            if (quantity[0] > 0) {
                quantity[0]--;
                selectedProductQuantities.put(product, quantity[0] - 1);
                holder.counter.setText(String.valueOf(quantity[0]));
            }
        });
    }

    @Override
    public int getItemCount() {
        return productModel.size();
    }

    public static class ProductViewHolder extends RecyclerView.ViewHolder{
        TextView productName, productPrice, counter;
        AppCompatImageButton addButton, deleteButton;
        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            productName = itemView.findViewById(R.id.ProductName);
            productPrice = itemView.findViewById(R.id.ProductPrice);
            counter = itemView.findViewById(R.id.Counter);
            addButton = itemView.findViewById(R.id.addButton);
            deleteButton = itemView.findViewById(R.id.deleteButton);
        }
    }

    public ArrayList<Purchase> getSelectedPurchases(Store store) {
        ArrayList<Purchase> purchases = new ArrayList<>();
        for (Map.Entry<Product, Integer> entry : selectedProductQuantities.entrySet()) {
            int quantity = entry.getValue();
            if(quantity>0){
                purchases.add(new Purchase(store, entry.getKey(), quantity));
            }
        }
        return purchases;
    }

}