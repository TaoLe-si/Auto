package com.taolesi.auto;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Environment;
import android.provider.Settings;
import android.text.TextUtils;
import android.widget.Toast;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.taolesi.auto.databinding.ActivityMainBinding;
import com.taolesi.auto.service.SkipAccessibilityService;
import com.taolesi.auto.tool.BridgeTool;
import com.taolesi.auto.tool.FileReaderTool;
import com.taolesi.auto.tool.LogTool;

import java.io.IOException;

import android.Manifest;

public class MainActivity extends AppCompatActivity {
    private final String[] PERMISSIONS = {
            Manifest.permission.READ_MEDIA_AUDIO,
            Manifest.permission.READ_MEDIA_IMAGES,
            Manifest.permission.READ_MEDIA_VIDEO,
            Manifest.permission.MANAGE_EXTERNAL_STORAGE,
            Manifest.permission.BIND_ACCESSIBILITY_SERVICE,
            Manifest.permission.QUERY_ALL_PACKAGES
    };
    String[] type = {"*/*"};
    ActivityResultLauncher<String[]> launcher;
    static {
        System.loadLibrary("auto");
        System.loadLibrary("quickjs");
    }

    private void permissionGrant() {
        if (!Environment.isExternalStorageManager()) {
            Intent request = new Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION);
            startActivityForResult(request, 0);
        }
        for (var i : PERMISSIONS) {
            if (checkSelfPermission(i) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, PERMISSIONS, 0);
            }
        }
        if (!isAccessibilityServiceEnabled()) {
            Toast.makeText(this, "请先开启辅助功能服务！", Toast.LENGTH_LONG).show();
            Intent intent = new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS);
            startActivity(intent);
        }
    }
    private void logPathInit() {
        try {
            LogTool.init(Environment.getExternalStorageDirectory() + "/工作室/测试", "log.txt");
        } catch (Exception e) {
            Toast.makeText(MainActivity.this, e.toString(), Toast.LENGTH_SHORT).show();
        }
    }
    private void launcherInit() {
        launcher = registerForActivityResult(new ActivityResultContracts.OpenDocument(), result -> {
            if (result != null) {
                FileReaderTool reader = new FileReaderTool(MainActivity.this);
                String script = "";
                try {
                    script = reader.read(result);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
                BridgeTool.init(script, (Context) MainActivity.this);
            } else {
                Toast.makeText(MainActivity.this, "请选择正确的脚本文件", Toast.LENGTH_SHORT).show();
            }
        });
        FloatingActionButton button = (FloatingActionButton) findViewById(R.id.choose_script);
        button.setOnClickListener(view -> {
            launcher.launch(type);
        });
    }
    private boolean isAccessibilityServiceEnabled() {
        int accessibilityEnabled = 0;
        final String serviceName = getPackageName() + "/" + SkipAccessibilityService.class.getName();
        try {
            accessibilityEnabled = Settings.Secure.getInt(getContentResolver(), android.provider.Settings.Secure.ACCESSIBILITY_ENABLED);
        } catch (Settings.SettingNotFoundException e) {
            e.printStackTrace();
        }
        TextUtils.SimpleStringSplitter mStringColonSplitter = new TextUtils.SimpleStringSplitter(':');
        if (accessibilityEnabled == 1) {
            String settingValue = Settings.Secure.getString(getContentResolver(),
                    Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
            if (settingValue != null) {
                mStringColonSplitter.setString(settingValue);
                while (mStringColonSplitter.hasNext()) {
                    String accessibilityService = mStringColonSplitter.next();
                    if (accessibilityService.equalsIgnoreCase(serviceName)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        var binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        permissionGrant();

        logPathInit();
        launcherInit();

    }
}