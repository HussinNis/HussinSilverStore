package com.hussein.silverstore.firebase;

import android.util.Log;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.hussein.silverstore.models.CartItem;
import com.hussein.silverstore.models.Product;
import com.hussein.silverstore.models.User;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FirestoreManager {

    private static final String TAG = "FirestoreManager";
    private static final String COL_USERS = "users";
    private static final String COL_PRODUCTS = "products";
    private static final String COL_CARTS = "carts";
    private static final String SUB_ITEMS = "items";

    private static FirestoreManager instance;
    private FirebaseFirestore db;
    private FirebaseAuth auth;

    public interface Callback<T> {
        void onSuccess(T result);
        void onFailure(String error);
    }

    private FirestoreManager() {
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
    }

    public static FirestoreManager getInstance() {
        if (instance == null) instance = new FirestoreManager();
        return instance;
    }

    // ─── Users ────────────────────────────────────────────────

    public void createUser(User user, Callback<Void> callback) {
        db.collection(COL_USERS)
                .document(user.getUserId())
                .set(user)
                .addOnSuccessListener(unused -> callback.onSuccess(null))
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    // ─── Products ─────────────────────────────────────────────

    public void getProductsByCategory(String category, Callback<List<Product>> callback) {
        db.collection(COL_PRODUCTS)
                .whereEqualTo("category", category)
                .whereEqualTo("active", true)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<Product> products = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : querySnapshot) {
                        Product product = doc.toObject(Product.class);
                        product.setProductId(doc.getId());
                        products.add(product);
                    }
                    callback.onSuccess(products);
                })
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    public void seedProducts(Callback<Void> callback) {
        db.collection(COL_PRODUCTS).limit(1).get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.isEmpty()) {
                        performSeed(callback);
                    } else {
                        callback.onSuccess(null); // already seeded
                    }
                })
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    private void performSeed(Callback<Void> callback) {
        List<Map<String, Object>> products = buildSeedData();
        final int[] count = {0};
        for (Map<String, Object> p : products) {
            db.collection(COL_PRODUCTS).add(p)
                    .addOnSuccessListener(ref -> {
                        count[0]++;
                        if (count[0] == products.size()) callback.onSuccess(null);
                    })
                    .addOnFailureListener(e -> Log.e(TAG, "Seed error: " + e.getMessage()));
        }
    }

    private List<Map<String, Object>> buildSeedData() {
        List<Map<String, Object>> list = new ArrayList<>();

        // ── Bullion ──
        list.add(product("سبيكة 250 جرام", "bullion", 250, "فضة خالصة 999", true));
        list.add(product("سبيكة 500 جرام (نص كيلو)", "bullion", 500, "فضة خالصة 999", true));
        list.add(product("سبيكة 1 كيلوجرام", "bullion", 1000, "فضة خالصة 999", true));
        list.add(product("أونصة إيطالية", "bullion", 31.1, "إيطاليا", true));
        list.add(product("أونصة فرنسية", "bullion", 31.1, "فرنسا", true));
        list.add(product("أونصة سويسرية", "bullion", 31.1, "سويسرا", true));

        // ── Accessories ──
        list.add(product("خاتم رجالي فضة", "accessory", 8.0, "تصميم كلاسيك", true));
        list.add(product("خاتم نسائي فضة", "accessory", 5.5, "تصميم أنثوي", true));
        list.add(product("سوار رجالي فضة", "accessory", 22.0, "سلسلة كيوبي", true));
        list.add(product("سوار نسائي فضة", "accessory", 14.0, "تصميم زهري", true));
        list.add(product("سلسلة رجالية فضة", "accessory", 18.0, "طول 60 سم", true));
        list.add(product("سلسلة نسائية فضة", "accessory", 12.0, "طول 45 سم", true));
        list.add(product("قرط فضة نسائي", "accessory", 6.0, "زوج - تصميم دائري", true));
        list.add(product("دبوس كرافت فضة", "accessory", 9.0, "رجالي فاخر", true));

        return list;
    }

    private Map<String, Object> product(String name, String category, double weight, String origin, boolean active) {
        Map<String, Object> p = new HashMap<>();
        p.put("name", name);
        p.put("category", category);
        p.put("weightGrams", weight);
        p.put("origin", origin);
        p.put("active", active);
        return p;
    }

    // ─── Cart ─────────────────────────────────────────────────

    private String getCurrentUid() {
        if (auth.getCurrentUser() != null) return auth.getCurrentUser().getUid();
        return null;
    }

    public void addOrUpdateCartItem(CartItem item, Callback<Void> callback) {
        String uid = getCurrentUid();
        if (uid == null) { callback.onFailure("User not logged in"); return; }

        DocumentReference ref = db.collection(COL_CARTS)
                .document(uid)
                .collection(SUB_ITEMS)
                .document(item.getProductId());

        ref.get().addOnSuccessListener(snap -> {
            if (snap.exists()) {
                // Increment qty
                long existingQty = snap.getLong("qty") != null ? snap.getLong("qty") : 1;
                ref.update("qty", existingQty + 1)
                        .addOnSuccessListener(v -> callback.onSuccess(null))
                        .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
            } else {
                ref.set(item)
                        .addOnSuccessListener(v -> callback.onSuccess(null))
                        .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
            }
        }).addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    public void updateCartItemQty(String productId, int newQty, Callback<Void> callback) {
        String uid = getCurrentUid();
        if (uid == null) { callback.onFailure("Not logged in"); return; }

        if (newQty <= 0) {
            removeCartItem(productId, callback);
            return;
        }

        db.collection(COL_CARTS).document(uid)
                .collection(SUB_ITEMS).document(productId)
                .update("qty", newQty)
                .addOnSuccessListener(v -> callback.onSuccess(null))
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    public void removeCartItem(String productId, Callback<Void> callback) {
        String uid = getCurrentUid();
        if (uid == null) { callback.onFailure("Not logged in"); return; }

        db.collection(COL_CARTS).document(uid)
                .collection(SUB_ITEMS).document(productId)
                .delete()
                .addOnSuccessListener(v -> callback.onSuccess(null))
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    public void getCartItems(Callback<List<CartItem>> callback) {
        String uid = getCurrentUid();
        if (uid == null) { callback.onSuccess(new ArrayList<>()); return; }

        db.collection(COL_CARTS).document(uid)
                .collection(SUB_ITEMS)
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<CartItem> items = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : snapshot) {
                        CartItem item = doc.toObject(CartItem.class);
                        item.setProductId(doc.getId());
                        items.add(item);
                    }
                    callback.onSuccess(items);
                })
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    public void clearCart(Callback<Void> callback) {
        String uid = getCurrentUid();
        if (uid == null) { callback.onFailure("Not logged in"); return; }

        db.collection(COL_CARTS).document(uid)
                .collection(SUB_ITEMS).get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.isEmpty()) { callback.onSuccess(null); return; }
                    final int[] deleted = {0};
                    for (QueryDocumentSnapshot doc : snapshot) {
                        doc.getReference().delete().addOnSuccessListener(v -> {
                            deleted[0]++;
                            if (deleted[0] == snapshot.size()) callback.onSuccess(null);
                        });
                    }
                })
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    public void getCartItemCount(Callback<Integer> callback) {
        String uid = getCurrentUid();
        if (uid == null) { callback.onSuccess(0); return; }

        db.collection(COL_CARTS).document(uid)
                .collection(SUB_ITEMS).get()
                .addOnSuccessListener(snap -> callback.onSuccess(snap.size()))
                .addOnFailureListener(e -> callback.onSuccess(0));
    }
}
