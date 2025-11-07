package com.sapphire.heartoza_app.ui.profile;

import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.OpenableColumns;
import java.io.*;

public class FileUtil {
    public static File from(Context c, Uri uri) throws IOException {
        String name = getName(c, uri);
        File temp = new File(c.getCacheDir(), name != null ? name : "upload.jpg");
        try (InputStream is = c.getContentResolver().openInputStream(uri);
             OutputStream os = new FileOutputStream(temp)) {
            byte[] buf = new byte[8192]; int len;
            while ((len = is.read(buf)) > 0) os.write(buf, 0, len);
            os.flush();
        }
        return temp;
    }
    private static String getName(Context c, Uri uri){
        Cursor cur = c.getContentResolver().query(uri, null, null, null, null);
        if (cur != null) {
            int nameIdx = cur.getColumnIndex(OpenableColumns.DISPLAY_NAME);
            cur.moveToFirst();
            String name = nameIdx >=0 ? cur.getString(nameIdx) : null;
            cur.close();
            return name;
        }
        return null;
    }
}
