package com.drivelite.launcher;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import java.io.File;
import java.io.FileNotFoundException;

/** Grants the package installer read-only access to one verified, private-cache update APK. */
public final class UpdateFileProvider extends ContentProvider {
    static final Uri URI=Uri.parse("content://"+UpdateClient.AUTHORITY+"/update.apk");
    @Override public boolean onCreate(){return true;}
    private File file(Uri uri){
        if(!URI.equals(uri)||getContext()==null)throw new IllegalArgumentException("Unknown update URI");
        return UpdateClient.installedFile(getContext());
    }
    @Override public String getType(Uri uri){file(uri);return UpdateClient.MIME;}
    @Override public Cursor query(Uri uri,String[] projection,String selection,String[] args,String sortOrder){
        File f=file(uri);String[] columns=projection==null?new String[]{OpenableColumns.DISPLAY_NAME,OpenableColumns.SIZE}:projection;
        MatrixCursor c=new MatrixCursor(columns);Object[] values=new Object[columns.length];
        for(int i=0;i<columns.length;i++){
            if(OpenableColumns.DISPLAY_NAME.equals(columns[i]))values[i]="DriveLite-update.apk";
            if(OpenableColumns.SIZE.equals(columns[i]))values[i]=f.length();
        }
        c.addRow(values);return c;
    }
    @Override public ParcelFileDescriptor openFile(Uri uri,String mode)throws FileNotFoundException{
        if(!"r".equals(mode))throw new FileNotFoundException("Read-only update");
        return ParcelFileDescriptor.open(file(uri),ParcelFileDescriptor.MODE_READ_ONLY);
    }
    @Override public Uri insert(Uri uri,ContentValues values){throw new UnsupportedOperationException("Read-only");}
    @Override public int delete(Uri uri,String selection,String[] args){throw new UnsupportedOperationException("Read-only");}
    @Override public int update(Uri uri,ContentValues values,String selection,String[] args){throw new UnsupportedOperationException("Read-only");}
}
