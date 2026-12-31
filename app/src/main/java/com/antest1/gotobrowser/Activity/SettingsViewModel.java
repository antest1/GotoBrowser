package com.antest1.gotobrowser.Activity;

import android.Manifest;
import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.webkit.WebView;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.antest1.gotobrowser.BuildConfig;
import com.antest1.gotobrowser.Helpers.CredentialStore;
import com.antest1.gotobrowser.Helpers.GotoVersionCheck;
import com.antest1.gotobrowser.Helpers.KcEnUtils;
import com.antest1.gotobrowser.Helpers.KccpPatchDownloader;
import com.antest1.gotobrowser.Helpers.KcUtils;
import com.antest1.gotobrowser.Helpers.MessageCallback;
import com.antest1.gotobrowser.Helpers.VersionDatabase;
import com.antest1.gotobrowser.R;
import com.antest1.gotobrowser.Subtitle.SubtitleProviderUtils;
import com.antest1.gotobrowser.Helpers.KenPatcher;
import com.antest1.gotobrowser.Helpers.ModPatchCoordinator;
import com.antest1.gotobrowser.Helpers.chs.ChsConfig;
import com.antest1.gotobrowser.Helpers.chs.ChsDownloader;

import java.io.File;
import java.lang.ref.WeakReference;
import java.util.Locale;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.function.Consumer;

import static com.antest1.gotobrowser.Constants.DEFAULT_ALTER_GADGET_URL;
import static com.antest1.gotobrowser.Constants.DEFAULT_SUBTITLE_FONT_SIZE;
import static com.antest1.gotobrowser.Constants.GITHUB_ROOT;
import static com.antest1.gotobrowser.Constants.PREF_ALTER_ENDPOINT;
import static com.antest1.gotobrowser.Constants.PREF_ALTER_METHOD;
import static com.antest1.gotobrowser.Constants.PREF_ALTER_METHOD_PROXY;
import static com.antest1.gotobrowser.Constants.PREF_LEGACY_RENDERER;
import static com.antest1.gotobrowser.Constants.PREF_MOD_KCCP_LANG_PATCH;
import static com.antest1.gotobrowser.Constants.PREF_MOD_KCCP_LANG_PATCH_EN;
import static com.antest1.gotobrowser.Constants.PREF_MOD_KCCP_LANG_PATCH_ID;
import static com.antest1.gotobrowser.Constants.PREF_MOD_KCCP_LANG_PATCH_KO;
import static com.antest1.gotobrowser.Constants.PREF_MOD_KCCP_LANG_PATCH_KO_OOG;
import static com.antest1.gotobrowser.Constants.PREF_MOD_KCCP_LANG_PATCH_NAME;
import static com.antest1.gotobrowser.Constants.PREF_SUBTITLE_FONTSIZE;
import static com.antest1.gotobrowser.Constants.PREF_SUBTITLE_LOCALE;
import static com.antest1.gotobrowser.Constants.REQUEST_NOTIFICATION_PERMISSION;
import static com.antest1.gotobrowser.Constants.VERSION_TABLE_VERSION;
import static com.antest1.gotobrowser.Constants.CACHE_DIR;
import static com.antest1.gotobrowser.Helpers.KcUtils.getRetrofitAdapter;
import static com.antest1.gotobrowser.Helpers.KcUtils.clearApplicationCache;

/**
 * Holds the observable state of the Compose settings screen and performs the
 * same side effects the old {@code SettingsFragment} (PreferenceFragmentCompat)
 * used to trigger. Async helpers that used to mutate Preference objects now
 * push updates back through {@link SettingsStatusHost}.
 */
public class SettingsViewModel extends AndroidViewModel {
    /** Host context is not available while the screen is off-screen. */
    private static final String SUBTITLE_UPDATE_LOADING = "checking updates...";

    /**
     * The activity the settings sheet is attached to, needed because dialogs
     * require a window token (see {@link #requireContext()}). Held weakly: a
     * ViewModel outlives its activity on a configuration change.
     */
    private WeakReference<Activity> hostActivity = new WeakReference<>(null);

    public void setHostActivity(Activity activity) {
        hostActivity = new WeakReference<>(activity);
    }

    public void clearHostActivity(Activity activity) {
        if (hostActivity.get() == activity) {
            hostActivity = new WeakReference<>(null);
        }
    }

    /** The dialog-capable context, or null when detached / finishing. */
    private Activity dialogActivity() {
        Activity activity = hostActivity.get();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return null;
        }
        return activity;
    }

    private final SharedPreferences sharedPref;
    private final VersionDatabase versionTable;
    private final GotoVersionCheck appCheck;
    private final KcEnUtils enUtils = new KcEnUtils();
    private final KccpPatchDownloader kccpDownloader = KccpPatchDownloader.getShared();
    private final ChsDownloader chsDownloader = new ChsDownloader();

    private final MutableLiveData<String> patchUpdateSummary = new MutableLiveData<>("checking updates...");
    private final MutableLiveData<Boolean> patchUpdateEnabled = new MutableLiveData<>(false);
    private final MutableLiveData<String> chsUpdateSummary = new MutableLiveData<>("checking updates...");
    private final MutableLiveData<Boolean> chsEnabledState = new MutableLiveData<>(false);
    private final MutableLiveData<String> subtitleUpdateSummary = new MutableLiveData<>(SUBTITLE_UPDATE_LOADING);
    private final MutableLiveData<Boolean> subtitleUpdateEnabled = new MutableLiveData<>(false);
    private final MutableLiveData<Integer> patchAboutTitleRes = new MutableLiveData<>(R.string.settings_mod_kantaien_about);
    private final MutableLiveData<String> patchAboutUrl = new MutableLiveData<>();
    private final MutableLiveData<PatchDownloadState> patchDownloadState =
            new MutableLiveData<>(PatchDownloadState.Idle.INSTANCE);
    /** One-shot message for the settings snackbar; cleared by {@link #consumePatchMessage()}. */
    private final MutableLiveData<String> patchMessage = new MutableLiveData<>(null);
    /** True while {@link #clearBrowserCache(Runnable)} is deleting files. */
    private final MutableLiveData<Boolean> cacheClearing = new MutableLiveData<>(false);

    public SettingsViewModel(@NonNull Application application) {
        super(application);
        Context context = application.getApplicationContext();
        sharedPref = context.getSharedPreferences(context.getString(R.string.preference_key), Context.MODE_PRIVATE);
        ChsConfig.INSTANCE.init(context);
        chsEnabledState.setValue(ChsConfig.INSTANCE.isEnabled());
        versionTable = new VersionDatabase(context, null, VERSION_TABLE_VERSION);
        appCheck = getRetrofitAdapter(context, GITHUB_ROOT, false).create(GotoVersionCheck.class);

        patchAboutUrl.setValue(context.getString(R.string.settings_mod_kccp_patch_en_link));
        // Also picks up a download that went on while no settings screen was around.
        kccpDownloader.addObserver(kccpObserver);
    }

    // ---------------------------------------------------------------------
    // Raw preference accessors
    // ---------------------------------------------------------------------

    public SharedPreferences getSharedPref() {
        return sharedPref;
    }

    public boolean getBoolean(String key, boolean defValue) {
        return sharedPref.getBoolean(key, defValue);
    }

    public String getString(String key, String defValue) {
        return sharedPref.getString(key, defValue);
    }

    public int getInt(String key, int defValue) {
        return sharedPref.getInt(key, defValue);
    }

    public int getSubtitleFontSize() {
        return sharedPref.getInt(PREF_SUBTITLE_FONTSIZE, DEFAULT_SUBTITLE_FONT_SIZE);
    }

    public String getAppVersion() {
        return BuildConfig.VERSION_NAME;
    }

    public void setBoolean(String key, boolean value) {
        sharedPref.edit().putBoolean(key, value).apply();
    }

    public void setString(String key, String value) {
        sharedPref.edit().putString(key, value).apply();
    }

    public String getLoginPassword() {
        return CredentialStore.getPassword(sharedPref);
    }

    /** Returns false if the password could not be encrypted and was not saved. */
    public boolean setLoginPassword(String password) {
        return CredentialStore.setPassword(sharedPref, password);
    }

    public void setInt(String key, int value) {
        sharedPref.edit().putInt(key, value).apply();
    }

    // ---------------------------------------------------------------------
    // Observable status, driven by SettingsStatusHost
    // ---------------------------------------------------------------------

    public LiveData<String> getPatchUpdateSummary() {
        return patchUpdateSummary;
    }

    public LiveData<Boolean> getPatchUpdateEnabled() {
        return patchUpdateEnabled;
    }

    public LiveData<String> getChsUpdateSummary() {
        return chsUpdateSummary;
    }

    public LiveData<Boolean> getChsEnabledState() {
        return chsEnabledState;
    }

    @Override
    protected void onCleared() {
        chsDownloader.shutdown();
        kccpDownloader.removeObserver(kccpObserver);
        super.onCleared();
    }

    public LiveData<String> getSubtitleUpdateSummary() {
        return subtitleUpdateSummary;
    }

    public LiveData<Boolean> getSubtitleUpdateEnabled() {
        return subtitleUpdateEnabled;
    }

    public LiveData<Integer> getPatchAboutTitleRes() {
        return patchAboutTitleRes;
    }

    public LiveData<String> getPatchAboutUrl() {
        return patchAboutUrl;
    }

    public LiveData<PatchDownloadState> getPatchDownloadState() {
        return patchDownloadState;
    }

    public LiveData<String> getPatchMessage() {
        return patchMessage;
    }

    public void consumePatchMessage() {
        patchMessage.setValue(null);
    }

    public LiveData<Boolean> getCacheClearing() {
        return cacheClearing;
    }

    public void setPatchUpdateStatus(String summary, boolean enabled) {
        patchUpdateSummary.setValue(summary);
        patchUpdateEnabled.setValue(enabled);
    }

    public void setSubtitleUpdateStatus(String summary, boolean enabled) {
        subtitleUpdateSummary.setValue(summary);
        subtitleUpdateEnabled.setValue(enabled);
    }

    public void setPatchGithubInfo(int titleResId, String url) {
        patchAboutTitleRes.setValue(titleResId);
        patchAboutUrl.setValue(url);
    }

    // ---------------------------------------------------------------------
    // Derived / dependent rows
    // ---------------------------------------------------------------------

    public boolean isKantai3dEnabled() {
        // Kantai3D only works with the WebGL renderer.
        return !sharedPref.getBoolean(PREF_LEGACY_RENDERER, false);
    }

    public boolean isKccpPatchEnabled() {
        return sharedPref.getBoolean(PREF_MOD_KCCP_LANG_PATCH, false);
    }

    public boolean isChsPatchEnabled() {
        return ChsConfig.INSTANCE.isEnabled();
    }

    public boolean isAlterGadgetEnabled() {
        return sharedPref.getBoolean(com.antest1.gotobrowser.Constants.PREF_ALTER_GADGET, false);
    }

    public String getKccpPatchSummary(String value) {
        if (PREF_MOD_KCCP_LANG_PATCH_EN.equals(value)) {
            return getApplication().getString(R.string.settings_mod_kccp_patch_en_summary);
        } else if (PREF_MOD_KCCP_LANG_PATCH_ID.equals(value)) {
            return getApplication().getString(R.string.settings_mod_kccp_patch_id_summary);
        } else if (PREF_MOD_KCCP_LANG_PATCH_KO.equals(value)) {
            return getApplication().getString(R.string.settings_mod_kccp_patch_ko_summary);
        } else if (PREF_MOD_KCCP_LANG_PATCH_KO_OOG.equals(value)) {
            return getApplication().getString(R.string.settings_mod_kccp_patch_ko_oog_summary);
        }
        return value;
    }

    // Whether each update check already ran since the settings sheet opened. The checks call
    // GitHub, so revisiting a screen reuses the last result instead of asking again.
    private boolean patchChecked = false;
    private boolean chsChecked = false;
    private boolean subtitleChecked = false;

    /** Called when the settings sheet opens: its update checks run again from scratch. */
    public void onSettingsOpened() {
        patchChecked = false;
        chsChecked = false;
        subtitleChecked = false;
    }

    /** Runs the patch update check unless it already ran since the sheet opened. */
    public void checkPatchUpdateOnce() {
        if (!patchChecked) refreshKccpDependentRows(null);
    }

    /** Runs the CHS patch update check unless it already ran since the sheet opened. */
    public void checkChsUpdateOnce() {
        if (!chsChecked) refreshChsUpdateStatus();
    }

    public void refreshChsUpdateStatus() {
        chsChecked = true;
        chsEnabledState.setValue(ChsConfig.INSTANCE.isEnabled());
        chsDownloader.checkUpdate(getApplication(), summary -> {
            chsUpdateSummary.setValue(summary);
            return kotlin.Unit.INSTANCE;
        });
    }

    public void onChsPatchToggled(boolean enabled) {
        ModPatchCoordinator.INSTANCE.onChsToggled(getApplication(), enabled);
        chsEnabledState.setValue(ChsConfig.INSTANCE.isEnabled());
        if (enabled) {
            refreshKccpDependentRows(null);
        }
        refreshChsUpdateStatus();
    }

    public void requestChsPatchUpdate() {
        chsDownloader.startDownload(host, summary -> {
            chsUpdateSummary.setValue(summary);
            return kotlin.Unit.INSTANCE;
        });
    }

    public void requestChsReleaseArchiveUpdate() {
        chsDownloader.startDownloadReleaseArchive(host, summary -> {
            chsUpdateSummary.setValue(summary);
            return kotlin.Unit.INSTANCE;
        });
    }

    public void cancelChsPatchUpdate() {
        chsDownloader.cancelDownload();
    }

    public void deleteChsPatch() {
        chsDownloader.deletePatchData(host, summary -> {
            chsUpdateSummary.setValue(summary);
            return kotlin.Unit.INSTANCE;
        });
    }

    /** Runs the subtitle update check unless it already ran since the sheet opened. */
    public void checkSubtitleUpdateOnce() {
        if (!subtitleChecked) refreshSubtitleDescription();
    }

    /**
     * Refresh the patch dropdown dependent rows (About link + Download row).
     * Mirrors the old SettingsFragment#updateKCCPLangPatchInfo and
     * #updateKCCPLangPatchDescriptionText.
     */
    public void refreshKccpDependentRows(String lang) {
        patchChecked = true;
        Context context = getApplication().getApplicationContext();
        if (lang == null) {
            lang = sharedPref.getString(PREF_MOD_KCCP_LANG_PATCH_NAME, PREF_MOD_KCCP_LANG_PATCH_EN);
        }

        if (PREF_MOD_KCCP_LANG_PATCH_ID.equals(lang)) {
            setPatchGithubInfo(R.string.settings_mod_kantaiid_about,
                    context.getString(R.string.settings_mod_kccp_patch_id_link));
        } else if (PREF_MOD_KCCP_LANG_PATCH_KO.equals(lang)) {
            setPatchGithubInfo(R.string.settings_mod_kantaiko_about,
                    context.getString(R.string.settings_mod_kccp_patch_ko_link));
        } else if (PREF_MOD_KCCP_LANG_PATCH_KO_OOG.equals(lang)) {
            setPatchGithubInfo(R.string.settings_mod_kantaiko_oog_about,
                    context.getString(R.string.settings_mod_kccp_patch_ko_oog_link));
        } else {
            setPatchGithubInfo(R.string.settings_mod_kantaien_about,
                    context.getString(R.string.settings_mod_kccp_patch_en_link));
        }

        if (sharedPref.getBoolean(PREF_MOD_KCCP_LANG_PATCH, false)) {
            enUtils.setTargetLanguage(lang);
            enUtils.checkKantaiEnUpdate(host);
        } else {
            setPatchUpdateStatus("Mod disabled.", false);
        }
    }

    public void refreshSubtitleDescription() {
        subtitleChecked = true;
        String subtitleLocale = sharedPref.getString(PREF_SUBTITLE_LOCALE, "");
        if (!subtitleLocale.isEmpty()) {
            SubtitleProviderUtils.getSubtitleProvider(subtitleLocale)
                    .checkUpdateFromPreference(host, subtitleLocale, versionTable);
        } else {
            // No language chosen yet: the language row already shows the
            // "select a language" hint, so keep this row's summary blank.
            setSubtitleUpdateStatus("", false);
        }
    }

    // ---------------------------------------------------------------------
    // Row actions
    // ---------------------------------------------------------------------

    public void checkAppUpdate(android.app.Activity activity) {
        KcUtils.requestLatestAppVersion(activity, appCheck, true);
    }

    public void checkAppUpdate(android.app.Activity activity, MessageCallback onMessage) {
        KcUtils.requestLatestAppVersion(activity, appCheck, true, onMessage);
    }

    /**
     * Clears the WebView and resource caches. The file deletion runs on a background thread:
     * the resource cache can hold hundreds of MB, and deleting it on the main thread froze
     * the app. {@code onDone} runs on the main thread once everything is deleted. Ignored
     * while a previous clear is still running.
     */
    public void clearBrowserCache(Runnable onDone) {
        if (Boolean.TRUE.equals(cacheClearing.getValue())) return;
        cacheClearing.setValue(true);

        Context context = getApplication().getApplicationContext();
        // WebView must be used on the main thread; clearing its own cache is quick.
        WebView webview = new WebView(context);
        webview.clearCache(true);
        webview.destroy();

        Handler mainHandler = new Handler(Looper.getMainLooper());
        new Thread(() -> {
            try {
                deleteCacheFiles(context);
            } catch (RuntimeException e) {
                KcUtils.reportException(e);
            } finally {
                mainHandler.post(() -> {
                    cacheClearing.setValue(false);
                    if (onDone != null) onDone.run();
                });
            }
        }, "clear-cache").start();
    }

    private void deleteCacheFiles(Context context) {
        // clear version table
        versionTable.clearVersionDatabase();

        // clear internal cache dir
        clearApplicationCache(context, context.getCacheDir());

        // clear resource cache dir
        File cache_dir = new File(KcUtils.getAppCacheFileDir(context, CACHE_DIR));
        clearApplicationCache(context, cache_dir);

        // clear legacy cache dir
        File cache_old = new File(KcUtils.getAppCacheFileDir(context, "/cache/"));
        if (cache_old.exists()) {
            clearApplicationCache(context, cache_old);
            cache_old.delete();
        }

        // clear patched cache dir
        for (KenPatcher.PatchLanguage language : KenPatcher.PatchLanguage.values()) {
            String folderName = "/_patched_cache_" + language.name().toLowerCase();
            String patched_cache_dir = KcUtils.getAppCacheFileDir(context, folderName);
            clearApplicationCache(context, new File(patched_cache_dir));
        }
    }

    public void downloadSubtitleUpdate() {
        SubtitleProviderUtils.getCurrentSubtitleProvider()
                .downloadUpdateFromPreference(host, versionTable);
    }

    public void requestPatchUpdate() {
        // Started first: the job behind the download can only be scheduled while the app is
        // in front, which the permission dialog would no longer be.
        kccpDownloader.startUpdate(getApplication());
        requestNotificationPermission();
    }

    /**
     * The patch download shows its progress in a notification, which needs the permission
     * from Android 13; until now only the screenshot mode asked for it. The download runs
     * either way.
     */
    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return;
        Activity activity = dialogActivity();
        if (activity == null) return;
        if (ContextCompat.checkSelfPermission(activity, Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED) return;
        ActivityCompat.requestPermissions(activity,
                new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQUEST_NOTIFICATION_PERMISSION);
    }

    /**
     * Looks for updates of the enabled third-party patches that are installed, on a background
     * thread. {@code onFound} runs on the main thread once per patch with an update.
     * Leftovers of an interrupted KCCP install are cleaned up first, which can also bring
     * back an install moved aside by a cut-off swap.
     */
    public void checkPatchUpdates(Consumer<PatchUpdate> onFound) {
        Context context = getApplication().getApplicationContext();
        boolean kccpEnabled = isKccpPatchEnabled();
        String kccpPref = sharedPref.getString(PREF_MOD_KCCP_LANG_PATCH_NAME, PREF_MOD_KCCP_LANG_PATCH_EN);
        Handler mainHandler = new Handler(Looper.getMainLooper());
        Future<?> recovery = kccpDownloader.recoverInterruptedInstalls(context);
        new Thread(() -> {
            try {
                recovery.get();
            } catch (ExecutionException | InterruptedException | CancellationException e) {
                Log.w("GOTO", "Patch install recovery did not finish: " + e.getMessage());
            }
            if (kccpEnabled) {
                KenPatcher.PatchLanguage language = KenPatcher.getCurrentPatchLanguage(kccpPref);
                String version = KcEnUtils.findAvailableUpdate(context, language);
                if (version != null) {
                    String title = KcEnUtils.getPatchTitle(language);
                    mainHandler.post(() -> onFound.accept(
                            new PatchUpdate(PatchUpdate.Kind.KCCP, title, version)));
                }
            }
            String chsVersion = chsDownloader.findAvailableUpdate(context);
            if (chsVersion != null) {
                String title = context.getString(R.string.settings_mod_chs_enable);
                mainHandler.post(() -> onFound.accept(
                        new PatchUpdate(PatchUpdate.Kind.CHS, title, chsVersion)));
            }
        }, "patch-update-check").start();
    }

    /**
     * Starts the download of an update found by {@link #checkPatchUpdates}. The notice can be
     * answered after a download was started from the sheet; that one is left to finish.
     */
    public void startPatchUpdate(PatchUpdate update) {
        if (update.getKind() == PatchUpdate.Kind.CHS) {
            if (chsDownloader.isDownloadActive()) return;
            requestChsPatchUpdate();
        } else {
            enUtils.setTargetLanguage(
                    sharedPref.getString(PREF_MOD_KCCP_LANG_PATCH_NAME, PREF_MOD_KCCP_LANG_PATCH_EN));
            requestPatchUpdate();
        }
    }

    /**
     * Deletes the downloaded patch data; the confirmation dialog lives in the settings sheet.
     * The download row is checked again afterwards, so it offers the install.
     */
    public void deletePatch() {
        kccpDownloader.deletePatch(host, () -> refreshKccpDependentRows(null));
    }

    public void onSubtitleLocaleChanged(String localeCode) {
        SubtitleProviderUtils.getSubtitleProvider(localeCode)
                .checkUpdateFromPreference(host, localeCode, versionTable);
    }

    public void onPatchLanguageChanged(String lang) {
        sharedPref.edit().putString(PREF_MOD_KCCP_LANG_PATCH_NAME, lang).apply();
        refreshKccpDependentRows(lang);
    }

    public void onAlterGadgetChanged() {
        setBoolean(com.antest1.gotobrowser.Constants.PREF_ALTER_GADGET, isAlterGadgetEnabled());
    }

    public void onExternalCacheChanged() {
        refreshSubtitleDescription();
    }

    public void onLegacyRendererChanged() {
        // Dependent rows (PREF_MOD_KANTAI3D) recompute from shared prefs.
    }

    public void onKccpPatchChanged() {
        ModPatchCoordinator.INSTANCE.onKccpToggled(getApplication(), isKccpPatchEnabled());
        chsEnabledState.setValue(ChsConfig.INSTANCE.isEnabled());
        if (isKccpPatchEnabled()) {
            refreshChsUpdateStatus();
        }
        refreshKccpDependentRows(null);
    }

    /**
     * @return true if the change is accepted, false if it should be rejected
     *         (e.g. PROXY_OVERRIDE is not supported on this device).
     */
    public boolean onAlterMethodSelected(String value) {
        if (PREF_ALTER_METHOD_PROXY.equals(value)
                && !androidx.webkit.WebViewFeature.isFeatureSupported(
                androidx.webkit.WebViewFeature.PROXY_OVERRIDE)) {
            return false;
        }
        setString(PREF_ALTER_METHOD, value);
        return true;
    }

    public void onAlterEndpointChanged(String value) {
        if (value == null || value.isEmpty()) {
            value = DEFAULT_ALTER_GADGET_URL;
        }
        setString(PREF_ALTER_ENDPOINT, value);
    }

    public String getAlterEndpoint() {
        return sharedPref.getString(PREF_ALTER_ENDPOINT, DEFAULT_ALTER_GADGET_URL);
    }

    public Intent getPatchAboutIntent() {
        String url = patchAboutUrl.getValue();
        Intent intent = new Intent(Intent.ACTION_VIEW);
        if (url != null) intent.setData(Uri.parse(url));
        return intent;
    }

    /** Shows the KCCP patch download, which can outlive this ViewModel, on the settings sheet. */
    private final KccpPatchDownloader.Observer kccpObserver = new KccpPatchDownloader.Observer() {
        @Override
        public void onDownloadStateChanged(@NonNull PatchDownloadState state) {
            patchDownloadState.setValue(state);
        }

        @Override
        public void onDownloadFinished(@NonNull String message, @NonNull KccpPatchDownloader.Result result) {
            patchMessage.setValue(message);
            if (result == KccpPatchDownloader.Result.SUCCEEDED) {
                setPatchUpdateStatus(getApplication().getString(R.string.setting_latest_version), false);
            } else {
                // The install may be gone, removed to make room.
                refreshKccpDependentRows(null);
            }
        }
    };

    // ---------------------------------------------------------------------
    // SettingsStatusHost backed by this ViewModel's LiveData
    // ---------------------------------------------------------------------

    private final SettingsStatusHost host = new SettingsStatusHost() {
        @Override
        public Context getContext() {
            Activity activity = dialogActivity();
            return activity != null ? activity : getApplication().getApplicationContext();
        }

        @Override
        public Context requireContext() {
            return dialogActivity();
        }

        @Override
        public String getString(int resId) {
            return getApplication().getString(resId);
        }

        @Override
        public void setPatchUpdateStatus(String summary, boolean enabled) {
            SettingsViewModel.this.setPatchUpdateStatus(summary, enabled);
        }

        @Override
        public void setSubtitleUpdateStatus(String summary, boolean enabled) {
            SettingsViewModel.this.setSubtitleUpdateStatus(summary, enabled);
        }

        @Override
        public void setPatchDownloadState(@NonNull PatchDownloadState state) {
            patchDownloadState.setValue(state);
        }

        @Override
        public void showPatchMessage(@NonNull String message) {
            patchMessage.setValue(message);
        }

        @Override
        public void setPatchGithubInfo(int titleResId, String url) {
            SettingsViewModel.this.setPatchGithubInfo(titleResId, url);
        }

        @Override
        public void onSubtitleDataUpdated() {
            Activity activity = dialogActivity();
            if (activity instanceof BrowserActivity) {
                ((BrowserActivity) activity).loadSubtitleData(true);
            }
        }
    };

    public static String formatSubtitleExample(Context context, int size) {
        return String.format(Locale.US, context.getString(R.string.settings_subtitle_example), size);
    }

    public void setSubtitleLoaded(boolean value) {
        // Retained for interface parity with the previous fragment implementation.
    }
}