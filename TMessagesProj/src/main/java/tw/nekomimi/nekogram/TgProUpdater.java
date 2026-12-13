package tw.nekomimi.nekogram;

import android.app.Activity;
import android.app.DownloadManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.ui.ActionBar.AlertDialog;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TgProUpdater {
    public static final int BUILD_NUMBER = 1;
    private static final String RELEASE_API = "https://api.github.com/repos/ukamanboss/telegram-pro-neko/releases/latest";
    private static boolean checkedThisSession = false;
    private static boolean isChecking = false;

    public static void check(Activity activity, boolean manual) {
        if (activity == null || activity.isFinishing()) return;
        if (!manual && checkedThisSession) return;
        if (isChecking) return;
        isChecking = true;
        if (!manual) checkedThisSession = true;

        if (manual) {
            AndroidUtilities.runOnUIThread(() ->
                Toast.makeText(activity, "Checking for Telegram Pro updates...", Toast.LENGTH_SHORT).show()
            );
        }

        new Thread(() -> {
            try {
                if (!manual) {
                    Thread.sleep(2200);
                }
                HttpURLConnection conn = (HttpURLConnection) new URL(RELEASE_API).openConnection();
                conn.setRequestMethod("GET");
                conn.setRequestProperty("Accept", "application/vnd.github+json");
                conn.setRequestProperty("User-Agent", "TelegramPro-Updater");
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);

                int code = conn.getResponseCode();
                if (code != 200) {
                    if (manual) {
                        AndroidUtilities.runOnUIThread(() ->
                            Toast.makeText(activity, "No published update found yet (HTTP " + code + ")", Toast.LENGTH_SHORT).show()
                        );
                    }
                    return;
                }

                StringBuilder sb = new StringBuilder();
                try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
                    String line;
                    while ((line = br.readLine()) != null) sb.append(line);
                }

                JSONObject json = new JSONObject(sb.toString());
                String tagName = json.optString("tag_name", "");
                String releaseName = json.optString("name", tagName);
                String notes = json.optString("body", "").trim();
                String htmlUrl = json.optString("html_url", "https://github.com/ukamanboss/telegram-pro-neko/releases/latest");

                String apkUrl = null;
                String apkName = "TelegramPro-" + tagName + ".apk";
                JSONArray assets = json.optJSONArray("assets");
                if (assets != null) {
                    for (int i = 0; i < assets.length(); i++) {
                        JSONObject asset = assets.optJSONObject(i);
                        if (asset == null) continue;
                        String name = asset.optString("name", "");
                        if (name.endsWith(".apk")) {
                            apkUrl = asset.optString("browser_download_url", null);
                            apkName = name;
                            break;
                        }
                    }
                }

                int remoteBuild = parseBuildNumber(tagName);
                if (remoteBuild > BUILD_NUMBER && apkUrl != null) {
                    final String finalUrl = apkUrl;
                    final String finalFile = apkName;
                    final String finalTitle = releaseName.isEmpty() ? ("Update " + tagName) : releaseName;
                    final String finalNotes = notes.isEmpty()
                        ? "New Telegram Pro update is ready with latest Liquid Glass & performance improvements."
                        : notes;
                    AndroidUtilities.runOnUIThread(() -> {
                        if (activity.isFinishing()) return;
                        showUpdateDialog(activity, finalTitle, finalNotes, finalUrl, finalFile, htmlUrl);
                    });
                } else if (manual) {
                    AndroidUtilities.runOnUIThread(() ->
                        Toast.makeText(activity, "Telegram Pro is up to date (Build #" + BUILD_NUMBER + ")", Toast.LENGTH_SHORT).show()
                    );
                }
            } catch (Throwable e) {
                if (manual) {
                    AndroidUtilities.runOnUIThread(() ->
                        Toast.makeText(activity, "Update check failed: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                    );
                }
            } finally {
                isChecking = false;
            }
        }).start();
    }

    private static int parseBuildNumber(String tag) {
        if (tag == null) return 0;
        Matcher m = Pattern.compile("-b(\\d+)").matcher(tag);
        if (m.find()) {
            try { return Integer.parseInt(m.group(1)); } catch (Throwable ignore) {}
        }
        Matcher m2 = Pattern.compile("(\\d+)$").matcher(tag);
        if (m2.find()) {
            try { return Integer.parseInt(m2.group(1)); } catch (Throwable ignore) {}
        }
        return 0;
    }

    private static void showUpdateDialog(Activity activity, String title, String notes, String apkUrl, String fileName, String htmlUrl) {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle(title);
        builder.setMessage("Current Build: #" + BUILD_NUMBER + "\n\n" + notes);
        builder.setPositiveButton("Download & Install", (dialog, which) -> startDownload(activity, apkUrl, fileName));
        builder.setNeutralButton("Browser", (dialog, which) -> {
            try {
                activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(apkUrl != null ? apkUrl : htmlUrl)));
            } catch (Throwable ignore) {}
        });
        builder.setNegativeButton("Later", null);
        builder.show();
    }

    private static void startDownload(Activity activity, String apkUrl, String fileName) {
        try {
            Context appCtx = activity.getApplicationContext();
            DownloadManager dm = (DownloadManager) appCtx.getSystemService(Context.DOWNLOAD_SERVICE);
            if (dm == null) {
                activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(apkUrl)));
                return;
            }
            DownloadManager.Request req = new DownloadManager.Request(Uri.parse(apkUrl));
            req.setTitle("Telegram Pro Update");
            req.setDescription("Downloading " + fileName);
            req.setMimeType("application/vnd.android.package-archive");
            req.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            try {
                req.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName);
            } catch (Throwable t) {
                req.setDestinationInExternalFilesDir(appCtx, Environment.DIRECTORY_DOWNLOADS, fileName);
            }

            final long downloadId = dm.enqueue(req);
            Toast.makeText(appCtx, "Downloading update... Check notification bar", Toast.LENGTH_LONG).show();

            BroadcastReceiver receiver = new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    long id = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1);
                    if (id == downloadId) {
                        try { appCtx.unregisterReceiver(this); } catch (Throwable ignore) {}
                        try {
                            Uri apkUri = dm.getUriForDownloadedFile(downloadId);
                            if (apkUri != null) {
                                Toast.makeText(appCtx, "Update downloaded! Opening installer...", Toast.LENGTH_SHORT).show();
                                Intent install = new Intent(Intent.ACTION_VIEW);
                                install.setDataAndType(apkUri, "application/vnd.android.package-archive");
                                install.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_GRANT_READ_URI_PERMISSION);
                                appCtx.startActivity(install);
                            }
                        } catch (Throwable ex) {
                            Toast.makeText(appCtx, "Saved in Downloads folder (" + fileName + ")", Toast.LENGTH_LONG).show();
                        }
                    }
                }
            };

            IntentFilter filter = new IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE);
            if (Build.VERSION.SDK_INT >= 33) {
                appCtx.registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED);
            } else {
                appCtx.registerReceiver(receiver, filter);
            }
        } catch (Throwable e) {
            try {
                activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(apkUrl)));
            } catch (Throwable ignore) {}
        }
    }
}
