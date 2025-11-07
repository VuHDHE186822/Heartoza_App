package com.sapphire.heartoza_app.activity;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.NavigationUI;

import com.google.android.material.badge.BadgeDrawable;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.sapphire.heartoza_app.R;

public class MainActivity extends AppCompatActivity {
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        NavController nav = Navigation.findNavController(this, R.id.nav_host);
        BottomNavigationView bottom = findViewById(R.id.bottom_nav);
        NavigationUI.setupWithNavController(bottom, nav);

        // Badge giỏ hàng (tuỳ chọn)
//        BadgeDrawable badge = bottom.getOrCreateBadge(R.id.nav_cart);
//        badge.setVisible(false); // show khi có số lượng
        // khi thay đổi giỏ: badge.setNumber(count); badge.setVisible(count>0);
    }
}
