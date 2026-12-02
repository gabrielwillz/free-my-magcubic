package br.projetor.glass;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import android.webkit.MimeTypeMap;

import java.io.File;
import java.io.FileNotFoundException;

// Entrega arquivos da tela "Arquivos" para outros apps (player, galeria, instalador),
// somente leitura. Nao e exportado: cada app so le o arquivo que recebeu com permissao.
public class FilesProvider extends ContentProvider {

    static final String AUTH = "br.projetor.glass.files";

    static Uri uriFor(File f) {
        return new Uri.Builder().scheme("content").authority(AUTH)
            .encodedPath(Uri.encode(f.getAbsolutePath(), "/")).build();
    }

    static String mimeOf(String name) {
        int dot = name.lastIndexOf('.');
        String ext = dot >= 0 ? name.substring(dot + 1).toLowerCase(java.util.Locale.ROOT) : "";
        String m = MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext);
        if (m == null && ext.equals("mkv")) m = "video/x-matroska";
        if (m == null && ext.equals("ts")) m = "video/mp2t";
        return m != null ? m : "application/octet-stream";
    }

    // so arquivos dos armazenamentos (interno e pendrives), sem ".." no caminho
    private File fileFor(Uri u) throws FileNotFoundException {
        String p = u.getPath();
        if (p == null || p.contains("/../") || p.endsWith("/..")
                || !(p.startsWith("/storage/") || p.startsWith("/mnt/media_rw/")))
            throw new FileNotFoundException("fora do armazenamento");
        File f = new File(p);
        if (!f.isFile()) throw new FileNotFoundException(p);
        return f;
    }

    @Override public boolean onCreate() { return true; }

    @Override public String getType(Uri uri) {
        String p = uri.getPath();
        return p == null ? null : mimeOf(p);
    }

    @Override public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        if (mode != null && (mode.contains("w") || mode.contains("t")))
            throw new FileNotFoundException("somente leitura");
        return ParcelFileDescriptor.open(fileFor(uri), ParcelFileDescriptor.MODE_READ_ONLY);
    }

    @Override public Cursor query(Uri uri, String[] proj, String sel, String[] args, String sort) {
        File f;
        try { f = fileFor(uri); } catch (FileNotFoundException e) { return null; }
        if (proj == null) proj = new String[]{OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE};
        MatrixCursor c = new MatrixCursor(proj, 1);
        Object[] row = new Object[proj.length];
        for (int i = 0; i < proj.length; i++) {
            if (OpenableColumns.DISPLAY_NAME.equals(proj[i])) row[i] = f.getName();
            else if (OpenableColumns.SIZE.equals(proj[i])) row[i] = f.length();
        }
        c.addRow(row);
        return c;
    }

    @Override public Uri insert(Uri uri, ContentValues v) { throw new UnsupportedOperationException(); }
    @Override public int delete(Uri uri, String s, String[] a) { throw new UnsupportedOperationException(); }
    @Override public int update(Uri uri, ContentValues v, String s, String[] a) { throw new UnsupportedOperationException(); }
}
