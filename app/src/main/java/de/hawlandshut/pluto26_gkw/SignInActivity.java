package de.hawlandshut.pluto26_gkw;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;


public class SignInActivity extends AppCompatActivity implements View.OnClickListener {

    private static final String TAG = SignInActivity.class.getSimpleName();

    EditText mEditTextEmail;
    EditText mEditTextPassword;
    Button mButtonSignIn;
    Button mButtonResetPassword;
    Button mButtonCreateAccount;

    FirebaseAuth mAuth;   // Wichtig!
    FirebaseFirestore db;


    private final String TESTMAIL = "fhgreipl@gmail.com";
    private final String TESTPASSWORD = "123456";

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_sign_in);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // -------------------------------
        // WICHTIG: FirebaseAuth initialisieren
        // -------------------------------
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();


        // Initialize UI
        mEditTextEmail = findViewById(R.id.signInEditTextEMail);
        mEditTextPassword = findViewById(R.id.signInEditTextPassword);
        mButtonSignIn = findViewById(R.id.signInButtonSignIn);
        mButtonResetPassword = findViewById(R.id.signInButtonResetPassword);
        mButtonCreateAccount = findViewById(R.id.signInButtonCreateAccount);

        // Listeners
        mButtonSignIn.setOnClickListener(this);
        mButtonResetPassword.setOnClickListener(this);
        mButtonCreateAccount.setOnClickListener(this);

        // Nur Testing
        mEditTextEmail.setText(TESTMAIL);
        mEditTextPassword.setText(TESTPASSWORD);
    }

    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.signInButtonSignIn) {
            doSignIn();
            return;
        }
        if (view.getId() == R.id.signInButtonResetPassword) {
            doResetPassword();
            return;
        }
        if (view.getId() == R.id.signInButtonCreateAccount) {
            Intent intent = new Intent(SignInActivity.this, CreateAccountActivity.class);
            startActivity(intent);
            return;
        }
    }

    // -----------------------------------------------------
    //  FIREBASE: Passwort zurücksetzen (original Doku)
    // -----------------------------------------------------
    private void doResetPassword() {

        String email = mEditTextEmail.getText().toString().trim();

        if (email.isEmpty()) {
            Toast.makeText(this, "Bitte E-Mail eingeben", Toast.LENGTH_SHORT).show();
            return;
        }

        mAuth.sendPasswordResetEmail(email)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(this,
                                "Password reset email sent.",
                                Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(this,
                                "Reset failed: " + task.getException().getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    // -----------------------------------------------------
    //  FIREBASE SIGN-IN (COPY FROM FIREBASE WEBSITE)
    // -----------------------------------------------------
    private void doSignIn() {

        String email = mEditTextEmail.getText().toString().trim();
        String password = mEditTextPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Email oder Passwort fehlt!", Toast.LENGTH_SHORT).show();
            return;
        }

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {

                    if (task.isSuccessful()) {
                        Log.d(TAG, "signInWithEmail:success");

                        FirebaseUser user = mAuth.getCurrentUser(); // ✅ HIER holen

                        if (user != null) {
                            // ✅ Firestore update NUR nach erfolgreichem Login
                            db.collection("users")
                                    .document(user.getUid())
                                    .set(
                                            new java.util.HashMap<String, Object>() {{
                                                put("email", user.getEmail());
                                                put("uid", user.getUid());
                                                put("lastLogin", FieldValue.serverTimestamp());
                                            }},
                                            com.google.firebase.firestore.SetOptions.merge()
                                    );
                        }

                        Toast.makeText(this,
                                "Signed in: " + user.getEmail(),
                                Toast.LENGTH_LONG).show();

                        Intent intent = new Intent(SignInActivity.this, ManageAccountActivity.class);
                        startActivity(intent);
                        finish();

                    } else {
                        Log.w(TAG, "signInWithEmail:failure", task.getException());
                        Toast.makeText(this,
                                "Login failed: " + task.getException().getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });


    }


    private void doGotoCreateAccount() {
        Toast.makeText(getApplicationContext(), "Pressed Create Account", Toast.LENGTH_LONG).show();
    }


}