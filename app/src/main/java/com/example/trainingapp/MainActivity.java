package com.example.trainingapp;

import android.os.Bundle;
import android.view.MenuItem;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        BottomNavigationView bottomNav = findViewById(R.id.bottom_nav);

        //起動時にHomeFragmentを表示
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.container,new HomeFragment())
                .commit();

        //タブ切り替え時の処理
        bottomNav.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                Fragment fragment;
                int id = item.getItemId();

                if(id == R.id.nav_home){
                    fragment = new HomeFragment();
                }else if(id == R.id.nav_calendar){
                    fragment = new CalenderFragment();
                }else {
                    fragment = new InputFragment();
                }

                getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.container,fragment)
                        .commit();
                return true;
            }
        });
    }
}