package com.example.myapplication;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;

public class AterLoginActivities extends AppCompatActivity {
    EditText emailEditText,passwordEditText;
    Button login_Btn;
    ProgressBar progressBar;
    TextView create_acc_btnTextview;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ater_login_activities);
        emailEditText=findViewById(R.id.email_edit_text);
        passwordEditText=findViewById(R.id.pass_edit_textviwe);

        login_Btn=findViewById(R.id.login_bt);
        progressBar=findViewById(R.id.prog_bar);
        create_acc_btnTextview=findViewById(R.id.create_new_acc);

        login_Btn.setOnClickListener(v->loginuser());
        create_acc_btnTextview.setOnClickListener(v->startActivities(new Intent[]{new Intent(AterLoginActivities.this,LoginActivity.class)}));



    }
    void loginuser(){
        String email=emailEditText.getText().toString();
        String pass=passwordEditText.getText().toString();

        boolean isvalided=valid_data(email,pass);
        if(!isvalided){
            return;
        }
        LogInAccInFirebase(email,pass);

    }
    void LogInAccInFirebase(String email,String pass){
        FirebaseAuth firebaseAuth=FirebaseAuth.getInstance();
        changeInProgress(true);
        firebaseAuth.signInWithEmailAndPassword(email,pass).addOnCompleteListener(new OnCompleteListener<AuthResult>() {
            @Override
            public void onComplete(@NonNull Task<AuthResult> task) {
                changeInProgress(false);
                if(task.isSuccessful()){
                  //login successful

                    if(firebaseAuth.getCurrentUser().isEmailVerified()){
                        //goto mainactivities
                        startActivities(new Intent[]{new Intent(AterLoginActivities.this,MainActivity.class)});
                        finish();
                    } else {
                        Utility.showToast(AterLoginActivities.this,"Email not verified,Please verify your email.");
                    }
                }else {
 
                    Utility.showToast(AterLoginActivities.this,task.getException().getLocalizedMessage());
                }
            }
        });

    }
    void changeInProgress(boolean inprogress){
        if(inprogress){
            progressBar.setVisibility(View.VISIBLE);
            login_Btn.setVisibility(View.GONE);
        }
        else {
            progressBar.setVisibility(View.GONE);
            login_Btn.setVisibility(View.VISIBLE);
        }
    }
    boolean valid_data(String mail,String pass){

        if(!Patterns.EMAIL_ADDRESS.matcher(mail).matches()){
            emailEditText.setError("Email is invalid");
            return  false;
        }
        if(pass.length()<6){
            passwordEditText.setError("password length is invaild");
            return false;
        }

        return true;

    }
}