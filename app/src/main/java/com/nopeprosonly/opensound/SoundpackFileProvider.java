package com.nopeprosonly.opensound;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.Environment;
import android.os.ParcelFileDescriptor;
import java.io.File;
import java.io.FileNotFoundException;

/* JADX INFO: loaded from: classes.dex */
public class SoundpackFileProvider extends ContentProvider {
    public static final String AUTHORITY = "com.nopeprosonly.opensound.provider";

    @Override // android.content.ContentProvider
    public boolean onCreate() {
        return true;
    }

    @Override // android.content.ContentProvider
    public Cursor query(Uri uri, String[] strArr, String str, String[] strArr2, String str2) {
        if (strArr == null || strArr.length <= 0) {
            strArr = new String[]{"_display_name", "_size"};
        }
        MatrixCursor matrixCursor = new MatrixCursor(strArr);
        File fileForUri = getFileForUri(uri);
        if (fileForUri != null && fileForUri.exists()) {
            MatrixCursor.RowBuilder rowBuilderNewRow = matrixCursor.newRow();
            for (String str3 : strArr) {
                if ("_display_name".equals(str3)) {
                    rowBuilderNewRow.add(fileForUri.getName());
                } else if ("_size".equals(str3)) {
                    rowBuilderNewRow.add(Long.valueOf(fileForUri.length()));
                } else {
                    rowBuilderNewRow.add(null);
                }
            }
        }
        return matrixCursor;
    }

    @Override // android.content.ContentProvider
    public String getType(Uri uri) {
        String path = uri != null ? uri.getPath() : null;
        if (path != null && (path.endsWith(".txt") || path.endsWith(".log"))) {
            return "text/plain";
        }
        return "application/octet-stream";
    }

    @Override // android.content.ContentProvider
    public Uri insert(Uri uri, ContentValues contentValues) {
        return null;
    }

    @Override // android.content.ContentProvider
    public int delete(Uri uri, String str, String[] strArr) {
        return 0;
    }

    @Override // android.content.ContentProvider
    public int update(Uri uri, ContentValues contentValues, String str, String[] strArr) {
        return 0;
    }

    @Override // android.content.ContentProvider
    public ParcelFileDescriptor openFile(Uri uri, String str) throws FileNotFoundException {
        File fileForUri = getFileForUri(uri);
        if (fileForUri == null || !fileForUri.exists()) {
            throw new FileNotFoundException("File not found for URI: " + uri);
        }
        return ParcelFileDescriptor.open(fileForUri, 268435456);
    }

    private File getFileForUri(Uri uri) {
        String path = uri.getPath();
        if (path == null) {
            return null;
        }
        while (path.startsWith("/")) {
            path = path.substring(1);
        }
        if (getContext() != null) {
            File file = new File(new File(getContext().getCacheDir(), "soundpacks"), path);
            if (file.exists()) {
                return file;
            }
            File file2 = new File(new File(getContext().getCacheDir(), "logs"), path);
            if (file2.exists()) {
                return file2;
            }
            File file3 = new File(new File(getContext().getCacheDir(), "logs"), new File(path).getName());
            if (file3.exists()) {
                return file3;
            }
            File file4 = new File(getContext().getCacheDir(), path);
            if (file4.exists()) {
                return file4;
            }
        }
        File externalStoragePublicDirectory = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        if (externalStoragePublicDirectory == null || !externalStoragePublicDirectory.exists()) {
            externalStoragePublicDirectory = new File("/storage/emulated/0/Download");
        }
        return new File(externalStoragePublicDirectory, path);
    }

    public static Uri getUriForFile(File file) {
        return Uri.parse("content://com.nopeprosonly.opensound.provider/" + file.getName());
    }
}
