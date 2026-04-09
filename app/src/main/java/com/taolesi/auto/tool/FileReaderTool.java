package com.taolesi.auto.tool;

import android.content.Context;
import android.net.Uri;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

public class FileReaderTool {
    public Context mContext;
    public FileReaderTool(Context ctx) {
        mContext = ctx;
    }
    public String read(Uri file_uri) throws IOException {
        InputStream inputStream = mContext.getContentResolver().openInputStream(file_uri);
        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream));
        StringBuilder content = new StringBuilder();
        String line;
        while ((line = bufferedReader.readLine()) != null) {
            content.append(line);
        }
        bufferedReader.close();
        assert inputStream != null;
        inputStream.close();
        return content.toString();
    }
}
