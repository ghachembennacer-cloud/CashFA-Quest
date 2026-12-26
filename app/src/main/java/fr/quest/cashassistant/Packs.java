package fr.quest.cashassistant;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/* JADX INFO: loaded from: classes.dex */
class Packs {
    Packs() {
    }

    static void extract(InputStream inputStream, File file) throws IOException {
        byte[] bArr = new byte[131072];
        ZipInputStream zipInputStream = new ZipInputStream(new BufferedInputStream(inputStream, 131072));
        boolean z = false;
        while (true) {
            try {
                ZipEntry nextEntry = zipInputStream.getNextEntry();
                if (nextEntry != null) {
                    if (!nextEntry.isDirectory()) {
                        File file2 = new File(file, nextEntry.getName());
                        if (!file2.getCanonicalPath().startsWith(file.getCanonicalPath() + File.separator) || file2.exists()) {
                            throw new IOException(nextEntry.getName());
                        }
                        File parentFile = file2.getParentFile();
                        if (!parentFile.isDirectory() && !parentFile.mkdirs()) {
                            throw new IOException(parentFile.toString());
                        }
                        BufferedOutputStream bufferedOutputStream = new BufferedOutputStream(new FileOutputStream(file2), 131072);
                        while (true) {
                            try {
                                int i = zipInputStream.read(bArr);
                                if (i == -1) {
                                    break;
                                } else {
                                    bufferedOutputStream.write(bArr, 0, i);
                                }
                            } catch (Throwable th) {
                                try {
                                    bufferedOutputStream.close();
                                } catch (Throwable th2) {
                                    th.addSuppressed(th2);
                                }
                                throw th;
                            }
                        }
                        bufferedOutputStream.close();
                        if (nextEntry.getName().endsWith(".pallet.json")) {
                            z = true;
                        }
                    }
                } else {
                    if (!z) {
                        throw new IOException("Pack incomplet");
                    }
                    zipInputStream.close();
                    return;
                }
            } catch (Throwable th4) {
                zipInputStream.close();
                throw th4;
            }
        }
    }

    public static void main(String[] strArr) throws Exception {
        for (String str : strArr) {
            extract(new FileInputStream(str), new File("testpacks"));
        }
    }
}
