package com.nopeprosonly.opensound;

import android.content.Context;
import android.media.AudioManager;
import android.nfc.NfcAdapter;
import android.os.Build;
import android.os.Debug;
import android.os.Environment;
import android.util.DisplayMetrics;
import android.util.Log;
import java.io.File;
import java.io.FileOutputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public class AppLog {
    private static final int MAX_BUFFER_LINES = 3000;
    private static final String TAG = "Soundboard";
    private static final List<String> buffer = new ArrayList();
    private static File logFile = null;
    private static final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US);

    public static synchronized void init(Context context) {
        if (context != null) {
            if (logFile == null) {
                try {
                    File file = new File(context.getCacheDir(), "logs");
                    file.mkdirs();
                    logFile = new File(file, "soundboard_debug.txt");
                } catch (Throwable th) {
                    Log.e(TAG, "Failed creating logs dir", th);
                }
                i("INIT", "=======================================================");
                i("INIT", "Soundboard Application Initialized");
                i("INIT", "Session Timestamp: " + sdf.format(new Date()));
                i("INIT", "Log File: " + (logFile != null ? logFile.getAbsolutePath() : "null"));
                i("INIT", "=======================================================");
            }
        }
    }

    public static void d(String str, String str2) {
        log("DEBUG", str, str2, null);
    }

    public static void i(String str, String str2) {
        log("INFO", str, str2, null);
    }

    public static void w(String str, String str2) {
        log("WARN", str, str2, null);
    }

    public static void e(String str, String str2) {
        log("ERROR", str, str2, null);
    }

    public static void e(String str, String str2, Throwable th) {
        log("ERROR", str, str2, th);
    }

    private static synchronized void log(String str, String str2, String str3, Throwable th) {
        String str4 = "[" + sdf.format(new Date()) + "] [" + str + "] [" + str2 + "] " + str3;
        if (th != null) {
            StringWriter stringWriter = new StringWriter();
            th.printStackTrace(new PrintWriter(stringWriter));
            str4 = String.valueOf(str4) + "\n" + stringWriter.toString();
        }
        if ("ERROR".equals(str)) {
            Log.e(TAG, "[" + str2 + "] " + str3, th);
        } else if ("WARN".equals(str)) {
            Log.w(TAG, "[" + str2 + "] " + str3);
        } else {
            Log.d(TAG, "[" + str2 + "] " + str3);
        }
        buffer.add(str4);
        while (buffer.size() > MAX_BUFFER_LINES) {
            buffer.remove(0);
        }
        if (logFile != null) {
            try {
                if (logFile.exists() && logFile.length() > 5242880) {
                    logFile.delete();
                }
                FileOutputStream fileOutputStream = new FileOutputStream(logFile, true);
                fileOutputStream.write((String.valueOf(str4) + "\n").getBytes("UTF-8"));
                fileOutputStream.close();
            } catch (Throwable th2) {
            }
        }
    }

    public static String hex(byte[] bArr) {
        return bArr == null ? "null" : hex(bArr, 0, bArr.length);
    }

    public static String hex(byte[] bArr, int i, int i2) {
        if (bArr == null) {
            return "null";
        }
        if (i < 0 || i2 < 0 || i + i2 > bArr.length) {
            return "[invalid range len=" + bArr.length + " off=" + i + " l=" + i2 + "]";
        }
        StringBuilder sb = new StringBuilder((i2 * 3) + 16);
        sb.append("[");
        for (int i3 = 0; i3 < i2; i3++) {
            if (i3 > 0) {
                sb.append(" ");
            }
            int i4 = bArr[i + i3] & 255;
            if (i4 < 16) {
                sb.append("0");
            }
            sb.append(Integer.toHexString(i4).toUpperCase(Locale.US));
            if (i3 >= 64 && i2 > 72) {
                sb.append(" ... (+").append((i2 - i3) - 1).append(" bytes)");
                break;
            }
        }
        sb.append("] (").append(i2).append("B)");
        return sb.toString();
    }

    public static synchronized void dumpEnvironment(Context context) {
        d("ENV", "=======================================================");
        d("ENV", "SYSTEM & HARDWARE ENVIRONMENT DUMP");
        d("ENV", "=======================================================");
        d("ENV", "Manufacturer: " + Build.MANUFACTURER);
        d("ENV", "Brand:        " + Build.BRAND);
        d("ENV", "Model:        " + Build.MODEL);
        d("ENV", "Device:       " + Build.DEVICE);
        d("ENV", "Product:      " + Build.PRODUCT);
        d("ENV", "Board:        " + Build.BOARD);
        d("ENV", "Hardware:     " + Build.HARDWARE);
        d("ENV", "Fingerprint:  " + Build.FINGERPRINT);
        d("ENV", "Build ID:     " + Build.ID);
        d("ENV", "Display:      " + Build.DISPLAY);
        d("ENV", "Type/Tags:    " + Build.TYPE + " / " + Build.TAGS);
        d("ENV", "Host/User:    " + Build.HOST + " / " + Build.USER);
        if (Build.VERSION.SDK_INT >= 21) {
            d("ENV", "Supported ABIs: " + Arrays.toString(Build.SUPPORTED_ABIS));
        }
        d("ENV", "Android Rel:  " + Build.VERSION.RELEASE + " (SDK " + Build.VERSION.SDK_INT + ", Codename: " + Build.VERSION.CODENAME + ")");
        d("ENV", "Incremental:  " + Build.VERSION.INCREMENTAL);
        if (Build.VERSION.SDK_INT >= 23) {
            d("ENV", "Security Patch: " + Build.VERSION.SECURITY_PATCH);
        }
        d("ENV", "---------------- Runtime & JVM ----------------");
        d("ENV", "VM Name:      " + System.getProperty("java.vm.name") + " " + System.getProperty("java.vm.version"));
        d("ENV", "VM Vendor:    " + System.getProperty("java.vm.vendor"));
        d("ENV", "OS Arch/Name: " + System.getProperty("os.arch") + " / " + System.getProperty("os.name") + " " + System.getProperty("os.version"));
        d("ENV", "User Home/Dir:" + System.getProperty("user.home") + " / " + System.getProperty("user.dir"));
        Runtime runtime = Runtime.getRuntime();
        long j = runtime.totalMemory() / 1048576;
        long jFreeMemory = runtime.freeMemory() / 1048576;
        long jMaxMemory = runtime.maxMemory() / 1048576;
        d("ENV", "Processors:   " + runtime.availableProcessors());
        d("ENV", "JVM Memory:   Used: " + (j - jFreeMemory) + "MB | Free: " + jFreeMemory + "MB | Total: " + j + "MB | Max: " + jMaxMemory + "MB");
        d("ENV", "Native Heap:  Alloc: " + (Debug.getNativeHeapAllocatedSize() / 1048576) + "MB | Free: " + (Debug.getNativeHeapFreeSize() / 1048576) + "MB | Total: " + (Debug.getNativeHeapSize() / 1048576) + "MB");
        if (context != null) {
            d("ENV", "---------------- Storage Stats ----------------");
            try {
                File filesDir = context.getFilesDir();
                if (filesDir != null) {
                    d("ENV", "Files Dir:    " + filesDir.getAbsolutePath() + " (Usable: " + (filesDir.getUsableSpace() / 1048576) + "MB / " + (filesDir.getTotalSpace() / 1048576) + "MB)");
                }
                File cacheDir = context.getCacheDir();
                if (cacheDir != null) {
                    d("ENV", "Cache Dir:    " + cacheDir.getAbsolutePath() + " (Usable: " + (cacheDir.getUsableSpace() / 1048576) + "MB / " + (cacheDir.getTotalSpace() / 1048576) + "MB)");
                }
                File externalStorageDirectory = Environment.getExternalStorageDirectory();
                if (externalStorageDirectory != null) {
                    d("ENV", "Ext Storage:  " + externalStorageDirectory.getAbsolutePath() + " [" + Environment.getExternalStorageState() + "] (Usable: " + (externalStorageDirectory.getUsableSpace() / 1048576) + "MB / " + (externalStorageDirectory.getTotalSpace() / 1048576) + "MB)");
                }
            } catch (Throwable th5) {
                d("ENV", "Storage check err: " + th5.getMessage());
            }
            d("ENV", "---------------- Display Metrics ----------------");
            try {
                DisplayMetrics displayMetrics = context.getResources().getDisplayMetrics();
                d("ENV", "Screen:       " + displayMetrics.widthPixels + "x" + displayMetrics.heightPixels + " (" + displayMetrics.densityDpi + " dpi, scale=" + displayMetrics.density + ", fontScale=" + displayMetrics.scaledDensity + ")");
            } catch (Throwable th) {
            }
            d("ENV", "---------------- Audio & Hardware ----------------");
            try {
                AudioManager audioManager = (AudioManager) context.getSystemService("audio");
                if (audioManager != null) {
                    d("ENV", "Audio Mode:   " + audioManager.getMode() + " | MusicActive: " + audioManager.isMusicActive() + " | Speaker: " + audioManager.isSpeakerphoneOn());
                    if (Build.VERSION.SDK_INT >= 17) {
                        d("ENV", "Native SR:    " + audioManager.getProperty("android.media.property.OUTPUT_SAMPLE_RATE") + " Hz | Buffer: " + audioManager.getProperty("android.media.property.OUTPUT_FRAMES_PER_BUFFER") + " frames");
                    }
                }
            } catch (Throwable th2) {
            }
            try {
                NfcAdapter defaultAdapter = NfcAdapter.getDefaultAdapter(context);
                boolean present = defaultAdapter != null;
                boolean enabled = defaultAdapter != null && defaultAdapter.isEnabled();
                d("ENV", "NFC Adapter:  Present=" + present + " | Enabled=" + enabled);
            } catch (Throwable th3) {
            }
            d("ENV", "---------------- Network Interfaces ----------------");
            try {
                Enumeration<NetworkInterface> networkInterfaces = NetworkInterface.getNetworkInterfaces();
                if (networkInterfaces != null) {
                    while (networkInterfaces.hasMoreElements()) {
                        NetworkInterface networkInterfaceNextElement = networkInterfaces.nextElement();
                        if (networkInterfaceNextElement != null && networkInterfaceNextElement.isUp()) {
                            StringBuilder sb2 = new StringBuilder();
                            Enumeration<InetAddress> inetAddresses = networkInterfaceNextElement.getInetAddresses();
                            while (inetAddresses.hasMoreElements()) {
                                InetAddress inetAddressNextElement = inetAddresses.nextElement();
                                if (sb2.length() > 0) {
                                    sb2.append(", ");
                                }
                                sb2.append(inetAddressNextElement.getHostAddress());
                            }
                            d("ENV", "Net Interface " + networkInterfaceNextElement.getName() + " (" + networkInterfaceNextElement.getDisplayName() + "): " + (sb2.length() > 0 ? sb2.toString() : "no-ip"));
                        }
                    }
                }
            } catch (Throwable th4) {
                d("ENV", "Network query err: " + th4.getMessage());
            }
        }
        d("ENV", "=======================================================");
    }

    public static synchronized void dumpThreads() {
        Map<Thread, StackTraceElement[]> allStackTraces = Thread.getAllStackTraces();
        d("THREADS", "=======================================================");
        d("THREADS", "ACTIVE THREAD DUMP (Total: " + allStackTraces.size() + " threads)");
        d("THREADS", "=======================================================");
        for (Map.Entry<Thread, StackTraceElement[]> entry : allStackTraces.entrySet()) {
            Thread key = entry.getKey();
            StackTraceElement[] value = entry.getValue();
            ThreadGroup threadGroup = key.getThreadGroup();
            Locale locale = Locale.US;
            Object[] objArr = new Object[6];
            objArr[0] = Long.valueOf(key.getId());
            objArr[1] = key.getName();
            objArr[2] = key.getState().name();
            objArr[3] = Integer.valueOf(key.getPriority());
            objArr[4] = Boolean.valueOf(key.isDaemon());
            objArr[5] = threadGroup != null ? threadGroup.getName() : "none";
            d("THREADS", String.format(locale, "Thread #%d [%s] State=%s Priority=%d Daemon=%b Group=%s", objArr));
            if (value != null && value.length > 0) {
                for (int i = 0; i < Math.min(value.length, 12); i++) {
                    StackTraceElement stackTraceElement = value[i];
                    d("THREADS", "    at " + stackTraceElement.getClassName() + "." + stackTraceElement.getMethodName() + "(" + stackTraceElement.getFileName() + ":" + stackTraceElement.getLineNumber() + ")");
                }
                if (value.length > 12) {
                    d("THREADS", "    ... " + (value.length - 12) + " more frames");
                }
            } else {
                d("THREADS", "    (no stack frames available)");
            }
        }
        d("THREADS", "=======================================================");
    }

    public static synchronized String getFullReport(Context context) {
        StringBuilder sb;
        sb = new StringBuilder();
        sb.append("================================================================================\n");
        sb.append("SOUNDBOARD COMPREHENSIVE TELEMETRY & DIAGNOSTIC REPORT\n");
        sb.append("Timestamp: ").append(sdf.format(new Date())).append("\n");
        sb.append("Device:    ").append(Build.MANUFACTURER).append(" ").append(Build.MODEL).append(" (Android ").append(Build.VERSION.RELEASE).append(", API ").append(Build.VERSION.SDK_INT).append(")\n");
        sb.append("================================================================================\n\n");
        sb.append("--------------------------------------------------------------------------------\n");
        sb.append("EVENT TELEMETRY LOG BUFFER (").append(buffer.size()).append(" entries)\n");
        sb.append("--------------------------------------------------------------------------------\n");
        Iterator<String> it = buffer.iterator();
        while (it.hasNext()) {
            sb.append(it.next()).append("\n");
        }
        sb.append("\n================================================================================\n");
        sb.append("END OF REPORT\n");
        sb.append("================================================================================\n");
        return sb.toString();
    }

    public static synchronized File saveReport(Context context) {
        File file;
        if (context == null) {
            file = logFile;
        } else {
            try {
                File file2 = new File(context.getCacheDir(), "logs");
                file2.mkdirs();
                file = new File(file2, "soundboard_debug.txt");
                String fullReport = getFullReport(context);
                FileOutputStream fileOutputStream = new FileOutputStream(file);
                fileOutputStream.write(fullReport.getBytes("UTF-8"));
                fileOutputStream.close();
                logFile = file;
            } catch (Throwable th) {
                Log.e(TAG, "Failed saving full report", th);
                file = logFile;
            }
        }
        return file;
    }

    public static synchronized File getLogFile() {
        return logFile;
    }

    public static synchronized void clear() {
        buffer.clear();
        if (logFile != null && logFile.exists()) {
            logFile.delete();
        }
        i("INIT", "Logs cleared by user.");
    }
}
