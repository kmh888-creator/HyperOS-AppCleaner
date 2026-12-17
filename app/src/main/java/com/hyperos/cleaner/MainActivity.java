package com.hyperos.cleaner;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import rikka.shizuku.Shizuku;

public class MainActivity extends AppCompatActivity {

    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private final List<PkgEntry> all = new ArrayList<>();
    private PkgAdapter adapter;
    private TextView statusBadge;
    private ChipGroup filterGroup;
    private Chip filterAll, filterRecommended, filterOptional, filterRemoved;
    private Button btnUninstall, btnRestore, btnRefresh, btnSelectAll;
    private int currentFilter = 0;

    private final Shizuku.OnRequestPermissionResultListener permissionListener =
            (requestCode, result) -> runOnUiThread(this::reload);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        statusBadge = findViewById(R.id.statusBadge);
        filterGroup = findViewById(R.id.filterGroup);
        filterAll = findViewById(R.id.filterAll);
        filterRecommended = findViewById(R.id.filterRecommended);
        filterOptional = findViewById(R.id.filterOptional);
        filterRemoved = findViewById(R.id.filterRemoved);
        btnUninstall = findViewById(R.id.btnUninstall);
        btnRestore = findViewById(R.id.btnRestore);
        btnRefresh = findViewById(R.id.btnRefresh);
        btnSelectAll = findViewById(R.id.btnSelectAll);

        RecyclerView rv = findViewById(R.id.recyclerView);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new PkgAdapter(new ArrayList<>(), this::onToggle);
        rv.setAdapter(adapter);

        Shizuku.addRequestPermissionResultListener(permissionListener);

        filterAll.setOnClickListener(v -> setFilter(0));
        filterRecommended.setOnClickListener(v -> setFilter(1));
        filterOptional.setOnClickListener(v -> setFilter(2));
        filterRemoved.setOnClickListener(v -> setFilter(3));

        btnRefresh.setOnClickListener(v -> reload());
        btnSelectAll.setOnClickListener(v -> selectAll());
        btnUninstall.setOnClickListener(v -> actOnSelected(false));
        btnRestore.setOnClickListener(v -> actOnSelected(true));

        reload();
    }

    @Override
    protected void onDestroy() {
        Shizuku.removeRequestPermissionResultListener(permissionListener);
        io.shutdown();
        super.onDestroy();
    }

    private void setFilter(int f) {
        currentFilter = f;
        render();
    }

    private void onToggle(PkgEntry entry, boolean checked) {
        // 选择状态已在 entry 内更新，无需额外处理
    }

    private void reload() {
        statusBadge.setText("检测权限中…");
        io.execute(() -> {
            Shell.detect();
            if (Shell.getMode() == Shell.Mode.NONE) {
                // Shizuku 存活但尚未授权时发起授权请求
                try {
                    if (Shizuku.pingBinder() && Shizuku.checkSelfPermission() != 0) {
                        Shizuku.requestPermission(0);
                    }
                } catch (Throwable ignored) {
                }
            }
            List<PkgEntry> loaded = loadCatalog();
            runOnUiThread(() -> {
                all.clear();
                all.addAll(loaded);
                render();
                updateBadge();
            });
        });
    }

    private void updateBadge() {
        switch (Shell.getMode()) {
            case ROOT:
                statusBadge.setText("权限：Root (su)");
                break;
            case SHIZUKU:
                statusBadge.setText("权限：Shizuku");
                break;
            default:
                statusBadge.setText("未授权：请启动 Shizuku 或授予 Root");
        }
    }

    /** 读取当前已安装 / 已卸载的系统包集合，并与内置清单合并。 */
    private List<PkgEntry> loadCatalog() {
        Set<String> installed = parsePmList(Shell.exec("pm list packages -s"));
        Set<String> allSys = parsePmList(Shell.exec("pm list packages -s -u"));

        List<PkgEntry> list = new ArrayList<>();
        for (Catalog.Entry e : Catalog.all().values()) {
            boolean isInstalled = installed.contains(e.pkg);
            // 仅当该包在设备上存在（已安装或曾预装）时才展示，避免罗列一堆不存在的包
            if (!isInstalled && !allSys.contains(e.pkg)) continue;
            list.add(new PkgEntry(e.pkg, e.label, e.note, e.group, isInstalled));
        }
        return list;
    }

    private Set<String> parsePmList(String output) {
        Set<String> set = new HashSet<>();
        if (output == null) return set;
        for (String line : output.split("\\r?\\n")) {
            line = line.trim();
            if (line.startsWith("package:")) {
                set.add(line.substring("package:".length()).trim());
            }
        }
        return set;
    }

    private void render() {
        List<PkgEntry> shown = new ArrayList<>();
        for (PkgEntry e : all) {
            switch (currentFilter) {
                case 1:
                    if (e.group == Catalog.Group.RECOMMENDED) shown.add(e);
                    break;
                case 2:
                    if (e.group == Catalog.Group.OPTIONAL) shown.add(e);
                    break;
                case 3:
                    if (!e.installed) shown.add(e);
                    break;
                default:
                    shown.add(e);
            }
        }
        adapter = new PkgAdapter(shown, this::onToggle);
        ((RecyclerView) findViewById(R.id.recyclerView)).setAdapter(adapter);
    }

    private void selectAll() {
        for (PkgEntry e : all) e.checked = true;
        render();
    }

    private void actOnSelected(boolean restore) {
        if (!Shell.isReady()) {
            Snackbar.make(findViewById(R.id.root), "尚未获得 Shizuku / Root 权限", Snackbar.LENGTH_SHORT).show();
            return;
        }
        List<PkgEntry> targets = new ArrayList<>();
        for (PkgEntry e : all) {
            if (!e.checked) continue;
            if (restore && !e.installed) targets.add(e);
            if (!restore && e.installed) targets.add(e);
        }
        if (targets.isEmpty()) {
            Snackbar.make(findViewById(R.id.root), restore ? "没有可恢复的已选项目" : "没有可卸载的已选项目",
                    Snackbar.LENGTH_SHORT).show();
            return;
        }

        btnUninstall.setEnabled(false);
        btnRestore.setEnabled(false);
        io.execute(() -> {
            StringBuilder report = new StringBuilder();
            int ok = 0;
            for (PkgEntry e : targets) {
                String cmd = restore
                        ? "cmd package install-existing " + e.pkg
                        : "pm uninstall --user 0 " + e.pkg;
                String result = Shell.exec(cmd);
                boolean success = result != null && result.contains("[exit=0]");
                if (success) ok++;
                report.append(e.label).append(" → ")
                        .append(success ? "成功" : "失败").append('\n');
            }
            reload();
            final int resultOk = ok;
            final int total = targets.size();
            runOnUiThread(() -> {
                btnUninstall.setEnabled(true);
                btnRestore.setEnabled(true);
                Snackbar.make(findViewById(R.id.root),
                        (restore ? "恢复" : "卸载") + "完成：" + resultOk + "/" + total + "\n" + report,
                        Snackbar.LENGTH_LONG).show();
            });
        });
    }
}
