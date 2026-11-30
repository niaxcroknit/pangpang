package com.pangparapang.game;

import android.Manifest;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Insets;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Base64;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.window.OnBackInvokedDispatcher;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.Locale;

/** 게임 전체는 assets/index.html(HTML+JS)에 들어 있고, 이 화면은 그걸 꽉 차게 띄워 줍니다. */
public class MainActivity extends Activity {
    private WebView web;
    private FrameLayout root;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // 휴대폰은 세로로 고정, 태블릿(가장 짧은 변 600dp 이상)은 가로·세로 모두 돼요.
        setRequestedOrientation(getResources().getConfiguration().smallestScreenWidthDp >= 600
                ? ActivityInfo.SCREEN_ORIENTATION_FULL_USER : ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);

        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);          // 진행 단계·최고 점수·하던 판 저장(localStorage)
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setTextZoom(100);                    // 휴대폰 글자 크기 설정 때문에 판이 깨지지 않게
        web.setOverScrollMode(WebView.OVER_SCROLL_NEVER);
        // 게임 파일(assets)을 https 주소로 열어요. 결과 그림 만들기·복사 같은 기능은 https에서만 제대로 돼요.
        web.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest req) {
                Uri u = req.getUrl();
                if (!ASSET_HOST.equals(u.getHost()) || u.getPath() == null || !u.getPath().startsWith("/assets/")) return null;
                String path = u.getPath().substring("/assets/".length());
                if (path.contains("..")) return null;
                try {
                    InputStream in = getAssets().open(path);
                    return new WebResourceResponse(mimeOf(path), path.endsWith(".html") || path.endsWith(".css") ? "utf-8" : null, in);
                } catch (Exception e) {
                    return new WebResourceResponse("text/plain", "utf-8", 404, "Not Found", null, new java.io.ByteArrayInputStream(new byte[0]));
                }
            }
        });
        web.addJavascriptInterface(new Bridge(), "PangApp");
        web.setBackgroundColor(Color.TRANSPARENT);

        // Android 15부터는 화면이 상태바·내비게이션바 밑까지 깔려요(Android 16을 대상으로 하면 끌 수 없어요).
        // 그래서 시스템 바 높이만큼 여백을 줘서 게임이 가리지 않게 해요.
        root = new FrameLayout(this);
        root.setBackground(pageBackground(isSystemDark()));
        root.addView(web, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        if (Build.VERSION.SDK_INT >= 35) {
            root.setOnApplyWindowInsetsListener((v, insets) -> {
                Insets bars = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
                return WindowInsets.CONSUMED;
            });
        }
        setContentView(root);

        // 뒤로가기(Android 13+ 새 방식): 창이 떠 있으면 닫고, 게임 중이면 첫 화면으로, 첫 화면에서만 앱을 닫아요.
        if (Build.VERSION.SDK_INT >= 33) {
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                    OnBackInvokedDispatcher.PRIORITY_DEFAULT, this::handleBack);
        }

        if (savedInstanceState != null) web.restoreState(savedInstanceState);
        // 폰의 다크 모드와 글자 크기 설정을 게임에 알려 줘요(글자를 크게 쓰는 분은 '큰 글씨'가 처음부터 켜져요).
        else web.loadUrl("https://" + ASSET_HOST + "/assets/index.html?sys=" + (isSystemDark() ? "dark" : "light")
                + "&font=" + getResources().getConfiguration().fontScale
                + ("daily".equals(getIntent().getStringExtra(PangWidget.EXTRA_OPEN)) ? "&open=daily" : ""));
    }

    private static final String ASSET_HOST = "appassets.androidplatform.net";
    private static final int REQ_NOTIFY = 7;

    private void remindResult(boolean ok) {
        web.evaluateJavascript("window.pangRemindResult&&window.pangRemindResult(" + ok + ")", null);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (requestCode != REQ_NOTIFY) return;
        boolean ok = results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED;
        Reminder.set(this, ok);
        remindResult(ok);
    }

    private static String mimeOf(String path) {
        if (path.endsWith(".html")) return "text/html";
        if (path.endsWith(".css")) return "text/css";
        if (path.endsWith(".js")) return "text/javascript";
        if (path.endsWith(".webp")) return "image/webp";
        if (path.endsWith(".png")) return "image/png";
        if (path.endsWith(".svg")) return "image/svg+xml";
        if (path.endsWith(".woff2")) return "font/woff2";
        return "application/octet-stream";
    }

    /** 게임 화면과 같은 옅은 얼음빛 배경(위 하늘빛 → 아래 분홍빛). 상태바·내비게이션바 자리까지 이어져요. */
    private static GradientDrawable pageBackground(boolean dark) {
        int[] c = dark
                ? new int[]{Color.parseColor("#161B29"), Color.parseColor("#191D2B"), Color.parseColor("#1F1B2A")}
                : new int[]{Color.parseColor("#EEF5FB"), Color.parseColor("#F6F8FC"), Color.parseColor("#FBF4F7")};
        return new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, c);
    }

    private boolean isSystemDark() {
        int mode = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return mode == Configuration.UI_MODE_NIGHT_YES;
    }

    private boolean isKorean() {
        String lang = PangWidget.prefs(this).getString("lang", "");
        if (lang == null || lang.isEmpty()) lang = Locale.getDefault().getLanguage();
        return "ko".equals(lang);
    }

    private void handleBack() {
        web.evaluateJavascript("window.pangBack?window.pangBack():'exit'", value -> {
            if (value == null || value.contains("exit")) finish();
        });
    }

    /** Android 12 이하에서 쓰는 예전 방식의 뒤로가기. */
    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        if (Build.VERSION.SDK_INT >= 33) super.onBackPressed();
        else handleBack();
    }

    /** 폰의 다크 모드를 바꾸면 게임도 따라가요(게임 안에서 직접 고른 경우는 그대로). */
    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        web.evaluateJavascript("window.pangSystemTheme&&window.pangSystemTheme('" + (isSystemDark() ? "dark" : "light") + "')", null);
    }

    /** 앱이 켜져 있을 때 위젯을 누르면 오늘의 퍼즐로 바로 가요. */
    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if ("daily".equals(intent.getStringExtra(PangWidget.EXTRA_OPEN)))
            web.evaluateJavascript("window.pangOpen&&window.pangOpen('daily')", null);
    }

    /** 앱을 잠깐 나갈 때 하던 판을 저장해요. */
    @Override
    protected void onPause() {
        super.onPause();
        web.evaluateJavascript("document.dispatchEvent(new Event('visibilitychange'))", null);
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        web.saveState(out);
    }

    private class Bridge {
        /** 게임 안 밝기 모드에 맞춰 상태바·내비게이션바 색과 아이콘 색을 바꿔요. */
        @JavascriptInterface
        @SuppressWarnings("deprecation")
        public void setDark(boolean dark) {
            runOnUiThread(() -> {
                Window w = getWindow();
                root.setBackground(pageBackground(dark));
                w.getDecorView().setBackgroundColor(dark ? Color.parseColor("#191D2B") : Color.parseColor("#F6F8FC"));
                if (Build.VERSION.SDK_INT < 35) {
                    w.setStatusBarColor(dark ? Color.parseColor("#161B29") : Color.parseColor("#EEF5FB"));
                    w.setNavigationBarColor(dark ? Color.parseColor("#1F1B2A") : Color.parseColor("#FBF4F7"));
                }
                if (Build.VERSION.SDK_INT >= 30) {
                    WindowInsetsController c = w.getInsetsController();
                    if (c != null) {
                        int light = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                                | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                        c.setSystemBarsAppearance(dark ? 0 : light, light);
                    }
                } else {
                    int flags = w.getDecorView().getSystemUiVisibility();
                    int light = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                    w.getDecorView().setSystemUiVisibility(dark ? (flags & ~light) : (flags | light));
                }
            });
        }

        /** 자랑하기: 결과 카드 그림(PNG, base64)과 글을 카카오톡으로 바로 보내요. 카톡이 없으면 공유 목록을 띄워요. */
        @JavascriptInterface
        public void shareImage(String base64Png, String text) {
            try {
                File dir = new File(getCacheDir(), "share");
                if (!dir.exists() && !dir.mkdirs()) return;
                File f = new File(dir, "pangpang.png");
                try (FileOutputStream out = new FileOutputStream(f)) {
                    out.write(Base64.decode(base64Png, Base64.DEFAULT));
                }
                Uri uri = Uri.parse("content://" + ShareProvider.AUTHORITY + "/pangpang.png");
                Intent send = new Intent(Intent.ACTION_SEND);
                send.setType("image/png");
                send.putExtra(Intent.EXTRA_STREAM, uri);
                send.putExtra(Intent.EXTRA_TEXT, text);
                send.setClipData(ClipData.newRawUri("", uri));
                send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                String title = PangWidget.localized(MainActivity.this).getString(R.string.share_title);
                runOnUiThread(() -> {
                    // 한국어로 할 때만 카카오톡으로 바로 보내고, 영어면 공유 목록을 띄워요
                    if (isKorean()) {
                        try {
                            startActivity(new Intent(send).setPackage("com.kakao.talk"));
                            return;
                        } catch (ActivityNotFoundException ignored) {
                        }
                    }
                    startActivity(Intent.createChooser(send, title));
                });
            } catch (Exception ignored) {
                // 공유에 실패해도 게임은 계속돼요.
            }
        }

        /** 의견 보내기: 메일 앱을 열어 받는 사람·제목·내용을 채워 줘요. */
        @JavascriptInterface
        public void sendMail(String to, String subject, String body) {
            Intent mail = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:"));
            mail.putExtra(Intent.EXTRA_EMAIL, new String[]{to});
            mail.putExtra(Intent.EXTRA_SUBJECT, subject);
            mail.putExtra(Intent.EXTRA_TEXT, body);
            Context t = PangWidget.localized(MainActivity.this);
            String none = t.getString(R.string.mail_none, to).replace("'", "\\'");
            runOnUiThread(() -> {
                try {
                    startActivity(Intent.createChooser(mail, t.getString(R.string.mail_title)));
                } catch (ActivityNotFoundException e) {
                    web.evaluateJavascript("window.pangToast&&pangToast('" + none + "')", null);
                }
            });
        }

        /** 아침 알림을 쓸 수 있는 앱인지 (웹에서는 이 함수가 없어요) */
        @JavascriptInterface
        public boolean canRemind() {
            return true;
        }

        /** 아침 알림 켜기/끄기. Android 13 이상은 처음 켤 때 알림 허용을 물어봐요. 결과는 window.pangRemindResult(true/false)로 알려 줘요. */
        @JavascriptInterface
        public void setReminder(boolean on) {
            runOnUiThread(() -> {
                if (on && Build.VERSION.SDK_INT >= 33
                        && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                    requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQ_NOTIFY);
                    return;
                }
                Reminder.set(MainActivity.this, on);
                remindResult(on);
            });
        }

        /** 오늘의 퍼즐을 깼다고 기록해서, 오늘 아침 알림은 건너뛰게 해요. */
        @JavascriptInterface
        public void dailyDone(String key) {
            Reminder.prefs(MainActivity.this).edit().putString(Reminder.KEY_DONE, key).apply();
        }

        /** 홈 화면 위젯에 보여 줄 값: 마지막으로 깬 날(20261130), 연속 일수, 게임 언어(ko/en). */
        @JavascriptInterface
        public void widgetState(String lastDaily, int streak, String lang) {
            PangWidget.save(MainActivity.this, lastDaily == null ? "" : lastDaily, streak, lang == null ? "" : lang);
        }

        @JavascriptInterface
        public boolean isApp() {
            return true;
        }
    }
}
