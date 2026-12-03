package br.projetor.glass;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Outline;
import android.net.Uri;
import android.view.ViewOutlineProvider;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextClock;
import android.widget.TextView;
import android.widget.Toast;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class MainActivity extends Activity {

    private static final String DEFAULT_FAVS =
        "com.stremio.one,com.world.youcinetv,com.android.chrome,com.waxrain.airplaydmr2,"
        + "com.softwinner.miracastReceiver,org.xbmc.kodi";

    // Botoes redondos do topo (se instalados)
    private static final String[] TOP_BTNS = {
        "com.softwinner.miracastReceiver", "com.htc.htcsettings", "com.android.tv.settings"
    };

    // Seletor de fonte do fabricante (HDMI1/2/3, CVBS). Abre por cima da home.
    private static final String SOURCE_PKG = "com.softwinner.awsource";
    private static final String SOURCE_CLS = "com.softwinner.awsource.MainActivity";

    // ===================== idiomas =====================
    // O Glass Home segue o idioma do sistema: portugues, espanhol ou ingles (padrao).
    // Para trocar, use o botao de idioma no topo (abre a tela de idioma do Android).
    private static int lang() {
        String l = java.util.Locale.getDefault().getLanguage();
        return l.equals("pt") ? 0 : l.equals("es") ? 2 : 1;
    }

    private static final int S_MOVIES = 0, S_SERIES = 1, S_ALL_APPS = 2, S_FAV_ADD = 3, S_FAV_DEL = 4,
        S_KEY_SAVED = 5, S_KEY_REMOVED = 6, S_NO_OVERVIEW = 7, S_NO_KEY = 8, S_LOADING = 9,
        S_OFFLINE = 10, S_HINT = 11, S_HDMI = 12, S_LANG = 13, S_WATCH = 14, S_NO_SOURCE = 15,
        S_ALL_APPS_BTN = 16, S_FILES = 17, S_FILES_HINT = 18, S_EMPTY = 19, S_NO_USB = 20,
        S_NEED_PERM = 21, S_NO_APP = 22, S_FREE = 23, S_MORE = 24, S_USB_ON = 25, S_INTERNAL = 26,
        S_NO_READ = 27, S_SEC_USB = 28, S_USB_HINT = 29;

    private static final String[][] TXT = {
        {"Filmes em alta", "Trending movies", "Películas populares"},
        {"Séries em alta", "Trending series", "Series populares"},
        {"Todos os apps", "All apps", "Todas las apps"},
        {" adicionado aos favoritos", " added to favorites", " añadido a favoritos"},
        {" removido dos favoritos", " removed from favorites", " quitado de favoritos"},
        {"Chave do TMDB salva", "TMDB key saved", "Clave de TMDB guardada"},
        {"Chave do TMDB removida", "TMDB key removed", "Clave de TMDB eliminada"},
        {"Sinopse indisponível em português.", "No synopsis available in English.",
            "Sinopsis no disponible en español."},
        {"Recomendações desligadas: falta a chave do TMDB (veja o README do projeto).",
            "Recommendations off: the TMDB key is missing (see the project README).",
            "Recomendaciones desactivadas: falta la clave de TMDB (mira el README del proyecto)."},
        {"Carregando recomendações...", "Loading recommendations...", "Cargando recomendaciones..."},
        {"Sem conexão para carregar recomendações", "No connection to load recommendations",
            "Sin conexión para cargar recomendaciones"},
        {"Segure OK para favoritar / desfavoritar  ·  Voltar para a home",
            "Hold OK to add / remove favorites  ·  Back to go home",
            "Mantén OK para añadir / quitar favoritos  ·  Atrás para volver"},
        {"Entrada HDMI", "HDMI input", "Entrada HDMI"},
        {"Idioma", "Language", "Idioma"},
        {"assistir ", "watch ", "ver "},
        {"Seletor de fonte não encontrado neste aparelho", "Source selector not found on this device",
            "Selector de fuente no encontrado en este equipo"},
        {"Todos os apps", "All apps", "Todas las apps"},
        {"Arquivos", "Files", "Archivos"},
        {"OK abre  ·  Voltar sobe uma pasta", "OK opens  ·  Back goes up one folder",
            "OK abre  ·  Atrás sube una carpeta"},
        {"Pasta vazia", "Empty folder", "Carpeta vacía"},
        {"Nenhum pendrive conectado", "No USB drive connected", "Ningún pendrive conectado"},
        {"Permita que o Glass Home leia os arquivos. Aperte OK.",
            "Allow Glass Home to read your files. Press OK.",
            "Permite que Glass Home lea los archivos. Pulsa OK."},
        {"Nenhum app instalado abre este tipo de arquivo", "No installed app opens this file type",
            "Ninguna app instalada abre este tipo de archivo"},
        {"%1$s livres de %2$s", "%1$s free of %2$s", "%1$s libres de %2$s"},
        {"... e mais %d itens", "... and %d more items", "... y %d elementos más"},
        {"Pendrive conectado", "USB drive connected", "Pendrive conectado"},
        {"Memória interna", "Internal memory", "Memoria interna"},
        {"Não foi possível ler esta pasta", "Could not read this folder", "No se pudo leer esta carpeta"},
        {"Pendrive", "USB drive", "Pendrive"},
        {"Encaixe o pendrive na porta USB do projetor", "Plug the USB drive into the projector",
            "Conecta el pendrive al proyector"},
    };

    private static String t(int id) { return TXT[id][lang()]; }

    // idioma pedido ao TMDB (ex.: pt-BR, en-US, es-ES)
    private static String tmdbLang() { return java.util.Locale.getDefault().toLanguageTag(); }

    private float d;
    private SharedPreferences prefs;
    private String focusPkg;
    private boolean showAll = false;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        d = getResources().getDisplayMetrics().density;
        prefs = getSharedPreferences("glass", MODE_PRIVATE);
        readKeyFromIntent(getIntent());
        registerMediaReceiver();
        build();
    }

    @Override
    protected void onDestroy() {
        try { unregisterReceiver(mediaReceiver); } catch (Exception e) { }
        super.onDestroy();
    }

    @Override
    protected void onNewIntent(Intent i) {
        super.onNewIntent(i);
        readKeyFromIntent(i);
        showAll = false;
        showFiles = false;
        cwd = null;
        build();
    }

    // Chave do TMDB: a enviada pelo ADB (fica salva no aparelho) ou, se nao houver, a compilada no app.
    // Enviar:  adb shell am start -n br.projetor.glass/.MainActivity --es tmdb_key SUA_CHAVE
    private String tmdbKey() {
        String k = prefs != null ? prefs.getString("tmdb_key", "") : "";
        return k.length() > 0 ? k : Secrets.TMDB_KEY;
    }

    private void readKeyFromIntent(Intent i) {
        if (i == null || !i.hasExtra("tmdb_key")) return;
        String k = i.getStringExtra("tmdb_key");
        prefs.edit().putString("tmdb_key", k == null ? "" : k.trim()).apply();
        cache[0] = null; cache[1] = null; genreNames[0] = null; genreNames[1] = null;
        Toast.makeText(this, t(k == null || k.trim().length() == 0 ? S_KEY_REMOVED : S_KEY_SAVED),
            Toast.LENGTH_SHORT).show();
    }

    private int dp(int v) { return (int) (v * d + 0.5f); }

    private List<String> loadFavs() {
        String s = prefs.getString("favs", DEFAULT_FAVS);
        List<String> l = new ArrayList<String>();
        for (String p : s.split(",")) if (p.length() > 0) l.add(p);
        return l;
    }

    private void saveFavs(List<String> l) {
        StringBuilder sb = new StringBuilder();
        for (String p : l) { if (sb.length() > 0) sb.append(','); sb.append(p); }
        prefs.edit().putString("favs", sb.toString()).apply();
    }

    private void toggleFav(String pkg, String label) {
        List<String> f = loadFavs();
        boolean now;
        if (f.contains(pkg)) { f.remove(pkg); now = false; } else { f.add(pkg); now = true; }
        saveFavs(f);
        focusPkg = showAll ? pkg : null;
        Toast.makeText(this, label + t(now ? S_FAV_ADD : S_FAV_DEL),
            Toast.LENGTH_SHORT).show();
        build();
    }

    private static class App {
        String pkg, label; Intent intent; Drawable icon;
    }

    private List<App> loadApps() {
        PackageManager pm = getPackageManager();
        Intent main = new Intent(Intent.ACTION_MAIN);
        main.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> ris = pm.queryIntentActivities(main, 0);
        Intent lb = new Intent(Intent.ACTION_MAIN);
        lb.addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER);
        ris.addAll(pm.queryIntentActivities(lb, 0));
        List<App> apps = new ArrayList<App>();
        List<String> seen = new ArrayList<String>();
        for (ResolveInfo ri : ris) {
            String pkg = ri.activityInfo.packageName;
            if (pkg.equals(getPackageName()) || seen.contains(pkg)) continue;
            seen.add(pkg);
            App a = new App();
            a.pkg = pkg;
            a.label = ri.loadLabel(pm).toString();
            a.icon = ri.loadIcon(pm);
            a.intent = new Intent(Intent.ACTION_MAIN);
            a.intent.setClassName(pkg, ri.activityInfo.name);
            apps.add(a);
        }
        final Collator col = Collator.getInstance();
        Collections.sort(apps, new Comparator<App>() {
            public int compare(App x, App y) { return col.compare(x.label, y.label); }
        });
        return apps;
    }

    private App find(List<App> apps, String pkg) {
        for (App a : apps) if (a.pkg.equals(pkg)) return a;
        return null;
    }

    private void launch(App a) {
        try {
            a.intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(a.intent);
        } catch (Exception e) { }
    }

    private void build() {
        List<App> apps = loadApps();
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[]{0xFF05070D, 0xFF0B1224, 0xFF1A1033}));
        if (showFiles) buildFiles(root);
        else if (showAll) buildAll(root, apps);
        else buildHome(root, apps);
        setContentView(root);
    }

    // ===================== HOME (estilo prateleira de vidro) =====================
    private void buildHome(LinearLayout root, List<App> apps) {
        root.setPadding(dp(36), dp(12), dp(36), dp(12));

        // ---- topo: relogio a esquerda, botoes redondos a direita
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.TOP);
        root.addView(top, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout clockBox = new LinearLayout(this);
        clockBox.setOrientation(LinearLayout.VERTICAL);
        top.addView(clockBox, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextClock clock = new TextClock(this);
        clock.setFormat24Hour("HH:mm");
        clock.setFormat12Hour("HH:mm");
        clock.setTextColor(0xFFFFFFFF);
        clock.setTextSize(34);
        clock.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
        clockBox.addView(clock);
        TextClock date = new TextClock(this);
        String dpat = android.text.format.DateFormat.getBestDateTimePattern(
            java.util.Locale.getDefault(), "EEEEdMMMM");
        date.setFormat24Hour(dpat);
        date.setFormat12Hour(dpat);
        date.setTextColor(0xB3FFFFFF);
        date.setTextSize(15);
        clockBox.addView(date);

        LinearLayout btns = new LinearLayout(this);
        btns.setOrientation(LinearLayout.HORIZONTAL);
        btns.setGravity(Gravity.CENTER_VERTICAL);
        top.addView(btns, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        // nome do botao focado, a esquerda dos botoes
        btnLabel = new TextView(this);
        btnLabel.setTextColor(0xE6FFFFFF);
        btnLabel.setTextSize(13);
        btnLabel.setPadding(0, 0, dp(4), 0);
        btns.addView(btnLabel);

        if (canStart(sourceIntent())) {
            btns.addView(roundButton(new HdmiIcon(this), t(S_HDMI), new View.OnClickListener() {
                public void onClick(View v) { openHdmi(); }
            }));
        }
        btns.addView(roundButton(new TypeIcon(this, K_FOLDER, true), t(S_FILES), new View.OnClickListener() {
            public void onClick(View v) { openFiles(); }
        }));
        btns.addView(roundButton(new GlobeIcon(this), t(S_LANG), new View.OnClickListener() {
            public void onClick(View v) { openLanguage(); }
        }));
        for (String p : TOP_BTNS) {
            final App a = find(apps, p);
            if (a == null) continue;
            ImageView iv = new ImageView(this);
            iv.setImageDrawable(a.icon);
            btns.addView(roundButton(iv, a.label, new View.OnClickListener() {
                public void onClick(View v) { launch(a); }
            }));
        }
        btns.addView(roundButton(new GridIcon(this), t(S_ALL_APPS_BTN), new View.OnClickListener() {
            public void onClick(View v) { showAll = true; build(); }
        }));

        // ---- filmes em alta (posters)
        LinearLayout mh = new LinearLayout(this);
        mh.setOrientation(LinearLayout.HORIZONTAL);
        mh.setGravity(Gravity.CENTER_VERTICAL);
        mh.addView(chip(t(S_MOVIES), 0));
        mh.addView(chip(t(S_SERIES), 1));
        moviesLabel = new TextView(this);
        moviesLabel.setTextColor(0xCCFFFFFF);
        moviesLabel.setTextSize(13);
        moviesLabel.setSingleLine(true);
        moviesLabel.setEllipsize(android.text.TextUtils.TruncateAt.END);
        moviesLabel.setPadding(dp(8), 0, 0, 0);
        mh.addView(moviesLabel, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        root.addView(mh);
        updateChips();
        moviesLabel.setText("");

        // area dos filmes: posteres a esquerda, painel de detalhes a direita
        LinearLayout area = new LinearLayout(this);
        area.setOrientation(LinearLayout.HORIZONTAL);
        area.setClipChildren(true); // impede os posteres de serem desenhados por baixo do painel
        LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        mlp.bottomMargin = dp(8);
        root.addView(area, mlp);

        HorizontalScrollView mhs = new HorizontalScrollView(this);
        mhs.setHorizontalScrollBarEnabled(false);
        mhs.setClipChildren(false);
        mhs.setClipToPadding(false);
        moviesRow = new LinearLayout(this);
        moviesRow.setOrientation(LinearLayout.HORIZONTAL);
        moviesRow.setGravity(Gravity.CENTER_VERTICAL);
        moviesRow.setClipChildren(false);
        moviesRow.setPadding(dp(6), dp(10), dp(6), dp(10));
        mhs.addView(moviesRow);
        area.addView(mhs, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));

        area.addView(buildInfoPanel());
        loadMovies();

        // ---- prateleira de vidro
        LinearLayout shelf = new LinearLayout(this);
        shelf.setOrientation(LinearLayout.HORIZONTAL);
        shelf.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable sbg = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{0x38FFFFFF, 0x14FFFFFF});
        sbg.setCornerRadius(dp(34));
        sbg.setStroke(dp(1), 0x44FFFFFF);
        shelf.setBackground(sbg);
        shelf.setPadding(dp(14), dp(10), dp(14), dp(10));
        root.addView(shelf, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(108)));

        HorizontalScrollView hs = new HorizontalScrollView(this);
        hs.setHorizontalScrollBarEnabled(false);
        hs.setClipChildren(false);
        hs.setClipToPadding(false);
        LinearLayout tiles = new LinearLayout(this);
        shelfTiles = tiles;
        tiles.setOrientation(LinearLayout.HORIZONTAL);
        tiles.setGravity(Gravity.CENTER_VERTICAL);
        tiles.setClipChildren(false);
        hs.addView(tiles);
        shelf.addView(hs, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        View first = null;
        for (String p : loadFavs()) {
            final App a = find(apps, p);
            if (a == null) continue;
            View t = tile(a);
            tiles.addView(t);
            if (first == null) first = t;
        }
        // tile "+"
        View plus = plusTile();
        tiles.addView(plus);
        if (first == null) first = plus;

        first.requestFocus();
    }

    private TextView btnLabel;

    private View roundButton(View icon, final String label, View.OnClickListener click) {
        FrameLayout f = new FrameLayout(this);
        f.setFocusable(true);
        f.setClickable(true);
        f.setBackground(circle(false));
        f.setContentDescription(label);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(44), dp(44));
        lp.leftMargin = dp(12);
        f.setLayoutParams(lp);
        int sz = icon instanceof ImageView ? 24 : 22;
        f.addView(icon, new FrameLayout.LayoutParams(dp(sz), dp(sz), Gravity.CENTER));
        f.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            public void onFocusChange(View v, boolean fo) {
                v.setBackground(circle(fo));
                v.animate().scaleX(fo ? 1.15f : 1f).scaleY(fo ? 1.15f : 1f).setDuration(120).start();
                if (btnLabel != null) {
                    if (fo) btnLabel.setText(label);
                    else if (label.equals(btnLabel.getText().toString())) btnLabel.setText("");
                }
            }
        });
        f.setOnClickListener(click);
        return f;
    }

    private GradientDrawable circle(boolean focused) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(focused ? 0x55FFFFFF : 0x22FFFFFF);
        g.setStroke(dp(focused ? 2 : 1), focused ? 0xE6FFFFFF : 0x33FFFFFF);
        return g;
    }

    private GradientDrawable tileBg(boolean focused) {
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
            focused ? new int[]{0x66FFFFFF, 0x30FFFFFF} : new int[]{0x26FFFFFF, 0x10FFFFFF});
        g.setCornerRadius(dp(22));
        g.setStroke(dp(focused ? 2 : 1), focused ? 0xF2FFFFFF : 0x33FFFFFF);
        return g;
    }

    private View tile(final App a) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setGravity(Gravity.CENTER);
        c.setFocusable(true);
        c.setClickable(true);
        c.setLongClickable(true);
        c.setTag(a.pkg);
        c.setBackground(tileBg(false));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(80), dp(80));
        lp.setMargins(dp(6), dp(4), dp(6), dp(4));
        c.setLayoutParams(lp);

        ImageView iv = new ImageView(this);
        iv.setImageDrawable(a.icon);
        c.addView(iv, new LinearLayout.LayoutParams(dp(40), dp(40)));
        TextView tv = new TextView(this);
        tv.setText(a.label);
        tv.setTextColor(0xFFFFFFFF);
        tv.setTextSize(11);
        tv.setSingleLine(true);
        tv.setEllipsize(android.text.TextUtils.TruncateAt.END);
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(dp(4), dp(4), dp(4), 0);
        c.addView(tv);

        c.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            public void onFocusChange(View v, boolean f) {
                v.setBackground(tileBg(f));
                v.animate().scaleX(f ? 1.1f : 1f).scaleY(f ? 1.1f : 1f).setDuration(120).start();
            }
        });
        c.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { launch(a); }
        });
        c.setOnLongClickListener(new View.OnLongClickListener() {
            public boolean onLongClick(View v) { toggleFav(a.pkg, a.label); return true; }
        });
        return c;
    }

    private View plusTile() {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setGravity(Gravity.CENTER);
        c.setFocusable(true);
        c.setClickable(true);
        c.setBackground(tileBg(false));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(80), dp(80));
        lp.setMargins(dp(6), dp(4), dp(6), dp(4));
        c.setLayoutParams(lp);
        TextView p = new TextView(this);
        p.setText("+");
        p.setTextColor(0xFFFFFFFF);
        p.setTextSize(34);
        p.setGravity(Gravity.CENTER);
        c.addView(p);
        TextView tv = new TextView(this);
        tv.setText(t(S_ALL_APPS));
        tv.setTextColor(0xFFFFFFFF);
        tv.setTextSize(10);
        tv.setSingleLine(true);
        tv.setGravity(Gravity.CENTER);
        c.addView(tv);
        c.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            public void onFocusChange(View v, boolean f) {
                v.setBackground(tileBg(f));
                v.animate().scaleX(f ? 1.1f : 1f).scaleY(f ? 1.1f : 1f).setDuration(120).start();
            }
        });
        c.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { showAll = true; build(); }
        });
        return c;
    }

    // ===================== filmes em alta (feed publico da loja de filmes, sem chave) =====================
    private static final String[] TMDB_KIND = {"movie", "tv"};

    private static class Movie { String title, year, genres, overview; double rating; Bitmap poster; }

    // generos do TMDB (id -> nome em portugues), carregados uma vez por tipo
    private static final java.util.Map<Integer, String>[] genreNames = new java.util.Map[2];

    private java.util.Map<Integer, String> loadGenres(int t) {
        if (genreNames[t] != null) return genreNames[t];
        java.util.Map<Integer, String> m = new java.util.HashMap<Integer, String>();
        try {
            JSONArray g = new JSONObject(httpGet("https://api.themoviedb.org/3/genre/" + TMDB_KIND[t]
                + "/list?language=" + tmdbLang() + "&api_key=" + tmdbKey())).getJSONArray("genres");
            for (int i = 0; i < g.length(); i++)
                m.put(g.getJSONObject(i).getInt("id"), g.getJSONObject(i).getString("name"));
            genreNames[t] = m;
        } catch (Exception e) { }
        return m;
    }

    // ---- painel de detalhes (sinopse, generos, nota)
    private TextView infoTitle, infoMeta, infoGenres, infoOverview;
    private LinearLayout infoPanel;

    private View buildInfoPanel() {
        infoPanel = new LinearLayout(this);
        infoPanel.setOrientation(LinearLayout.VERTICAL);
        infoPanel.setPadding(dp(16), dp(12), dp(16), dp(12));
        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{0xFF262B3D, 0xFF181C2B});
        bg.setCornerRadius(dp(20));
        bg.setStroke(dp(1), 0x33FFFFFF);
        infoPanel.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(290), ViewGroup.LayoutParams.MATCH_PARENT);
        lp.setMargins(dp(10), dp(4), 0, dp(4));
        infoPanel.setLayoutParams(lp);

        infoTitle = new TextView(this);
        infoTitle.setTextColor(0xFFFFFFFF);
        infoTitle.setTextSize(17);
        infoTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        infoTitle.setMaxLines(2);
        infoTitle.setEllipsize(android.text.TextUtils.TruncateAt.END);
        infoPanel.addView(infoTitle);

        infoMeta = new TextView(this);
        infoMeta.setTextColor(0xFFFFD54A);
        infoMeta.setTextSize(13);
        infoMeta.setPadding(0, dp(4), 0, 0);
        infoPanel.addView(infoMeta);

        infoGenres = new TextView(this);
        infoGenres.setTextColor(0xCCFFFFFF);
        infoGenres.setTextSize(12);
        infoGenres.setSingleLine(true);
        infoGenres.setEllipsize(android.text.TextUtils.TruncateAt.END);
        infoGenres.setPadding(0, dp(2), 0, dp(6));
        infoPanel.addView(infoGenres);

        infoOverview = new TextView(this);
        infoOverview.setTextColor(0xB3FFFFFF);
        infoOverview.setTextSize(12);
        infoOverview.setLineSpacing(0, 1.1f);
        infoOverview.setEllipsize(android.text.TextUtils.TruncateAt.END);
        infoPanel.addView(infoOverview, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        // limita as linhas da sinopse ao espaco que sobrar no painel
        infoOverview.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            public void onLayoutChange(View v, int l, int t, int r, int b, int ol, int ot, int or, int ob) {
                int lh = infoOverview.getLineHeight();
                if (lh > 0) {
                    int n = Math.max(1, (b - t) / lh);
                    if (infoOverview.getMaxLines() != n) infoOverview.setMaxLines(n);
                }
            }
        });
        infoPanel.setVisibility(View.GONE);
        return infoPanel;
    }

    // esconde o painel quando a selecao sai dos posteres (os posteres voltam a ocupar a largura toda)
    private void hideInfoIfNotOnPoster() {
        if (infoPanel == null) return;
        View f = getCurrentFocus();
        if (f == null || f.getParent() != moviesRow) infoPanel.setVisibility(View.GONE);
    }

    private void showInfo(Movie m) {
        if (infoPanel == null || m == null) return;
        infoTitle.setText(m.title);
        String meta = m.year;
        if (m.rating > 0) meta += (meta.length() > 0 ? "   " : "")
            + "★ " + String.format(java.util.Locale.US, "%.1f", m.rating) + " TMDB";
        infoMeta.setText(meta);
        infoGenres.setText(m.genres);
        infoOverview.setText(m.overview.length() > 0 ? m.overview : t(S_NO_OVERVIEW));
        infoPanel.setVisibility(View.VISIBLE);
    }

    private static final List<Movie>[] cache = new List[2];
    private static final long[] cacheAt = new long[2];
    private static final boolean[] fetching = new boolean[2];
    private static String cacheLang = "";
    private static int tab = 0;
    private LinearLayout moviesRow;
    private TextView moviesLabel;
    private TextView[] chips = new TextView[2];

    private void selectTab(int i) {
        tab = i;
        updateChips();
        loadMovies();
    }

    private void updateChips() {
        for (int i = 0; i < 2; i++) {
            if (chips[i] == null) continue;
            GradientDrawable g = new GradientDrawable();
            g.setCornerRadius(dp(16));
            g.setColor(i == tab ? 0x44FFFFFF : 0x00000000);
            g.setStroke(dp(1), chips[i].isFocused() ? 0xF2FFFFFF : 0x00000000);
            chips[i].setBackground(g);
            chips[i].setTextColor(i == tab ? 0xFFFFFFFF : 0x99FFFFFF);
        }
    }

    private TextView chip(String text, final int idx) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(13);
        t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        t.setPadding(dp(12), dp(4), dp(12), dp(4));
        t.setFocusable(true);
        t.setClickable(true);
        chips[idx] = t;
        t.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            public void onFocusChange(View v, boolean f) {
                if (f && tab != idx) selectTab(idx); else updateChips();
            }
        });
        t.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { selectTab(idx); }
        });
        return t;
    }

    private void loadMovies() {
        // idioma do sistema mudou: busca de novo titulos, sinopses e generos no idioma novo
        final String lg = tmdbLang();
        if (!lg.equals(cacheLang)) {
            cacheLang = lg;
            cache[0] = null; cache[1] = null; genreNames[0] = null; genreNames[1] = null;
        }
        final int t = tab;
        boolean fresh = cache[t] != null && System.currentTimeMillis() - cacheAt[t] < 3 * 3600 * 1000L;
        if (fresh || fetching[t] || tmdbKey().length() == 0) { fillMovies(); return; }
        fetching[t] = true;
        fillMovies(); // mostra "Carregando..." enquanto busca
        new Thread(new Runnable() {
            public void run() {
                List<Movie> out = new ArrayList<Movie>();
                try {
                    java.util.Map<Integer, String> gn = loadGenres(t);
                    String url = "https://api.themoviedb.org/3/trending/" + TMDB_KIND[t]
                        + "/week?language=" + lg + "&api_key=" + tmdbKey();
                    JSONArray en = new JSONObject(httpGet(url)).getJSONArray("results");
                    for (int i = 0; i < en.length() && out.size() < 12; i++) {
                        JSONObject e = en.getJSONObject(i);
                        String pp = e.optString("poster_path", "");
                        if (pp.length() < 2 || pp.equals("null")) continue;
                        Movie m = new Movie();
                        m.title = e.has("title") ? e.getString("title") : e.optString("name", "");
                        String dt = e.has("release_date") ? e.optString("release_date", "")
                            : e.optString("first_air_date", "");
                        m.year = dt.length() >= 4 ? dt.substring(0, 4) : "";
                        m.rating = e.optDouble("vote_average", 0);
                        m.overview = e.optString("overview", "").trim();
                        StringBuilder gs = new StringBuilder();
                        JSONArray gi = e.optJSONArray("genre_ids");
                        if (gi != null) for (int j = 0; j < gi.length() && j < 3; j++) {
                            String nm = gn.get(gi.optInt(j));
                            if (nm == null) continue;
                            if (gs.length() > 0) gs.append("  \u00b7  ");
                            gs.append(nm);
                        }
                        m.genres = gs.toString();
                        m.poster = httpBitmap("https://image.tmdb.org/t/p/w342" + pp);
                        if (m.poster != null) out.add(m);
                    }
                } catch (Exception ex) { }
                if (!out.isEmpty() && lg.equals(cacheLang)) { cache[t] = out; cacheAt[t] = System.currentTimeMillis(); }
                fetching[t] = false;
                runOnUiThread(new Runnable() {
                    public void run() { if (t == tab) fillMovies(); }
                });
            }
        }).start();
    }

    private String httpGet(String u) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(u).openConnection();
        c.setConnectTimeout(10000);
        c.setReadTimeout(10000);
        InputStream in = c.getInputStream();
        ByteArrayOutputStream bo = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int n;
        while ((n = in.read(buf)) > 0) bo.write(buf, 0, n);
        in.close();
        return bo.toString("UTF-8");
    }

    private Bitmap httpBitmap(String u) {
        try {
            HttpURLConnection c = (HttpURLConnection) new URL(u).openConnection();
            c.setConnectTimeout(10000);
            c.setReadTimeout(10000);
            InputStream in = c.getInputStream();
            Bitmap b = BitmapFactory.decodeStream(in);
            in.close();
            return b;
        } catch (Exception e) { return null; }
    }

    private void fillMovies() {
        if (moviesRow == null || showAll || showFiles) return;
        moviesRow.removeAllViews();
        if (cache[tab] == null) {
            TextView msg = new TextView(this);
            if (tmdbKey().length() == 0) msg.setText(t(S_NO_KEY));
            else msg.setText(t(fetching[tab] ? S_LOADING : S_OFFLINE));
            msg.setTextColor(0x99FFFFFF);
            msg.setTextSize(14);
            msg.setPadding(dp(8), 0, 0, 0);
            moviesRow.addView(msg);
            if (infoPanel != null) infoPanel.setVisibility(View.GONE);
            return;
        }
        for (final Movie m : cache[tab]) moviesRow.addView(posterCard(m));
        hideInfoIfNotOnPoster();
    }

    private View posterCard(final Movie m) {
        FrameLayout f = new FrameLayout(this);
        f.setFocusable(true);
        f.setClickable(true);
        f.setPadding(dp(3), dp(3), dp(3), dp(3));
        f.setBackground(posterFrame(false));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(108), ViewGroup.LayoutParams.MATCH_PARENT);
        lp.setMargins(dp(4), dp(4), dp(8), dp(4));
        f.setLayoutParams(lp);
        ImageView iv = new ImageView(this);
        iv.setImageBitmap(m.poster);
        iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
        iv.setClipToOutline(true);
        iv.setOutlineProvider(new ViewOutlineProvider() {
            public void getOutline(View v, Outline o) {
                o.setRoundRect(0, 0, v.getWidth(), v.getHeight(), dp(12));
            }
        });
        f.addView(iv, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        f.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            public void onFocusChange(View v, boolean fo) {
                v.setBackground(posterFrame(fo));
                v.animate().scaleX(fo ? 1.08f : 1f).scaleY(fo ? 1.08f : 1f).setDuration(120).start();
                if (fo) {
                    boolean wasHidden = infoPanel != null && infoPanel.getVisibility() != View.VISIBLE;
                    showInfo(m);
                    if (wasHidden) {
                        // o painel abriu e a fileira encolheu: garante que o poster focado continua visivel
                        final View pv = v;
                        pv.post(new Runnable() {
                            public void run() {
                                pv.requestRectangleOnScreen(new android.graphics.Rect(
                                    -dp(8), 0, pv.getWidth() + dp(8), pv.getHeight()), true);
                            }
                        });
                    }
                } else {
                    v.post(new Runnable() { public void run() { hideInfoIfNotOnPoster(); } });
                }
            }
        });
        f.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                try {
                    Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(
                        "https://www.google.com/search?q=" + URLEncoder.encode(t(S_WATCH) + m.title, "UTF-8")));
                    i.setPackage("com.android.chrome");
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(i);
                } catch (Exception e) { }
            }
        });
        return f;
    }

    private GradientDrawable posterFrame(boolean focused) {
        GradientDrawable g = new GradientDrawable();
        g.setCornerRadius(dp(15));
        g.setColor(focused ? 0x33FFFFFF : 0x00000000);
        g.setStroke(dp(focused ? 2 : 0), 0xF2FFFFFF);
        return g;
    }

    // Icone de grade 3x3 desenhado a mao
    private static class GridIcon extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        GridIcon(Context c) { super(c); p.setColor(0xFFFFFFFF); }
        @Override protected void onDraw(Canvas cv) {
            float w = getWidth(), h = getHeight();
            float s = w / 5f, g = (w - 3 * s) / 2f;
            for (int i = 0; i < 3; i++)
                for (int j = 0; j < 3; j++)
                    cv.drawRoundRect(new RectF(i * (s + g), j * (s + g), i * (s + g) + s, j * (s + g) + s),
                        s / 4f, s / 4f, p);
        }
    }

    // ===================== HDMI e idioma =====================
    // Caminho para a entrada HDMI, do mais especifico ao mais generico:
    // 1. seletor de fonte da Allwinner (HY300, HY320, L018 com H713 ou H726);
    // 2. entrada HDMI registrada no Android (TvInputManager), aberta pelo app de TV
    //    (caminho comum em aparelhos Amlogic / Google TV, como os modelos NTV);
    // 3. painel de entradas do Android TV, se existir.
    // Devolve null se nenhum caminho existir; o botao entao nao aparece.
    private Intent sourceIntent() {
        Intent i = new Intent(Intent.ACTION_MAIN);
        i.setClassName(SOURCE_PKG, SOURCE_CLS);
        if (canStart(i)) return i;

        try {
            android.media.tv.TvInputManager tim =
                (android.media.tv.TvInputManager) getSystemService(Context.TV_INPUT_SERVICE);
            if (tim != null) {
                android.media.tv.TvInputInfo first = null, connected = null;
                for (android.media.tv.TvInputInfo info : tim.getTvInputList()) {
                    if (info.getType() != android.media.tv.TvInputInfo.TYPE_HDMI) continue;
                    if (info.getParentId() != null) continue; // so a porta, nao o aparelho ligado nela
                    if (first == null) first = info;
                    if (connected == null && tim.getInputState(info.getId())
                            == android.media.tv.TvInputManager.INPUT_STATE_CONNECTED) connected = info;
                }
                android.media.tv.TvInputInfo pick = connected != null ? connected : first;
                if (pick != null) {
                    Intent v = new Intent(Intent.ACTION_VIEW,
                        android.media.tv.TvContract.buildChannelUriForPassthroughInput(pick.getId()));
                    if (canStart(v)) return v;
                }
            }
        } catch (Exception e) { }

        Intent panel = new Intent("com.android.tv.action.VIEW_INPUTS");
        if (canStart(panel)) return panel;
        return null;
    }

    private boolean canStart(Intent i) {
        return i != null && getPackageManager().resolveActivity(i, 0) != null;
    }

    private boolean tryStart(Intent i) {
        try {
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
            return true;
        } catch (Exception e) { return false; }
    }

    // Abre a entrada HDMI. No HY300 e o seletor de fonte do fabricante (HDMI1, HDMI2, HDMI3, CVBS);
    // nele o pedido padrao do Android (TvContract passthrough) nao funciona, por isso vem primeiro.
    private void openHdmi() {
        Intent i = sourceIntent();
        if (i == null || !tryStart(i))
            Toast.makeText(this, t(S_NO_SOURCE), Toast.LENGTH_SHORT).show();
    }

    // Tela de idioma do Android TV (painel escuro); se nao existir, a do fabricante.
    private void openLanguage() {
        if (tryStart(new Intent(android.provider.Settings.ACTION_LOCALE_SETTINGS))) return;
        if (tryStart(new Intent("action.htcsettings.language"))) return;
        tryStart(new Intent(android.provider.Settings.ACTION_SETTINGS));
    }

    // Icone de conector HDMI desenhado a mao
    private static class HdmiIcon extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        HdmiIcon(Context c) { super(c); p.setColor(0xFFFFFFFF); }
        @Override protected void onDraw(Canvas cv) {
            float w = getWidth(), h = getHeight();
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(w / 11f);
            p.setStrokeJoin(Paint.Join.ROUND);
            android.graphics.Path s = new android.graphics.Path();
            s.moveTo(w * 0.06f, h * 0.30f);
            s.lineTo(w * 0.94f, h * 0.30f);
            s.lineTo(w * 0.94f, h * 0.52f);
            s.lineTo(w * 0.78f, h * 0.72f);
            s.lineTo(w * 0.22f, h * 0.72f);
            s.lineTo(w * 0.06f, h * 0.52f);
            s.close();
            cv.drawPath(s, p);
            // contatos
            p.setStyle(Paint.Style.FILL);
            cv.drawRoundRect(new RectF(w * 0.26f, h * 0.44f, w * 0.74f, h * 0.54f), w * 0.04f, w * 0.04f, p);
        }
    }

    // Icone de globo (idioma) desenhado a mao
    private static class GlobeIcon extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        GlobeIcon(Context c) { super(c); p.setColor(0xFFFFFFFF); p.setStyle(Paint.Style.STROKE); }
        @Override protected void onDraw(Canvas cv) {
            float w = getWidth(), h = getHeight();
            float sw = w / 13f;
            p.setStrokeWidth(sw);
            RectF all = new RectF(sw, sw, w - sw, h - sw);
            cv.drawOval(all, p);
            cv.drawOval(new RectF(w * 0.32f, sw, w * 0.68f, h - sw), p);
            cv.drawLine(sw, h / 2f, w - sw, h / 2f, p);
            cv.drawLine(w * 0.16f, h * 0.28f, w * 0.84f, h * 0.28f, p);
            cv.drawLine(w * 0.16f, h * 0.72f, w * 0.84f, h * 0.72f, p);
        }
    }

    // ===================== ARQUIVOS (armazenamento interno e pendrives) =====================
    private boolean showFiles = false;
    private java.io.File cwd = null;    // null = lista de unidades
    private String focusName = null;    // pasta de onde voltamos, para manter a selecao nela
    private static final int MAX_FILES = 400;
    private static final int REQ_STORAGE = 7;

    private static final int K_FOLDER = 0, K_VIDEO = 1, K_AUDIO = 2, K_IMAGE = 3, K_APK = 4,
        K_FILE = 5, K_DRIVE = 6, K_USB = 7;

    private static class Vol { String name; java.io.File dir; boolean usb; }

    private void openFiles() {
        showFiles = true;
        cwd = null;
        if (!hasStoragePerm()) askStoragePerm();
        build();
    }

    private boolean hasStoragePerm() {
        return checkSelfPermission(android.Manifest.permission.READ_EXTERNAL_STORAGE)
            == PackageManager.PERMISSION_GRANTED;
    }

    private void askStoragePerm() {
        requestPermissions(new String[]{android.Manifest.permission.READ_EXTERNAL_STORAGE}, REQ_STORAGE);
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] perms, int[] res) {
        if (code == REQ_STORAGE && showFiles) build();
    }

    // pendrive conectado ou removido: avisa e atualiza a tela de arquivos
    private final android.content.BroadcastReceiver mediaReceiver = new android.content.BroadcastReceiver() {
        public void onReceive(Context c, Intent i) {
            boolean on = Intent.ACTION_MEDIA_MOUNTED.equals(i.getAction());
            if (on) Toast.makeText(c, t(S_USB_ON), Toast.LENGTH_SHORT).show();
            if (!showFiles) return;
            if (!on && cwd != null && i.getData() != null && i.getData().getPath() != null
                    && cwd.getAbsolutePath().startsWith(i.getData().getPath())) cwd = null;
            build();
        }
    };

    private void registerMediaReceiver() {
        android.content.IntentFilter f = new android.content.IntentFilter();
        f.addAction(Intent.ACTION_MEDIA_MOUNTED);
        f.addAction(Intent.ACTION_MEDIA_UNMOUNTED);
        f.addAction(Intent.ACTION_MEDIA_REMOVED);
        f.addAction(Intent.ACTION_MEDIA_BAD_REMOVAL);
        f.addDataScheme("file");
        try { registerReceiver(mediaReceiver, f); } catch (Exception e) { }
    }

    private List<Vol> volumes() {
        List<Vol> out = new ArrayList<Vol>();
        try {
            android.os.storage.StorageManager sm =
                (android.os.storage.StorageManager) getSystemService(STORAGE_SERVICE);
            for (android.os.storage.StorageVolume v : sm.getStorageVolumes()) {
                String st = v.getState();
                if (!android.os.Environment.MEDIA_MOUNTED.equals(st)
                        && !android.os.Environment.MEDIA_MOUNTED_READ_ONLY.equals(st)) continue;
                java.io.File dir = volDir(v);
                if (dir == null) continue;
                Vol x = new Vol();
                x.usb = v.isRemovable();
                x.name = v.isPrimary() ? t(S_INTERNAL) : v.getDescription(this);
                x.dir = dir;
                out.add(x);
            }
        } catch (Exception e) { }
        if (out.isEmpty()) {
            Vol x = new Vol();
            x.name = t(S_INTERNAL);
            x.dir = android.os.Environment.getExternalStorageDirectory();
            out.add(x);
        }
        return out;
    }

    private static java.io.File volDir(android.os.storage.StorageVolume v) {
        if (android.os.Build.VERSION.SDK_INT >= 30) return v.getDirectory();
        try { return (java.io.File) v.getClass().getMethod("getPathFile").invoke(v); }
        catch (Exception e) { return null; }
    }

    private boolean isVolumeRoot(java.io.File d) { return volumeName(d) != null; }

    // nome da unidade se d for a raiz dela (ex.: "Armazenamento interno"), senao null
    private String volumeName(java.io.File d) {
        for (Vol v : volumes()) if (v.dir.getAbsolutePath().equals(d.getAbsolutePath())) return v.name;
        return null;
    }

    private static int kindOf(String name) {
        int dot = name.lastIndexOf('.');
        String e = dot >= 0 ? name.substring(dot + 1).toLowerCase(java.util.Locale.ROOT) : "";
        if (",mp4,mkv,avi,mov,wmv,flv,webm,m4v,ts,3gp,mpg,mpeg,vob,".contains("," + e + ",")) return K_VIDEO;
        if (",mp3,flac,wav,aac,ogg,m4a,wma,opus,".contains("," + e + ",")) return K_AUDIO;
        if (",jpg,jpeg,png,gif,bmp,webp,heic,".contains("," + e + ",")) return K_IMAGE;
        if (e.equals("apk")) return K_APK;
        return K_FILE;
    }

    private void openFile(java.io.File f) {
        Intent i = new Intent(Intent.ACTION_VIEW);
        i.setDataAndType(FilesProvider.uriFor(f), FilesProvider.mimeOf(f.getName()));
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
        try { startActivity(i); }
        catch (Exception e) { Toast.makeText(this, t(S_NO_APP), Toast.LENGTH_SHORT).show(); }
    }

    private void buildFiles(LinearLayout root) {
        root.setPadding(dp(40), dp(16), dp(40), dp(8));

        TextView title = new TextView(this);
        String vn = cwd == null ? null : volumeName(cwd);
        title.setText(cwd == null ? t(S_FILES) : vn != null ? vn : cwd.getName());
        title.setTextColor(0xFFFFFFFF);
        title.setTextSize(24);
        title.setSingleLine(true);
        title.setEllipsize(android.text.TextUtils.TruncateAt.MIDDLE);
        title.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
        root.addView(title);
        if (cwd != null) {
            TextView path = new TextView(this);
            path.setText(cwd.getAbsolutePath());
            path.setTextColor(0x80FFFFFF);
            path.setTextSize(12);
            path.setSingleLine(true);
            path.setEllipsize(android.text.TextUtils.TruncateAt.START);
            root.addView(path);
        }

        ScrollView sv = new ScrollView(this);
        sv.setVerticalScrollBarEnabled(false);
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        // folga nas bordas: a linha focada cresce um pouco e nao pode ser cortada
        list.setPadding(dp(14), dp(6), dp(14), dp(4));
        sv.addView(list);
        root.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        TextView hint = new TextView(this);
        hint.setText(t(S_FILES_HINT));
        hint.setTextColor(0x99FFFFFF);
        hint.setTextSize(12);
        hint.setPadding(dp(4), dp(6), 0, 0);
        root.addView(hint);

        if (!hasStoragePerm()) {
            fileRow(list, K_FOLDER, t(S_NEED_PERM), "", new View.OnClickListener() {
                public void onClick(View v) { askStoragePerm(); }
            }).requestFocus();
            return;
        }

        View first = null, toFocus = null;
        if (cwd == null) {
            // dois lados: memoria interna a esquerda, pendrive(s) a direita
            LinearLayout cols = new LinearLayout(this);
            cols.setOrientation(LinearLayout.HORIZONTAL);
            cols.setClipChildren(false); // o cartao focado cresce um pouco: nao cortar a borda
            list.setClipChildren(false);
            list.addView(cols, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            LinearLayout left = new LinearLayout(this), right = new LinearLayout(this);
            left.setOrientation(LinearLayout.VERTICAL);
            right.setOrientation(LinearLayout.VERTICAL);
            left.setClipChildren(false);
            right.setClipChildren(false);
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            clp.setMargins(dp(6), dp(6), dp(6), dp(6));
            cols.addView(left, clp);
            cols.addView(right, new LinearLayout.LayoutParams(clp));
            boolean anyUsb = false;
            for (final Vol v : volumes()) {
                anyUsb |= v.usb;
                View c = volumeCard(v.usb ? right : left, v);
                if (first == null) first = c;
                if (focusName != null && v.dir.getName().equals(focusName)) toFocus = c;
            }
            if (!anyUsb) volumeCard(right, null);
        } else {
            java.io.File[] fs = cwd.listFiles();
            if (fs == null) note(list, t(S_NO_READ));
            List<java.io.File> items = new ArrayList<java.io.File>();
            if (fs != null) for (java.io.File f : fs) if (!f.getName().startsWith(".")) items.add(f);
            final Collator col = Collator.getInstance();
            Collections.sort(items, new Comparator<java.io.File>() {
                public int compare(java.io.File a, java.io.File b) {
                    if (a.isDirectory() != b.isDirectory()) return a.isDirectory() ? -1 : 1;
                    return col.compare(a.getName(), b.getName());
                }
            });
            if (fs != null && items.isEmpty()) note(list, t(S_EMPTY));
            java.text.DateFormat df = android.text.format.DateFormat.getDateFormat(this);
            for (int n = 0; n < items.size() && n < MAX_FILES; n++) {
                final java.io.File f = items.get(n);
                boolean dir = f.isDirectory();
                String sub = df.format(new java.util.Date(f.lastModified()));
                if (!dir) sub = android.text.format.Formatter.formatShortFileSize(this, f.length()) + "   " + sub;
                View r = fileRow(list, dir ? K_FOLDER : kindOf(f.getName()), f.getName(), sub,
                    new View.OnClickListener() {
                        public void onClick(View x) {
                            if (f.isDirectory()) { cwd = f; build(); } else openFile(f);
                        }
                    });
                if (first == null) first = r;
                if (f.getName().equals(focusName)) toFocus = r;
            }
            if (items.size() > MAX_FILES) note(list, String.format(t(S_MORE), items.size() - MAX_FILES));
        }
        if (toFocus != null) toFocus.requestFocus(); else if (first != null) first.requestFocus();
        focusName = null;
    }

    // cartao de uma unidade: icone, nome, barra de espaco usado e espaco livre.
    // v == null: cartao apagado "Nenhum pendrive conectado" (nao recebe foco).
    private View volumeCard(LinearLayout col, final Vol v) {
        boolean usb = v == null || v.usb;
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(dp(18), dp(16), dp(18), dp(16));
        c.setBackground(glass(false));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(150));
        lp.setMargins(0, 0, 0, dp(12));

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        c.addView(head);
        head.addView(new TypeIcon(this, usb ? K_USB : K_DRIVE, false), new LinearLayout.LayoutParams(dp(40), dp(40)));
        LinearLayout names = new LinearLayout(this);
        names.setOrientation(LinearLayout.VERTICAL);
        names.setPadding(dp(14), 0, 0, 0);
        head.addView(names, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView title = new TextView(this);
        title.setText(usb ? t(S_SEC_USB) : t(S_INTERNAL));
        title.setTextColor(0xFFFFFFFF);
        title.setTextSize(18);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        names.addView(title);
        TextView sub = new TextView(this);
        sub.setTextColor(0x99FFFFFF);
        sub.setTextSize(12);
        sub.setSingleLine(true);
        sub.setEllipsize(android.text.TextUtils.TruncateAt.END);
        names.addView(sub);
        c.addView(new View(this), new LinearLayout.LayoutParams(1, 0, 1f));

        if (v == null) {
            sub.setText(t(S_NO_USB));
            TextView hint = new TextView(this);
            hint.setText(t(S_USB_HINT));
            hint.setTextColor(0x80FFFFFF);
            hint.setTextSize(12);
            c.addView(hint);
            c.setAlpha(0.55f);
            col.addView(c, lp);
            return c;
        }

        if (usb) sub.setText(v.name); else sub.setVisibility(View.GONE);
        long total = v.dir.getTotalSpace(), free = v.dir.getUsableSpace();
        UsageBar bar = new UsageBar(this, total > 0 ? 1f - (float) free / total : 0f, usb ? 0xFF26C6DA : 0xFF4FC3F7);
        c.addView(bar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(8)));
        TextView space = new TextView(this);
        space.setText(String.format(t(S_FREE),
            android.text.format.Formatter.formatShortFileSize(this, free),
            android.text.format.Formatter.formatShortFileSize(this, total)));
        space.setTextColor(0xB3FFFFFF);
        space.setTextSize(12);
        space.setPadding(0, dp(6), 0, 0);
        c.addView(space);

        c.setFocusable(true);
        c.setClickable(true);
        c.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            public void onFocusChange(View x, boolean f) {
                x.setBackground(glass(f));
                x.animate().scaleX(f ? 1.03f : 1f).scaleY(f ? 1.03f : 1f).setDuration(120).start();
            }
        });
        c.setOnClickListener(new View.OnClickListener() {
            public void onClick(View x) { cwd = v.dir; build(); }
        });
        col.addView(c, lp);
        return c;
    }

    // barra arredondada de espaco usado
    private static class UsageBar extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float frac;
        private final int color;
        UsageBar(Context c, float frac, int color) {
            super(c);
            this.frac = Math.max(0f, Math.min(1f, frac));
            this.color = color;
        }
        @Override protected void onDraw(Canvas cv) {
            float w = getWidth(), h = getHeight(), r = h / 2f;
            p.setColor(0x33FFFFFF);
            cv.drawRoundRect(new RectF(0, 0, w, h), r, r, p);
            p.setColor(color);
            if (frac > 0) cv.drawRoundRect(new RectF(0, 0, Math.max(h, w * frac), h), r, r, p);
        }
    }

    private void note(LinearLayout list, String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(0x99FFFFFF);
        tv.setTextSize(13);
        tv.setPadding(dp(12), dp(10), dp(12), dp(6));
        list.addView(tv);
    }

    // linha de vidro: icone, nome e detalhe a direita (sem tag de pacote: segurar OK nao favorita)
    private View fileRow(LinearLayout list, int kind, String name, String sub, View.OnClickListener click) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.HORIZONTAL);
        c.setGravity(Gravity.CENTER_VERTICAL);
        c.setPadding(dp(12), dp(6), dp(14), dp(6));
        c.setFocusable(true);
        c.setClickable(true);
        c.setBackground(glass(false));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(48));
        lp.setMargins(dp(4), dp(3), dp(4), dp(3));
        c.addView(new TypeIcon(this, kind, false), new LinearLayout.LayoutParams(dp(30), dp(30)));
        TextView tv = new TextView(this);
        tv.setText(name);
        tv.setTextColor(0xFFFFFFFF);
        tv.setTextSize(14);
        tv.setSingleLine(true);
        tv.setEllipsize(android.text.TextUtils.TruncateAt.MIDDLE);
        tv.setPadding(dp(12), 0, dp(8), 0);
        c.addView(tv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView st = new TextView(this);
        st.setText(sub);
        st.setTextColor(0x99FFFFFF);
        st.setTextSize(12);
        st.setSingleLine(true);
        c.addView(st);
        c.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            public void onFocusChange(View v, boolean f) {
                v.setBackground(glass(f));
                v.animate().scaleX(f ? 1.02f : 1f).scaleY(f ? 1.02f : 1f).setDuration(120).start();
            }
        });
        c.setOnClickListener(click);
        list.addView(c, lp);
        return c;
    }

    // Icones dos arquivos desenhados a mao (pasta, video, musica, imagem, apk, arquivo, unidade, pendrive)
    private static class TypeIcon extends View {
        private static final int[] COLORS = {0xFFFFC857, 0xFFFF6B6B, 0xFFB388FF, 0xFF4FC3F7,
            0xFF7CDB8A, 0xFF90A4AE, 0xFF78909C, 0xFF26C6DA};
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int kind;
        private final boolean mono;
        TypeIcon(Context c, int kind, boolean mono) { super(c); this.kind = kind; this.mono = mono; }

        @Override protected void onDraw(Canvas cv) {
            float w = getWidth(), h = getHeight();
            int col = mono ? 0xFFFFFFFF : COLORS[kind];
            p.setStyle(Paint.Style.FILL);
            p.setColor(col);
            if (kind == K_FOLDER) {
                android.graphics.Path f = new android.graphics.Path();
                f.moveTo(w * 0.06f, h * 0.22f);
                f.lineTo(w * 0.40f, h * 0.22f);
                f.lineTo(w * 0.50f, h * 0.32f);
                f.lineTo(w * 0.94f, h * 0.32f);
                f.lineTo(w * 0.94f, h * 0.82f);
                f.lineTo(w * 0.06f, h * 0.82f);
                f.close();
                if (mono) {
                    p.setStyle(Paint.Style.STROKE);
                    p.setStrokeWidth(w / 11f);
                    p.setStrokeJoin(Paint.Join.ROUND);
                }
                cv.drawPath(f, p);
                return;
            }
            float r = w * 0.2f;
            cv.drawRoundRect(new RectF(w * 0.08f, h * 0.08f, w * 0.92f, h * 0.92f), r, r, p);
            p.setColor(0xFFFFFFFF);
            android.graphics.Path g = new android.graphics.Path();
            switch (kind) {
                case K_VIDEO:
                    g.moveTo(w * 0.40f, h * 0.30f); g.lineTo(w * 0.70f, h * 0.50f); g.lineTo(w * 0.40f, h * 0.70f); g.close();
                    cv.drawPath(g, p);
                    break;
                case K_AUDIO:
                    cv.drawCircle(w * 0.40f, h * 0.66f, w * 0.10f, p);
                    cv.drawRect(w * 0.46f, h * 0.26f, w * 0.53f, h * 0.66f, p);
                    cv.drawRect(w * 0.46f, h * 0.26f, w * 0.68f, h * 0.34f, p);
                    break;
                case K_IMAGE:
                    g.moveTo(w * 0.22f, h * 0.74f); g.lineTo(w * 0.42f, h * 0.44f); g.lineTo(w * 0.56f, h * 0.62f);
                    g.lineTo(w * 0.64f, h * 0.52f); g.lineTo(w * 0.78f, h * 0.74f); g.close();
                    cv.drawPath(g, p);
                    cv.drawCircle(w * 0.66f, h * 0.32f, w * 0.07f, p);
                    break;
                case K_APK:
                case K_USB:
                    p.setTextAlign(Paint.Align.CENTER);
                    p.setTypeface(Typeface.DEFAULT_BOLD);
                    p.setTextSize(w * 0.28f);
                    cv.drawText(kind == K_APK ? "APK" : "USB", w / 2f, h * 0.60f, p);
                    break;
                case K_DRIVE:
                    cv.drawRoundRect(new RectF(w * 0.24f, h * 0.36f, w * 0.76f, h * 0.64f), w * 0.05f, w * 0.05f, p);
                    p.setColor(col);
                    cv.drawCircle(w * 0.64f, h * 0.50f, w * 0.05f, p);
                    break;
                default:
                    for (int i = 0; i < 3; i++)
                        cv.drawRect(w * 0.28f, h * (0.32f + i * 0.14f), w * (i == 2 ? 0.56f : 0.72f), h * (0.38f + i * 0.14f), p);
            }
        }
    }

    // ===================== TODOS OS APPS (lista com estrelas) =====================
    private void buildAll(LinearLayout root, List<App> apps) {
        root.setPadding(dp(40), dp(16), dp(40), dp(8));
        List<String> favs = loadFavs();

        TextView title = new TextView(this);
        title.setText(t(S_ALL_APPS));
        title.setTextColor(0xFFFFFFFF);
        title.setTextSize(24);
        title.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
        root.addView(title);

        ScrollView sv = new ScrollView(this);
        sv.setVerticalScrollBarEnabled(false);
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        sv.addView(list);
        root.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        TextView hint = new TextView(this);
        hint.setText(t(S_HINT));
        hint.setTextColor(0x99FFFFFF);
        hint.setTextSize(12);
        hint.setPadding(dp(4), dp(6), 0, 0);
        root.addView(hint);

        View first = null, toFocus = null;
        for (App a : apps) {
            View v = row(a, favs.contains(a.pkg));
            list.addView(v);
            if (first == null) first = v;
            if (a.pkg.equals(focusPkg)) toFocus = v;
        }
        if (toFocus != null) toFocus.requestFocus(); else if (first != null) first.requestFocus();
        focusPkg = null;
    }

    private GradientDrawable glass(boolean focused) {
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
            focused ? new int[]{0x55FFFFFF, 0x26FFFFFF} : new int[]{0x22FFFFFF, 0x0CFFFFFF});
        g.setCornerRadius(dp(18));
        g.setStroke(dp(focused ? 2 : 1), focused ? 0xE6FFFFFF : 0x33FFFFFF);
        return g;
    }

    private View row(final App a, boolean isFav) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.HORIZONTAL);
        c.setGravity(Gravity.CENTER_VERTICAL);
        c.setPadding(dp(12), dp(6), dp(12), dp(6));
        c.setFocusable(true);
        c.setClickable(true);
        c.setLongClickable(true);
        c.setTag(a.pkg);
        c.setBackground(glass(false));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(48));
        lp.setMargins(dp(4), dp(3), dp(4), dp(3));
        c.setLayoutParams(lp);

        ImageView iv = new ImageView(this);
        iv.setImageDrawable(a.icon);
        c.addView(iv, new LinearLayout.LayoutParams(dp(32), dp(32)));
        TextView tv = new TextView(this);
        tv.setText(a.label);
        tv.setTextColor(0xFFFFFFFF);
        tv.setTextSize(14);
        tv.setSingleLine(true);
        tv.setEllipsize(android.text.TextUtils.TruncateAt.END);
        tv.setPadding(dp(12), 0, 0, 0);
        c.addView(tv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView st = new TextView(this);
        st.setText(isFav ? "★" : "☆");
        st.setTextColor(isFav ? 0xFFFFD54A : 0x66FFFFFF);
        st.setTextSize(18);
        c.addView(st);

        c.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            public void onFocusChange(View v, boolean f) {
                v.setBackground(glass(f));
                v.animate().scaleX(f ? 1.03f : 1f).scaleY(f ? 1.03f : 1f).setDuration(120).start();
            }
        });
        c.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { launch(a); }
        });
        c.setOnLongClickListener(new View.OnLongClickListener() {
            public boolean onLongClick(View v) { toggleFav(a.pkg, a.label); return true; }
        });
        return c;
    }

    // ===================== teclas =====================
    private boolean swallowUp = false;
    private LinearLayout shelfTiles;

    // seta para cima na prateleira: vai sempre para o primeiro poster visivel (e nao para as abas)
    private boolean focusFirstVisiblePoster() {
        if (showAll || showFiles || moviesRow == null) return false;
        android.graphics.Rect r = new android.graphics.Rect();
        for (int i = 0; i < moviesRow.getChildCount(); i++) {
            View c = moviesRow.getChildAt(i);
            if (c.isFocusable() && c.getLocalVisibleRect(r) && r.width() > c.getWidth() / 2) {
                return c.requestFocus();
            }
        }
        return false;
    }

    // OK segurado: o controle envia repeticoes da tecla (repeatCount >= 1).
    @Override
    public boolean dispatchKeyEvent(KeyEvent e) {
        int k = e.getKeyCode();
        if (k == KeyEvent.KEYCODE_DPAD_UP && e.getAction() == KeyEvent.ACTION_DOWN) {
            View f = getCurrentFocus();
            if (f != null && shelfTiles != null && f.getParent() == shelfTiles && focusFirstVisiblePoster())
                return true;
            // de um poster, sobe para a aba ATUAL (sem trocar de Filmes para Series sem querer)
            if (f != null && moviesRow != null && f.getParent() == moviesRow && chips[tab] != null) {
                chips[tab].requestFocus();
                return true;
            }
        }
        if (k == KeyEvent.KEYCODE_DPAD_DOWN && e.getAction() == KeyEvent.ACTION_DOWN) {
            View f = getCurrentFocus();
            if (f != null && (f == chips[0] || f == chips[1]) && focusFirstVisiblePoster()) return true;
            // de um poster, desce sempre para o primeiro app da prateleira
            if (f != null && moviesRow != null && f.getParent() == moviesRow
                    && shelfTiles != null && shelfTiles.getChildCount() > 0) {
                shelfTiles.getChildAt(0).requestFocus();
                return true;
            }
        }
        boolean ok = k == KeyEvent.KEYCODE_DPAD_CENTER || k == KeyEvent.KEYCODE_ENTER
            || k == KeyEvent.KEYCODE_NUMPAD_ENTER;
        if (ok) {
            if (e.getAction() == KeyEvent.ACTION_DOWN && e.getRepeatCount() >= 1) {
                if (!swallowUp) {
                    swallowUp = true;
                    View f = getCurrentFocus();
                    if (f != null && f.getTag() instanceof String) {
                        String pkg = (String) f.getTag();
                        try {
                            String label = getPackageManager().getApplicationLabel(
                                getPackageManager().getApplicationInfo(pkg, 0)).toString();
                            toggleFav(pkg, label);
                        } catch (Exception ex) { }
                    }
                }
                return true;
            }
            if (e.getAction() == KeyEvent.ACTION_UP && swallowUp) {
                swallowUp = false;
                return true;
            }
        }
        return super.dispatchKeyEvent(e);
    }

    @Override
    public void onBackPressed() {
        if (showFiles) {
            if (cwd == null) { showFiles = false; build(); return; }
            focusName = cwd.getName();
            cwd = isVolumeRoot(cwd) ? null : cwd.getParentFile();
            build();
            return;
        }
        if (showAll) { showAll = false; build(); }
    }
}
