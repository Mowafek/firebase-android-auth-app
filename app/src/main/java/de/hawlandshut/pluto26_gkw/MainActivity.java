package de.hawlandshut.pluto26_gkw;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException;
import com.google.firebase.auth.FirebaseUser;

import java.util.concurrent.Executor;

import de.hawlandshut.pluto26_gkw.test.Test;

public class MainActivity extends AppCompatActivity {
    private static final String TAG = "xxx MainActivity";
    private CustomAdapter mAdapter;
    private RecyclerView mRecyclerView;

    // TODO Only for testing - remove later
    private static final String TEST_MAIL = "fhgreipl@gmail.com";
    private static final String TEST_PASSWORD = "123456";

    private void createAccount(String email, String password) {

        FirebaseAuth mAuth = FirebaseAuth.getInstance();

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {

                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        Toast.makeText(this, "Account created: " + user.getEmail(), Toast.LENGTH_LONG).show();
                        Log.d("AUTH", "User created: " + user.getUid());
                    } else {
                        Exception e = task.getException();
                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        Log.e("AUTH", "Create failed", e);
                    }
                });
    }

    //Beobachtungen:
    //USER ist nach CreatAccount authentifiziert(automatisch angemeldet)
    //Signout braucht keine firebase zugriff(server)
    private void authSignOut() {
        FirebaseAuth auth = FirebaseAuth.getInstance();

        if (auth.getCurrentUser() != null) {
            auth.signOut();
            Toast.makeText(this, "User signed out", Toast.LENGTH_SHORT).show();
            Log.d("AUTH", "Sign out successful.");

            // Redirect to SignInActivity
            //Intent intent = new Intent(this, SignInActivity.class);
            //startActivity(intent);
            //finish(); // verhindert, dass man zurückgehen kann
        } else {
            Toast.makeText(this, "No user signed in", Toast.LENGTH_SHORT).show();
            Log.d("AUTH", "Sign out ignored (no user).");
        }
    }

    private void authSignIn(String email, String password) {
        FirebaseAuth mAuth = FirebaseAuth.getInstance();
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener((Executor) this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        Log.d(TAG, "signInWithEmail:success");
                    } else {
                        Log.w(TAG, "signInWithEmail:failure", task.getException());
                    }
                });




    }
    private void deleteAccount() {
        FirebaseAuth mAuth = FirebaseAuth.getInstance();
        FirebaseUser user = mAuth.getCurrentUser();

        if (user == null) {
            Toast.makeText(this, "No user signed in", Toast.LENGTH_SHORT).show();
            return;
        }

        // Sicherheitsabfrage mit AlertDialog
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Delete Account")
                .setMessage("Are you sure you want to delete your account? This action cannot be undone!")
                .setPositiveButton("Delete", (dialog, which) -> {
                    // Account löschen
                    user.delete()
                            .addOnCompleteListener(task -> {
                                if (task.isSuccessful()) {
                                    Toast.makeText(MainActivity.this, "Account deleted successfully", Toast.LENGTH_LONG).show();
                                    Log.d(TAG, "User account deleted.");

                                    // Optional: Zurück zum Login oder Hauptbildschirm
                                    mAuth.signOut();

                                    // Zur SignInActivity navigieren
                                    Intent intent = new Intent(MainActivity.this, SignInActivity.class);
                                    startActivity(intent);
                                    finish();
                                } else {
                                    // Fehlerbehandlung
                                    Exception exception = task.getException();
                                    Toast.makeText(MainActivity.this, "Failed to delete account: " + exception.getMessage(), Toast.LENGTH_LONG).show();
                                    Log.e(TAG, "Delete account failed", exception);

                                }
                            });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Comment
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        FirebaseAuth mAuth = FirebaseAuth.getInstance();
        mAuth = FirebaseAuth.getInstance();   // ← FEHLTE BEI DIR!

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        mAdapter = new CustomAdapter();
        mAdapter.mPostList = Test.createPostList(3);

        mRecyclerView = (RecyclerView) findViewById(R.id.recycler_view);
        mRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        mRecyclerView.setAdapter(mAdapter);

        // TODO: Am Ende löschen
        Log.d(TAG, "onCreate called");
    }

    @Override
    public void onStart() {
        super.onStart();
        // Check if user is signed in (non-null) and update UI accordingly.
        FirebaseAuth mAuth = FirebaseAuth.getInstance();
        FirebaseUser user = mAuth.getCurrentUser();
        if(user != null){
            user.reload();
        }
        //Intent intent = new Intent(getApplication(), PostActivity.class);
        //startActivity(intent);
    }

    // Erzeugen des Menues oben rechts mit den drei Punkten.
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.menu_main, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.menu_delete) {
            deleteAccount();
            return true;
        }

        if (item.getItemId() == R.id.menu_sign_in) {
            // Starte die SignInActivity für die Anmeldung
            Intent intent = new Intent(this, SignInActivity.class);
            startActivity(intent);
            return true;
        }
                if (item.getItemId() == R.id.menu_sign_out) {
                    authSignOut();
                    return true;
                }

                if (item.getItemId() == R.id.menu_test_auth) {

                    FirebaseAuth auth = FirebaseAuth.getInstance();
                    FirebaseUser user = auth.getCurrentUser();

                    if (user == null) {

                        auth.createUserWithEmailAndPassword(TEST_MAIL, TEST_PASSWORD)
                                .addOnSuccessListener(result -> {
                                    Toast.makeText(this, "User created: " + result.getUser().getEmail(), Toast.LENGTH_LONG).show();
                                })
                                .addOnFailureListener(e -> {

                                    // If account already exists → sign in instead
                                    auth.signInWithEmailAndPassword(TEST_MAIL, TEST_PASSWORD)
                                            .addOnSuccessListener(res -> {
                                                Toast.makeText(this, "Signed in: " + res.getUser().getEmail(), Toast.LENGTH_LONG).show();
                                            })
                                            .addOnFailureListener(err2 -> {
                                                Toast.makeText(this, "Error: " + err2.getMessage(), Toast.LENGTH_LONG).show();
                                            });
                                });

                    } else {
                        // Already logged in
                        Toast.makeText(this, "User already signed in: " + user.getEmail(), Toast.LENGTH_LONG).show();
                    }

                    return true;
                }

                return super.onOptionsItemSelected(item);
            }

            @Override
            protected void onResume () {
                Log.d(TAG, "onResume called");
                super.onResume();
            }

            @Override
            protected void onPause () {
                Log.d(TAG, "onPause called");
                super.onPause();
            }

            @Override
            protected void onStop () {
                Log.d(TAG, "onStop called");
                super.onStop();
            }

            @Override
            protected void onDestroy () {
                Log.d(TAG, "onDestroy called");
                super.onDestroy();
            }
        }


