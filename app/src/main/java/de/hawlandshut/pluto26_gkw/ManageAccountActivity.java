package de.hawlandshut.pluto26_gkw;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class ManageAccountActivity extends AppCompatActivity implements View.OnClickListener{
    // 3.a Declare UI-Variables
    TextView mTextViewEmail;
    TextView mTextViewVerificationState;
    TextView mTextViewTechnicalId;
    Button mButtonSignOut;
    Button mButtonSendVerificationEmail;
    EditText mEditTextPassword;
    Button mButtonDeleteAccount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_manage_account);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Add a back arrow
        ActionBar actionBar = getSupportActionBar();
        assert actionBar != null;
        actionBar.setDisplayHomeAsUpEnabled(true);

        // 3.b Initialize UI Variables
        mTextViewEmail = findViewById( R.id.manageAccountEmail);
        mTextViewVerificationState = findViewById( R.id.manageAccountVerificationState);
        mTextViewTechnicalId = findViewById( R.id.manageAccountTechnicalId );
        mButtonSignOut = findViewById( R.id.manageAccountSignOut);
        mButtonSendVerificationEmail = findViewById(R.id.manageAccountSendVerificationMail);
        mEditTextPassword = findViewById( R.id.manageAccountPassword);
        mButtonDeleteAccount = findViewById( R.id.manageAccountDeleteAccount);

        // 3.c Listener für Buttons setzen
        mButtonSignOut.setOnClickListener( this );
        mButtonSendVerificationEmail.setOnClickListener( this );
        mButtonDeleteAccount.setOnClickListener( this );
    }

    @Override
    public void onClick(View view) {
        if ( view.getId() == R.id.manageAccountSignOut){
            Intent intent= new Intent(ManageAccountActivity.this , SignInActivity.class);
            startActivity(intent);
            doSignOut();
            return;
        }

        if ( view.getId() == R.id.manageAccountSendVerificationMail){
            doSendVerificationMail();
            return;
        }

        if ( view.getId() == R.id.manageAccountDeleteAccount){
            Intent intent1= new Intent(ManageAccountActivity.this , MainActivity.class);
            doDeleteAccount();
            return;
        }
    }

    private void doDeleteAccount() {

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "No user signed in", Toast.LENGTH_SHORT).show();
            return;
        }

        String password = mEditTextPassword.getText().toString().trim();
        if (password.isEmpty()) {
            Toast.makeText(this, "Enter password to delete account", Toast.LENGTH_LONG).show();
            return;
        }

        String email = user.getEmail();
        if (email == null) return;

        AuthCredential credential =
                EmailAuthProvider.getCredential(email, password);

        // 1️⃣ Re-authenticate
        user.reauthenticate(credential)
                .addOnSuccessListener(v -> {

                    // 2️⃣ Delete
                    user.delete()
                            .addOnSuccessListener(v2 -> {
                                Toast.makeText(this, "Account deleted", Toast.LENGTH_LONG).show();
                                startActivity(new Intent(this, SignInActivity.class));
                                finish();
                            })
                            .addOnFailureListener(e ->
                                    Toast.makeText(this, "Delete failed: " + e.getMessage(), Toast.LENGTH_LONG).show()
                            );
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Re-auth failed: " + e.getMessage(), Toast.LENGTH_LONG).show()
                );
    }


    private void doSendVerificationMail() {
        Toast.makeText(getApplicationContext(), "Pressed Send VeriMail", Toast.LENGTH_LONG).show();
    }

    private void doSignOut() {
        Toast.makeText(getApplicationContext(), "User will be signed out here", Toast.LENGTH_LONG).show();
    }
}