package cn.mccv.rawpick;

import android.content.ContentResolver;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.DocumentsContract;
import android.provider.DocumentsContract.Document;
import cn.mccv.rawpick.Language.Key;
import java.io.IOException;
import java.util.List;

final class Documents implements TreeScan {
    private static final String[] COLUMNS = { Document.COLUMN_DOCUMENT_ID,
        Document.COLUMN_DISPLAY_NAME, Document.COLUMN_MIME_TYPE, Document.COLUMN_FLAGS };
    private final ContentResolver resolver;
    private final Uri tree;

    Documents(ContentResolver resolver, Uri tree) {
        this.resolver = resolver;
        this.tree = tree;
    }

    List<String> scan() throws IOException {
        return files(DocumentsContract.getTreeDocumentId(tree));
    }

    private static void requireComplete(Cursor cursor) throws IOException {
        if (cursor == null) throw new Language.Failure(Key.FAILED);
        Bundle extras = cursor.getExtras();
        TreeScan.requireComplete(extras.getBoolean(DocumentsContract.EXTRA_LOADING, false),
                extras.get(DocumentsContract.EXTRA_ERROR) != null, cursor.getCount(),
                extras.getInt(ContentResolver.EXTRA_TOTAL_COUNT, -1));
    }

    @Override public void query(String parent, Children add) throws IOException {
        Uri children = DocumentsContract.buildChildDocumentsUriUsingTree(tree, parent);
        try (Cursor c = resolver.query(children, COLUMNS, null, null, null)) {
            requireComplete(c);
            int id = c.getColumnIndexOrThrow(COLUMNS[0]);
            int name = c.getColumnIndexOrThrow(COLUMNS[1]);
            int type = c.getColumnIndexOrThrow(COLUMNS[2]);
            int flags = c.getColumnIndexOrThrow(COLUMNS[3]);
            int count = c.getCount(), seen = 0;
            while (c.moveToNext()) {
                String mime = c.getString(type);
                if (Thread.currentThread().isInterrupted()) throw new Language.Failure(Key.STOPPED);
                if (mime == null || mime.isEmpty() || c.isNull(flags)) throw new Language.Failure(Key.INVALID);
                if ((c.getInt(flags) & Document.FLAG_PARTIAL) != 0) throw new Language.Failure(Key.PARTIAL);
                add.child(c.getString(id), c.getString(name), Document.MIME_TYPE_DIR.equals(mime));
                seen++;
            }
            requireComplete(c);
            if (seen != count || count != c.getCount()) throw new Language.Failure(Key.PARTIAL);
        }
    }
}
