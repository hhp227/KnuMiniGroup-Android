package com.hhp227.knu_minigroup.activity;

import android.Manifest;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.MenuItem;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.model.GlideUrl;
import com.bumptech.glide.load.model.LazyHeaders;
import com.bumptech.glide.request.RequestOptions;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.initialization.InitializationStatus;
import com.google.android.gms.ads.initialization.OnInitializationCompleteListener;
import com.google.android.material.navigation.NavigationView;
import com.hhp227.knu_minigroup.R;
import com.hhp227.knu_minigroup.app.AppController;
import com.hhp227.knu_minigroup.app.EndPoint;
import com.hhp227.knu_minigroup.databinding.ActivityMainBinding;
import com.hhp227.knu_minigroup.databinding.NavHeaderMainBinding;
import com.hhp227.knu_minigroup.fragment.BusFragment;
import com.hhp227.knu_minigroup.fragment.ChatListFragment;
import com.hhp227.knu_minigroup.fragment.GroupMainFragment;
import com.hhp227.knu_minigroup.fragment.MealFragment;
import com.hhp227.knu_minigroup.fragment.SeatFragment;
import com.hhp227.knu_minigroup.fragment.TimetableFragment;
import com.hhp227.knu_minigroup.fragment.UnivNoticeFragment;
import com.hhp227.knu_minigroup.handler.OnActivityMainEventListener;
import com.hhp227.knu_minigroup.helper.InjectorUtils;
import com.hhp227.knu_minigroup.helper.StoreHelper;
import com.hhp227.knu_minigroup.viewmodel.MainViewModel;

public class MainActivity extends AppCompatActivity implements OnActivityMainEventListener {
    private ActivityMainBinding mBinding;

    private MainViewModel mViewModel;

    private ActionBarDrawerToggle mDrawerToggle;

    private ActivityResultLauncher<Intent> mProfileActivityResultLauncher;

    private AlertDialog mUpdateDialog;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mBinding = DataBindingUtil.setContentView(this, R.layout.activity_main);
        mViewModel = new ViewModelProvider(this, InjectorUtils.provideViewModelFactory()).get(MainViewModel.class);
        mProfileActivityResultLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), new ActivityResultCallback<ActivityResult>() {
            @Override
            public void onActivityResult(ActivityResult result) {
                if (result.getResultCode() == RESULT_OK) {
                    // TODO 추후 없어질 코드
                    updateProfileImage();
                }
            }
        });

        if (savedInstanceState == null) {
            requestNotificationPermission();
        }

        // Sample AdMob app ID: ca-app-pub-3940256099942544~3347511713
        MobileAds.initialize(this, new OnInitializationCompleteListener() {
            @Override
            public void onInitializationComplete(InitializationStatus initializationStatus) {
                getString(R.string.admob_app_id);
            }
        });
        // 화면이 다시 만들어질 때는 보고 있던 화면과 선택된 메뉴가 함께 복원된다
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction().replace(R.id.content_frame, new GroupMainFragment()).commit();
            mBinding.navView.setCheckedItem(R.id.nav_menu1);
        }
        mBinding.navView.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                if (!item.isChecked()) {
                    Fragment fragment = null;

                    switch (item.getItemId()) {
                        case R.id.nav_menu1:
                            fragment = GroupMainFragment.newInstance();
                            break;
                        case R.id.nav_menu2:
                            fragment = UnivNoticeFragment.newInstance();
                            break;
                        case R.id.nav_menu3:
                            fragment = TimetableFragment.newInstance();
                            break;
                        case R.id.nav_menu4:
                            fragment = SeatFragment.newInstance();
                            break;
                        case R.id.nav_menu5:
                            fragment = BusFragment.newInstance();
                            break;
                        case R.id.nav_menu6:
                            fragment = MealFragment.newInstance();
                            break;
                        case R.id.nav_menu7:
                            fragment = ChatListFragment.newInstance();
                            break;
                        case R.id.nav_menu8:
                            logout();
                            break;
                    }
                    if (fragment != null) {
                        FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();

                        fragmentTransaction.replace(R.id.content_frame, fragment);
                        fragmentTransaction.commit();
                    }
                }
                mBinding.drawerLayout.closeDrawer(GravityCompat.START);
                return true;
            }
        });
        subscribeUi(NavHeaderMainBinding.bind(mBinding.navView.getHeaderView(0)));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // 화면이 다시 만들어지면 ViewModel에 남아있는 값으로 다시 띄운다
        if (mUpdateDialog != null) {
            mUpdateDialog.dismiss();
            mUpdateDialog = null;
        }
        mBinding.drawerLayout.removeDrawerListener(mDrawerToggle);
        mBinding = null;
        mProfileActivityResultLauncher = null;
    }

    @Override
    public void onBackPressed() {
        if (mBinding.drawerLayout.isDrawerOpen(GravityCompat.START))
            mBinding.drawerLayout.closeDrawer(GravityCompat.START);
        else
            super.onBackPressed();
    }

    @Override
    public void onProfileImageClick() {
        mProfileActivityResultLauncher.launch(new Intent(getApplicationContext(), ProfileActivity.class));
    }

    public void setAppBar(Toolbar toolbar, String title) {
        setTitle(title);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            mDrawerToggle = new ActionBarDrawerToggle(this, mBinding.drawerLayout, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        }
        mBinding.drawerLayout.addDrawerListener(mDrawerToggle);
        mDrawerToggle.syncState();
    }

    public void updateProfileImage() {
        mViewModel.setUser(AppController.getInstance().getPreferenceManager().getUser());
    }

    public void logout() {
        Intent intent = new Intent(MainActivity.this, LoginActivity.class);

        mViewModel.logout();
        startActivity(intent);
        finish();
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), new ActivityResultCallback<Boolean>() {
                @Override
                public void onActivityResult(Boolean o) {
                }
            }).launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }

    private void showUpdateDialog(int versionCode) {
        mUpdateDialog = new AlertDialog.Builder(this)
                .setTitle(R.string.update_title)
                .setMessage(R.string.update_message)
                .setPositiveButton(R.string.update_confirm, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        mViewModel.clearAvailableVersion();
                        StoreHelper.openStore(getApplicationContext());
                    }
                })
                .setNegativeButton(R.string.update_later, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        mViewModel.postponeUpdate(versionCode);
                    }
                })
                .setOnCancelListener(new DialogInterface.OnCancelListener() {
                    @Override
                    public void onCancel(DialogInterface dialogInterface) {
                        mViewModel.postponeUpdate(versionCode);
                    }
                })
                .show();
    }

    private void subscribeUi(NavHeaderMainBinding navHeaderMainBinding) {
        navHeaderMainBinding.setViewModel(mViewModel);
        navHeaderMainBinding.setLifecycleOwner(this);
        navHeaderMainBinding.setHandler(this);
        mViewModel.getAvailableVersion().observe(this, new Observer<Integer>() {
            @Override
            public void onChanged(Integer versionCode) {
                if (versionCode != null) {
                    showUpdateDialog(versionCode);
                }
            }
        });
    }
}