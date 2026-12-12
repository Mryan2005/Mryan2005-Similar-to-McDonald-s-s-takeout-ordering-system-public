package top.mryan2005.takeoutorderingsystem;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import top.mryan2005.takeoutorderingsystem.Mods.JWT;

public class MainActivity extends AppCompatActivity {

    private int currentFragmentId = R.id.nav_home;

    private void loadFragment(Fragment fragment) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        fragmentManager.beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        JWT.context = getApplicationContext();
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        BottomNavigationView nav = findViewById(R.id.nav_rent_view);
        if (savedInstanceState == null) {
            nav.setSelectedItemId(R.id.nav_home);
            loadFragment(new Index());
        } else {
            currentFragmentId = savedInstanceState.getInt("tab", R.id.nav_home);
        }
        nav.setOnItemSelectedListener(item -> {
            if (currentFragmentId != item.getItemId()) openTab(item.getItemId());
            return true;
        });
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putInt("tab", currentFragmentId);
        super.onSaveInstanceState(outState);
    }

    private void openTab(int tab) {
        currentFragmentId = tab;
        if (tab == R.id.nav_home) loadFragment(new Index());
        else if (tab == R.id.nav_menu) loadFragment(new MenuFragment());
        else if (tab == R.id.nav_robot) loadFragment(new RobotFragment());
        else if (!JWT.hasValidToken()) loadFragment(new LoginFragment());
        else if (tab == R.id.nav_order) loadFragment(new OrderformFragment());
        else loadFragment(new UserCenter());
    }

    void showLogin() {
        loadFragment(new LoginFragment());
    }

    void resumeAfterLogin() {
        openTab(currentFragmentId);
    }

    void signOut() {
        JWT.logout();
        top.mryan2005.takeoutorderingsystem.util.CartManager.getInstance().clearCart();
        showLogin();
    }
}
