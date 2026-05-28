package com.example.fooddeliveryapp.ui.UserMainScreen;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.fooddeliveryapp.R;
import com.example.fooddeliveryapp.Model.Store;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;


public class StoreAdapter extends RecyclerView.Adapter<StoreAdapter.StoreViewHolder> {
    Context context;
    ArrayList<Store> storeModel;

    //hardcoded mapping of store names to drawable resource IDs
    private final Map<String, Integer> storeLogoMap;

    public StoreAdapter(Context context, ArrayList<Store> storeModel){
        this.context = context;
        this.storeModel = storeModel;

        storeLogoMap = new HashMap<>();

        storeLogoMap.put("Pizza Place1", R.drawable.pizza1);
        storeLogoMap.put("Burger Bistro", R.drawable.burger1);
        storeLogoMap.put("Sushi World", R.drawable.sushi1);
        storeLogoMap.put("Taco Town", R.drawable.tacos);
        storeLogoMap.put("Pasta Palace", R.drawable.pasta);

    }

    @NonNull
    @Override
    public StoreAdapter.StoreViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(context);
        View view = inflater.inflate(R.layout.restaurants_recycler_item, parent, false);
        return new StoreAdapter.StoreViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StoreAdapter.StoreViewHolder holder, int position) {
        final Store currentStore = storeModel.get(position);

        holder.storeName.setText(currentStore.getStoreName());
        holder.storeCategory.setText(currentStore.getFoodCategory());
        int priceRange = currentStore.getPriceRange();
        holder.storeRating.setText("$".repeat(Math.max(1, priceRange)));

        Integer logoResId = storeLogoMap.get(currentStore.getStoreName());
        if (logoResId != null) {
            holder.logo.setImageResource(logoResId);
        } else {
            holder.logo.setImageResource(R.drawable.no_res_found);
        }

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, StoreProductsActivity.class);
            intent.putExtra("selected_store", currentStore);
            context.startActivity(intent);
        });
    }


    @Override
    public int getItemCount() {
        return storeModel.size();
    }

    public void setStores(ArrayList<Store> newStores) {
        this.storeModel.clear();
        this.storeModel.addAll(newStores);
        notifyDataSetChanged();
    }


    public static class StoreViewHolder extends RecyclerView.ViewHolder{
        ImageView logo;
        TextView storeName, storeCategory, storeRating;
        public StoreViewHolder(@NonNull View itemView) {
            super(itemView);

            logo = itemView.findViewById(R.id.StoreLogo);
            storeName = itemView.findViewById(R.id.textStoreName);
            storeCategory = itemView.findViewById(R.id.textStoreCategory);
            storeRating = itemView.findViewById(R.id.textStoreRating);
        }

    }
}
