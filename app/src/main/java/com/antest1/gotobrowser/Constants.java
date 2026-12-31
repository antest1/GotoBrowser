package com.antest1.gotobrowser;

public class Constants {
    public static final int VERSION_TABLE_VERSION = 1;
    public static final int CACHE_SIZE_BYTES = 1024 * 1024 * 2;

    public static final int REQUEST_NOTIFICATION_PERMISSION = 100;

    public static final String PREF_LANDSCAPE = "pref_landscape";
    public static final String PREF_ADJUSTMENT = "pref_adjustment";
    public static final String PREF_CONNECTOR = "pref_connector";
    public static final String PREF_SILENT = "pref_silent";
    public static final String PREF_BROADCAST = "pref_broadcast";
    public static final String PREF_PANELSTART = "pref_panelstart";
    public static final String PREF_KEYBOARD = "pref_keyboard";
    public static final String PREF_MUTEMODE = "pref_mutemode";
    public static final String PREF_CAPTURE = "pref_camera";
    public static final String PREF_LOCKMODE = "pref_lockmode";
    public static final String PREF_KEEPMODE = "pref_keepmode";
    public static final String PREF_SHOWCC = "pref_showcc";
    public static final String PREF_DISABLE_REFRESH_DIALOG = "pref_disable_refresh_dialog";
    public static final String PREF_QUICK_GAME_RELOAD = "pref_quick_game_reload";
    public static final String PREF_LATEST_URL = "pref_latest_url";
    public static final String PREF_DMM_ID = "pref_autocomplete_id";
    public static final String PREF_DMM_PASS = "pref_autocomplete_pass";
    public static final String PREF_SUBTITLE_LOCALE = "pref_subtitle_locale";
    public static final String PREF_SUBTITLE_UPDATE = "pref_subtitle_update";
    public static final String PREF_FONT_PREFETCH = "pref_font_prefetch";
    public static final String PREF_PIP_MODE = "pref_pip_mode";
    public static final String PREF_ALTER_GADGET = "pref_alter_gadget";
    public static final String PREF_CHECK_UPDATE = "pref_check_update";
    public static final String PREF_MULTIWIN_MARGIN = "pref_multiwin_margin";
    public static final String PREF_GAME_ALIGN = "pref_game_align";
    public static final String PREF_TOOLBAR_POSITION = "pref_toolbar_position";
    public static final String PREF_TOOLBAR_SWIPE = "pref_toolbar_swipe";
    public static final String PREF_DEVTOOLS_DEBUG = "pref_devtools_debug";
    public static final String PREF_ALTER_METHOD = "pref_alter_method";
    public static final String PREF_ALTER_ENDPOINT = "pref_alter_endpoint";
    public static final String PREF_ALTER_AUTO_DISABLE = "pref_alter_auto_disable";
    public static final String PREF_TP_DISCLAIMED = "pref_tp_disclaimed";
    public static final String PREF_LEGACY_RENDERER = "pref_legacy_renderer";
    public static final String PREF_MOD_KANTAI3D = "pref_mod_kantai3d";
    public static final String PREF_MOD_KCCP_LANG_PATCH = "pref_mod_kccp_lang_patch";
    public static final String PREF_MOD_KCCP_LANG_PATCH_NAME = "pref_mod_kccp_lang_patch_name";
    public static final String PREF_MOD_KCCP_LANG_PATCH_GITHUB = "pref_github_kccp";
    public static final String PREF_MOD_KCCP_LANG_PATCH_EN = "kccp_lang_en";
    public static final String PREF_MOD_KCCP_LANG_PATCH_ID = "kccp_lang_id";
    public static final String PREF_MOD_KCCP_LANG_PATCH_KO = "kccp_lang_ko";
    public static final String PREF_MOD_KCCP_LANG_PATCH_KO_OOG = "kccp_lang_ko_oog";

    public static final String PREF_MOD_KANTAIEN_UPDATE = "pref_mod_kantaien_update";
    public static final String PREF_MOD_KANTAIEN_DELETE = "pref_mod_kantaien_delete";
    public static final String PREF_MOD_FPS = "pref_mod_fps";
    public static final String PREF_FPS_LIMIT = "pref_fps_limit";
    public static final String DEFAULT_FPS_LIMIT = "default";
    public static final String PREF_MOD_CRIT = "pref_mod_crit";
    public static final String PREF_USE_EXTCACHE = "pref_use_extcache";
    public static final String PREF_UI_HELP_CHECKED = "pref_ui_help_checked";
    public static final String PREF_DOWNLOAD_RETRY = "pref_retry";
    public static final String PREF_CURSOR_MODE = "pref_cursor_mode";
    public static final String PREF_SUBTITLE_FONTSIZE = "pref_subtitle_size";

    public static final String PREF_ALTER_METHOD_URL = "1";
    public static final String PREF_ALTER_METHOD_PROXY = "2";

    public static final String CONN_DMM = "DMM direct";
    public static final String CONN_OOI = "ooi.moe";

    public static final String URL_DMM = "https://play.games.dmm.com/game/kancolle";
    public static final String URL_OOI = "https://ooi.moe/";
    public static final String URL_OOI_ORIGIN = "https://ooi.moe";
    public static final String[] URL_LIST = {URL_DMM, URL_OOI};
    public static final String URL_GOOGLE_ACCOUNTS = "https://accounts.google.com/";

    public static final String URL_DMM_LOGIN = "www.dmm.com/my/-/login/";
    public static final String URL_DMM_LOGIN_2 = "accounts.dmm.com/service/login/password";
    public static final String URL_DMM_FOREIGN = "www.dmm.com/netgame/foreign";
    public static final String URL_DMM_FOREIGN_2 = "special.dmm.com/not-available-in-your-region";
    public static final String URL_OOI_1 = "ooi.moe/kancolle";
    public static final String URL_DMM_LOGOUT = "https://www.dmm.com/my/-/login/logout/=/path=Sg9VTQFXDFcXFl5bWlcKGExKUVdUXgFNEU0KSVMVR28MBQ0BUwJZBwxK";
    public static final String URL_OOI_LOGOUT = "https://ooi.moe/logout";

    public static final String ADD_VIEWPORT_META = "var metaTag=document.createElement('meta');metaTag.name='viewport',metaTag.content='width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=0',document.getElementsByTagName('head')[0].appendChild(metaTag);";

    public static final String MUTE_SEND_DMM = "(function(){var msg={sound:%d};var origin=\"*\";var game_frame=document.getElementById(\"game_frame\");if(game_frame!=null){game_frame.contentWindow.postMessage(msg,origin)};return \"done\"})()";
    public static final String MUTE_SEND_OOI = "(function(){var msg={sound:%d};var origin=\"*\";var game_frame=document.getElementById(\"externalswf\");if(game_frame!=null){game_frame.contentWindow.postMessage(msg,origin)};return \"done\"})()";
    public static final String MUTE_LISTEN = "\nwindow.addEventListener(\"message\",function(e){(e.data.sound!=null)&&(global_mute=e.data.sound,Howler.mute(global_mute),(!global_mute&&gb_h&&gb_h&&!gb_h.playing())&&gb_h.play())});";
    public static final String DMM_COOKIE = "document.cookie='ckcy_remedied_check=\"ec_mrnhbtk\";expires={date};path=/;domain=.dmm.com';document.cookie='ckcy=1;path=/;domain=.dmm.com;expires={date};path=/;domain=.dmm.com';";
    public static final String CAPTURE_SEND_DMM = "(function(){var msg={capture:true};var origin=\"*\";var doc=document.getElementById(\"game_frame\");if(doc){doc.contentWindow.postMessage(msg,origin)}else{document.getElementsByTagName(\"iframe\")[0].contentWindow.postMessage(msg,origin)};return\"done\"})()";
    public static final String CAPTURE_SEND_OOI = "(function(){var msg={capture:true};var origin=\"*\";var doc=document.getElementById(\"externalswf\");if(doc){doc.contentWindow.postMessage(msg,origin)}else{document.getElementsByTagName(\"iframe\")[0].contentWindow.postMessage(msg,origin)};return\"done\"})()";
    public static final String CAPTURE_LISTEN = "window.addEventListener(\"message\",function(e){if(e.data.capture!=null){(async function(){{let canvas=document.querySelector('canvas');requestAnimationFrame(()=>{{if(canvas!=null){let dataurl=canvas.toDataURL('image/png');GotoBrowser.kcs_process_canvas_dataurl(dataurl);}}});}})();}});";

    public static final String REFRESH_GAME_FRAME_DMM = "(function(){var f=document.getElementById(\"game_frame\")||document.getElementsByTagName(\"iframe\")[0];if(f!=null&&f.contentWindow){f.contentWindow.postMessage(\"gotobrowser_quick_reload\",\"*\");return \"done\";}location.reload();return \"fallback\";})()";
    // Adds the ooi.css asset to an ooi.moe page (not the game frame) as a <style>; %s is the CSS as
    // a JS string literal. Does nothing the second time, so it can run at document start and on load.
    public static final String OOI_STYLE_SCRIPT = "(function(){try{if(window!==window.top)return;var id=\"gotobrowser-ooi-style\";if(document.getElementById(id))return;var s=document.createElement(\"style\");s.id=id;s.textContent=%s;(document.head||document.documentElement).appendChild(s);}catch(e){}})();";
    public static final String REFRESH_GAME_FRAME_OOI = "(function(){var f=document.getElementById(\"externalswf\")||document.getElementsByTagName(\"iframe\")[0];if(f!=null&&f.contentWindow){f.contentWindow.postMessage(\"gotobrowser_quick_reload\",\"*\");return \"done\";}location.reload();return \"fallback\";})()";

    public static final String ADJUST_SCRIPT = "(()=>{const t=\"data-game-resize-init\",e=1200;if(document.documentElement.hasAttribute(t))return;document.documentElement.setAttribute(t,\"true\");const n=()=>{const t=document.querySelector(\".gamesResetStyle\");if(!t)return!1;const n=document.createElement(\"style\");n.textContent=\".gamesResetStyle>main{margin:0!important;padding:0!important}.gamesResetStyle>:not(main){display:none!important}#game_frame{transform-origin:top left}\",document.head.appendChild(n);const i=document.getElementById(\"game_frame\");if(!i)return!1;const o=()=>{console.log(\"innerWidth:\",window.innerWidth),i.style.transform=`scale(${window.innerWidth/e})`};let r=0;const a=()=>{cancelAnimationFrame(r),r=requestAnimationFrame(o)};return window.addEventListener(\"resize\",a,{passive:!0}),o(),!0},i=new MutationObserver((()=>{n()&&i.disconnect()}));i.observe(document.body,{childList:!0,subtree:!0}),n()})();";
    public static final String AUTOCOMPLETE_DMM = "function v(e,t){let o=Object.getOwnPropertyDescriptor(e,\"value\").set,s=Object.getPrototypeOf(e),l=Object.getOwnPropertyDescriptor(s,\"value\").set;o&&o!==l?l.call(e,t):o.call(e,t)}if(document.forms.loginForm!=undefined){v(document.forms.loginForm.elements.login_id,\"%s\"),document.forms.loginForm.elements.login_id.dispatchEvent(new Event(\"input\",{bubbles:!0})),v(document.forms.loginForm.elements.password,\"%s\"),document.forms.loginForm.elements.password.dispatchEvent(new Event(\"input\",{bubbles:!0}));}";
    // %s are JS string literals (see WebViewManager.ooiAutofillScript). An empty value leaves the
    // field alone, so the account ooi.moe remembers itself is kept when none is saved in the app.
    public static final String AUTOCOMPLETE_OOI = "(function(){function f(n,v){var e=document.querySelector('input[name=\"'+n+'\"]');if(e&&v)e.value=v;}f(\"login_id\",%s);f(\"password\",%s);})();";

    public static final String GITHUB_ROOT = "https://github.com/";
    public static final String GITHUBAPI_ROOT = "https://api.github.com/";
    public static final String SUBTITLE_ROOT = "https://raw.githubusercontent.com/";
    public static final String SUBTITLE_SIZE_PATH = "src/data/quotes_size.json";
    public static final String SUBTITLE_PATH_FORMAT = "data/%s/quotes.json";

    public static final String[] REQUEST_BLOCK_RULES = {
            "twitter.com/i/jot",
            "dmm.com/latest/js/dmm.tracking",
            "doubleclick.net",
            "googletagmanager.com/",
            "facebook.com",
            "pics.dmm.com/"
    };

    public static final String GADGET_OSAPI_IFR = "osapi.dmm.com/gadgets/ifr?aid=854854";
    public static final String GADGET_HTTP_URL = "http://w00g.kancolle-server.com/";
    public static final String GADGET_HTTPS_URL = "https://w00g.kancolle-server.com/";
    public static final String DEFAULT_ALTER_GADGET_URL = "https://kcwiki.github.io/cache/";

    public static final int DEFAULT_SUBTITLE_FONT_SIZE = 18;

    public static final String PREF_CURSOR_MODE_TOUCH = "1";
    public static final String PREF_CURSOR_MODE_MOUSE = "2";
    public static final String PREF_GAME_ALIGN_CENTER = "center";
    public static final String PREF_GAME_ALIGN_TOP = "top";
    public static final String PREF_TOOLBAR_POSITION_CENTER = "center";
    public static final String PREF_TOOLBAR_POSITION_TOP = "top";

    public static final String APP_UI_HELP_VER = "20211002";
    public static final String KCANOTIFY_PACKAGE_NAME = "com.antest1.kcanotify";

    public static final String CACHE_DIR = "/browser_cache/";
}
