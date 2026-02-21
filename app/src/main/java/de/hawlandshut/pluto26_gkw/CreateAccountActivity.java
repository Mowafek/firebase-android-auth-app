package de.hawlandshut.pluto26_gkw;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FieldValue;
import java.util.HashMap;
import java.util.Map;


public class CreateAccountActivity extends AppCompatActivity
implements View.OnClickListener{

    private EditText mEditTextEMail;
    private EditText mEditTextPassword1;
    private EditText mEditTextPassword2;
    private Button mButtonCreateAccount;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_create_account);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        mEditTextEMail =  findViewById(R.id.createAccountEmail);
        mEditTextPassword1 =  findViewById(R.id.createAccountPassword1);
        mEditTextPassword2 =  findViewById(R.id.createAccountPassword2);
        mButtonCreateAccount = findViewById( R.id.createAccountButtonCreateAccount);

        mButtonCreateAccount.setOnClickListener( this );

        // TODO: Presets for testing - remove for prod
        mEditTextEMail.setText("xxx@gmail.com");
        mEditTextPassword1.setText("123456");
        mEditTextPassword2.setText("123456");
    }

    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.createAccountButtonCreateAccount){
            doCreateAccount();
        }
    }

    private void doCreateAccount() {
        String email = mEditTextEMail.getText().toString().trim();
        String pw1 = mEditTextPassword1.getText().toString().trim();
        String pw2 = mEditTextPassword2.getText().toString().trim();

        if (email.isEmpty() || pw1.isEmpty() || pw2.isEmpty()) {
            Toast.makeText(this, "Fields missing", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!pw1.equals(pw2)) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
            return;
        }

        mAuth.createUserWithEmailAndPassword(email, pw1)
                .addOnCompleteListener(this, task -> {
                    if (!task.isSuccessful()) {
                        Toast.makeText(this,
                                "Create failed: " + task.getException().getMessage(),
                                Toast.LENGTH_LONG).show();
                        return;
                    }

                    FirebaseUser user = mAuth.getCurrentUser();
                    if (user == null) {
                        Toast.makeText(this, "User is null after create", Toast.LENGTH_LONG).show();
                        return;
                    }

                    // ✅ Firestore user profile
                    Map<String, Object> profile = new HashMap<>();
                    profile.put("email", user.getEmail());
                    profile.put("uid", user.getUid());
                    profile.put("createdAt", FieldValue.serverTimestamp());
                    profile.put("lastLogin", FieldValue.serverTimestamp());

                    db.collection("users")
                            .document(user.getUid())
                            .set(profile)
                            .addOnSuccessListener(unused -> {
                                Toast.makeText(this,
                                        "Account + Profile created!",
                                        Toast.LENGTH_LONG).show();

                                // Optional: weiterleiten
                                // startActivity(new Intent(this, ManageAccountActivity.class));
                                // finish();
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(this,
                                        "Profile save failed: " + e.getMessage(),
                                        Toast.LENGTH_LONG).show();
                            });
                });
    }

}

