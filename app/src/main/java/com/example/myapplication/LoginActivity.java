package com.example.myapplication;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.ktx.Firebase;

public class LoginActivity extends AppCompatActivity {
     EditText emailEditText,passwordEditText,confirmPasswordEditText;
     Button createAccBtn;
     ProgressBar progressBar;
     TextView login_btn;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        emailEditText=findViewById(R.id.email_edit_text);
        passwordEditText=findViewById(R.id.pass_edit_textviwe);
        confirmPasswordEditText=findViewById(R.id.cfpass_edit_text);
        createAccBtn=findViewById(R.id.create_acc);
        progressBar=findViewById(R.id.prog_bar);
        login_btn=findViewById(R.id.login_textview_btn);

        createAccBtn.setOnClickListener(v->createAcc());
        login_btn.setOnClickListener(v->finish());

    }
    void createAcc(){
        String email=emailEditText.getText().toString();
        String pass=passwordEditText.getText().toString();
        String confirmpass=confirmPasswordEditText.getText().toString();
        boolean isvalided=valid_data(email,pass,confirmpass);
        if(!isvalided){
            return;
        }
        createAccountInFirebase(email,pass);
    }
    void createAccountInFirebase(String email,String password){
        changeInProgress(true);
        FirebaseAuth firebaseAuth= FirebaseAuth.getInstance();
        firebaseAuth.createUserWithEmailAndPassword(email,password).addOnCompleteListener(LoginActivity.this, new OnCompleteListener<AuthResult>() {
            @Override
            public void onComplete(@NonNull Task<AuthResult> task) {
                changeInProgress(false);
                 if(task.isSuccessful()){
                     //create acc is done
                     Toast.makeText(LoginActivity.this,"Successfully create account,Check email to verify",Toast.LENGTH_SHORT).show();
                     firebaseAuth.getCurrentUser().sendEmailVerification();
                     firebaseAuth.signOut();
                     finish();
                 }
                 else {
                     //failure
                     Toast.makeText(LoginActivity.this,task.getException().getLocalizedMessage(),Toast.LENGTH_SHORT).show();
                 }
            }
        });

    }
    void changeInProgress(boolean inprogress){
        if(inprogress){
            progressBar.setVisibility(View.VISIBLE);
            createAccBtn.setVisibility(View.GONE);
        }
        else {
            progressBar.setVisibility(View.GONE);
            createAccBtn.setVisibility(View.VISIBLE);
        }
    }
    boolean valid_data(String mail,String pass,String confirmpass){

        if(!Patterns.EMAIL_ADDRESS.matcher(mail).matches()){
            emailEditText.setError("Email is invalid");
            return  false;
        }
        if(pass.length()<6){
            passwordEditText.setError("password length is invaild");
            return false;
        }
        if(!pass.equals(confirmpass)){
            confirmPasswordEditText.setError("password not matched");
            return false;
        }
        return true;

    }
}