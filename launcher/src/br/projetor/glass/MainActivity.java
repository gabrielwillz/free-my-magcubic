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
        build();
    }

    @Override
    protected void onNewIntent(Intent i) {
        super.onNewIntent(i);
        readKeyFromIntent(i);
        showAll = false;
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
        Toast.makeText(this, k == null || k.trim().length() == 0 ? "Chave do TMDB removida"
            : "Chave do TMDB salva", Toast.LENGTH_SHORT).show();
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
        Toast.makeText(this, label + (now ? " adicionado aos favoritos" : " removido dos favoritos"),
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
        if (showAll) buildAll(root, apps); else buildHome(root, apps);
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
        date.setFormat24Hour("EEEE, d 'de' MMMM");
        date.setFormat12Hour("EEEE, d 'de' MMMM");
        date.setTextColor(0xB3FFFFFF);
        date.setTextSize(15);
        clockBox.addView(date);

        LinearLayout btns = new LinearLayout(this);
        btns.setOrientation(LinearLayout.HORIZONTAL);
        top.addView(btns, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        for (String p : TOP_BTNS) {
            final App a = find(apps, p);
            if (a == null) continue;
            btns.addView(roundButton(a.icon, null, new View.OnClickListener() {
                public void onClick(View v) { launch(a); }
            }));
        }
        btns.addView(roundButton(null, "grid", new View.OnClickListener() {
            public void onClick(View v) { showAll = true; build(); }
        }));

        // ---- filmes em alta (posters)
        LinearLayout mh = new LinearLayout(this);
        mh.setOrientation(LinearLayout.HORIZONTAL);
        mh.setGravity(Gravity.CENTER_VERTICAL);
        mh.addView(chip("Filmes em alta", 0));
        mh.addView(chip("Séries em alta", 1));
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

    private View roundButton(Drawable icon, String kind, View.OnClickListener click) {
        FrameLayout f = new FrameLayout(this);
        f.setFocusable(true);
        f.setClickable(true);
        f.setBackground(circle(false));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(44), dp(44));
        lp.leftMargin = dp(12);
        f.setLayoutParams(lp);
        if (icon != null) {
            ImageView iv = new ImageView(this);
            iv.setImageDrawable(icon);
            FrameLayout.LayoutParams ilp = new FrameLayout.LayoutParams(dp(24), dp(24), Gravity.CENTER);
            f.addView(iv, ilp);
        } else {
            f.addView(new GridIcon(this), new FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER));
        }
        f.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            public void onFocusChange(View v, boolean fo) {
                v.setBackground(circle(fo));
                v.animate().scaleX(fo ? 1.15f : 1f).scaleY(fo ? 1.15f : 1f).setDuration(120).start();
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
        tv.setText("Todos os apps");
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
    private static final String[] MOVIES_TITLES = {"Filmes em alta", "S\u00E9ries em alta"};
    private static final String[] TMDB_KIND = {"movie", "tv"};

    private static class Movie { String title, year, genres, overview; double rating; Bitmap poster; }

    // generos do TMDB (id -> nome em portugues), carregados uma vez por tipo
    private static final java.util.Map<Integer, String>[] genreNames = new java.util.Map[2];

    private java.util.Map<Integer, String> loadGenres(int t) {
        if (genreNames[t] != null) return genreNames[t];
        java.util.Map<Integer, String> m = new java.util.HashMap<Integer, String>();
        try {
            JSONArray g = new JSONObject(httpGet("https://api.themoviedb.org/3/genre/" + TMDB_KIND[t]
                + "/list?language=pt-BR&api_key=" + tmdbKey())).getJSONArray("genres");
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
        infoOverview.setText(m.overview.length() > 0 ? m.overview : "Sinopse indisponível em português.");
        infoPanel.setVisibility(View.VISIBLE);
    }

    private static final List<Movie>[] cache = new List[2];
    private static final long[] cacheAt = new long[2];
    private static final boolean[] fetching = new boolean[2];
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
                        + "/week?language=pt-BR&api_key=" + tmdbKey();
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
                if (!out.isEmpty()) { cache[t] = out; cacheAt[t] = System.currentTimeMillis(); }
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
        if (moviesRow == null || showAll) return;
        moviesRow.removeAllViews();
        if (cache[tab] == null) {
            TextView t = new TextView(this);
            if (tmdbKey().length() == 0)
                t.setText("Recomenda\u00E7\u00F5es desligadas: falta a chave do TMDB (veja o README do projeto).");
            else
            t.setText(fetching[tab] ? "Carregando recomenda\u00E7\u00F5es..." : "Sem conex\u00E3o para carregar recomenda\u00E7\u00F5es");
            t.setTextColor(0x99FFFFFF);
            t.setTextSize(14);
            t.setPadding(dp(8), 0, 0, 0);
            moviesRow.addView(t);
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
                        "https://www.google.com/search?q=" + URLEncoder.encode("assistir " + m.title, "UTF-8")));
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

    // ===================== TODOS OS APPS (lista com estrelas) =====================
    private void buildAll(LinearLayout root, List<App> apps) {
        root.setPadding(dp(40), dp(16), dp(40), dp(8));
        List<String> favs = loadFavs();

        TextView title = new TextView(this);
        title.setText("Todos os apps");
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
        hint.setText("Segure OK para favoritar / desfavoritar  ·  Voltar para a home");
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
        if (showAll || moviesRow == null) return false;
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
        if (showAll) { showAll = false; build(); }
    }
}
