package com.hussein.silverstore.firebase;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.hussein.silverstore.models.User;

public class AuthManager {

    private static AuthManager instance;
    private FirebaseAuth auth;

    public interface AuthCallback {
        void onSuccess(FirebaseUser user);
        void onFailure(String error);
    }

    private AuthManager() {
        auth = FirebaseAuth.getInstance();
    }

    public static AuthManager getInstance() {
        if (instance == null) instance = new AuthManager();
        return instance;
    }

    public void register(String email, String password, String name, AuthCallback callback) {
        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    FirebaseUser fbUser = result.getUser();
                    if (fbUser != null) {
                        // Save user to Firestore
                        User user = new User(fbUser.getUid(), email, name);
                        FirestoreManager.getInstance().createUser(user, new FirestoreManager.Callback<Void>() {
                            @Override
                            public void onSuccess(Void result) {
                                callback.onSuccess(fbUser);
                            }
                            @Override
                            public void onFailure(String error) {
                                // Auth succeeded but Firestore failed - still proceed
                                callback.onSuccess(fbUser);
                            }
                        });
                    } else {
                        callback.onFailure("فشل إنشاء الحساب");
                    }
                })
                .addOnFailureListener(e -> callback.onFailure(translateError(e.getMessage())));
    }

    public void login(String email, String password, AuthCallback callback) {
        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    if (result.getUser() != null) {
                        callback.onSuccess(result.getUser());
                    } else {
                        callback.onFailure("فشل تسجيل الدخول");
                    }
                })
                .addOnFailureListener(e -> callback.onFailure(translateError(e.getMessage())));
    }

    public void logout() {
        auth.signOut();
    }

    public FirebaseUser getCurrentUser() {
        return auth.getCurrentUser();
    }

    public boolean isLoggedIn() {
        return auth.getCurrentUser() != null;
    }

    private String translateError(String error) {
        if (error == null) return "خطأ غير معروف";
        if (error.contains("email address is already in use")) return "هذا البريد مستخدم بالفعل";
        if (error.contains("no user record")) return "لا يوجد حساب بهذا البريد";
        if (error.contains("password is invalid") || error.contains("wrong-password")) return "كلمة المرور غير صحيحة";
        if (error.contains("badly formatted")) return "صيغة البريد الإلكتروني غير صحيحة";
        if (error.contains("network error")) return "تعذر الاتصال بالإنترنت";
        return "فشل العملية، حاول مجدداً";
    }
}
