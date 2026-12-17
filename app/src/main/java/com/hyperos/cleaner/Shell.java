package com.hyperos.cleaner;

import android.content.pm.PackageManager;
import android.util.Log;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;

import rikka.shizuku.Shizuku;

/**
 * 命令执行通道：优先 Shizuku，其次 Root(su)。
 * 所有 pm 命令都经由这里下发，保证 UI 层不直接触碰 Runtime/su。
 */
public final class Shell {

    public enum Mode { NONE, ROOT, SHIZUKU }

    private static Mode mode = Mode.NONE;

    private Shell() {
    }

    public static Mode getMode() {
        return mode;
    }

    /** 检测当前可用的提权通道。 */
    public static synchronized void detect() {
        try {
            if (Shizuku.pingBinder()) {
                if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
                    mode = Mode.SHIZUKU;
                    return;
                }
            }
        } catch (Throwable t) {
            Log.w("Shell", "Shizuku 检测失败", t);
        }
        if (hasSu()) {
            mode = Mode.ROOT;
        } else {
            mode = Mode.NONE;
        }
    }

    public static boolean isReady() {
        return mode != Mode.NONE;
    }

    private static boolean hasSu() {
        Process p = null;
        try {
            p = Runtime.getRuntime().exec(new String[]{"su", "-c", "id"});
            int code = p.waitFor();
            return code == 0;
        } catch (Exception e) {
            return false;
        } finally {
            if (p != null) p.destroy();
        }
    }

    /** 执行一条 shell 命令，返回合并后的标准输出（含错误信息，便于在界面排查）。 */
    public static synchronized String exec(String command) {
        if (mode == Mode.NONE) return "[未授权] 请先通过 Shizuku 或 Root 授予权限";
        Process p = null;
        StringBuilder out = new StringBuilder();
        try {
            if (mode == Mode.ROOT) {
                p = Runtime.getRuntime().exec(new String[]{"su", "-c", command});
            } else {
                p = newProcessViaShizuku(command);
            }
            readStream(p, out);
            int code = p.waitFor();
            out.append("\n[exit=").append(code).append("]");
            return out.toString();
        } catch (Exception e) {
            return "[执行失败] " + e.getMessage();
        } finally {
            if (p != null) p.destroy();
        }
    }

    /** 通过反射调用 Shizuku 的私有 newProcess，在其 shell 身份下开启进程。 */
    private static Process newProcessViaShizuku(String command) throws Exception {
        Method m = Shizuku.class.getDeclaredMethod(
                "newProcess", String[].class, String[].class, String.class);
        m.setAccessible(true);
        return (Process) m.invoke(null,
                new Object[]{new String[]{"sh", "-c", command}, null, null});
    }

    private static void readStream(Process p, StringBuilder out) throws IOException {
        BufferedReader reader = new BufferedReader(
                new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8));
        String line;
        while ((line = reader.readLine()) != null) {
            out.append(line).append('\n');
        }
        BufferedReader err = new BufferedReader(
                new InputStreamReader(p.getErrorStream(), StandardCharsets.UTF_8));
        while ((line = err.readLine()) != null) {
            out.append(line).append('\n');
        }
    }
}
