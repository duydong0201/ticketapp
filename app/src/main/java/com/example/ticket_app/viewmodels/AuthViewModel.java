package com.example.ticket_app.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.ticket_app.firebase.FirebaseHelper;
import com.example.ticket_app.models.User;

public class AuthViewModel extends ViewModel {
    private MutableLiveData<Boolean> loginResult = new MutableLiveData<>();
    private MutableLiveData<Boolean> registrationResult = new MutableLiveData<>();
    private MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private MutableLiveData<Boolean> isLoading = new MutableLiveData<>();

    public LiveData<Boolean> getLoginResult() { return loginResult; }
    public LiveData<Boolean> getRegistrationResult() { return registrationResult; }
    public LiveData<String> getErrorMessage() { return errorMessage; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }

    public void login(String email, String password) {
        isLoading.setValue(true);
        FirebaseHelper.getAuth().signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    isLoading.setValue(false);
                    if (task.isSuccessful()) {
                        loginResult.setValue(true);
                    } else {
                        errorMessage.setValue(task.getException().getMessage());
                        loginResult.setValue(false);
                    }
                });
    }

    public void register(String name, String email, String password) {
        isLoading.setValue(true);
        FirebaseHelper.getAuth().createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        String uid = task.getResult().getUser().getUid();
                        User user = new User(uid, name, email);
                        saveUserToFirestore(user);
                    } else {
                        isLoading.setValue(false);
                        errorMessage.setValue(task.getException().getMessage());
                        registrationResult.setValue(false);
                    }
                });
    }

    private void saveUserToFirestore(User user) {
        FirebaseHelper.getFirestore().collection("users").document(user.getId())
                .set(user)
                .addOnCompleteListener(task -> {
                    isLoading.setValue(false);
                    if (task.isSuccessful()) {
                        registrationResult.setValue(true);
                    } else {
                        errorMessage.setValue(task.getException().getMessage());
                        registrationResult.setValue(false);
                    }
                });
    }

    public void logout() {
        FirebaseHelper.getAuth().signOut();
    }
}
