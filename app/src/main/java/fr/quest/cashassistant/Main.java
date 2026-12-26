package fr.quest.cashassistant;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.CopyOption;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.json.JSONObject;

public class Main extends Activity {
    LinearLayout box;
    boolean busy;
    boolean restore;
    TextView status;
    String game = "com.StressLevelZero.BONELAB";
    String perm = "android.permission.WRITE_EXTERNAL_STORAGE";
    File root = new File(Environment.getExternalStorageDirectory(), "MelonLoader/" + this.game);
    File mods = new File(this.root, "Mods");
    File backup = new File(this.root, "CashAssistant");
    File active = new File(this.backup, "active.txt");
    String[] names = {"LabFusion.dll", "CashRP.dll", "quest-epic.json"};

    TextView label(String str, int i) {
        TextView textView = new TextView(this);
        textView.setText(str);
        textView.setTextSize(i);
        textView.setTextColor(-2166017);
        textView.setPadding(8, 16, 8, 16);
        this.box.addView(textView);
        return textView;
    }

    void button(String str, final Runnable runnable) {
        Button button = new Button(this);
        button.setText(str);
        button.setAllCaps(false);
        button.setTextColor(-8323108);
        button.setOnClickListener(view -> { if (!busy) runnable.run(); });
        this.box.addView(button);
    }

    void link(String str, final String str2) {
        button(str + "   ↗", () -> open(new Intent(Intent.ACTION_VIEW, Uri.parse(str2))));
    }

    void open(Intent intent) {
        try {
            if (intent == null) {
                throw new Exception();
            }
            startActivity(intent);
        } catch (Exception e) {
            this.status.setText("Ouverture impossible. Vérifiez les applications installées.");
        }
    }

    @Override // android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        ScrollView scrollView = new ScrollView(this);
        LinearLayout linearLayout = new LinearLayout(this);
        this.box = linearLayout;
        linearLayout.setOrientation(1);
        this.box.setPadding(40, 28, 40, 60);
        scrollView.addView(this.box);
        scrollView.setBackgroundColor(-15721684);
        setContentView(scrollView);
        label("CASH FA    /    QUEST     /     Assistant 1.3", 26);
        label("Si BONELAB est déjà moddé, passez à la suite. Le guide Quest demande MelonLoader 0.6.5. BoneLib 3.2.2 déclare 0.6.6. Compatibilité à confirmer.", 16);
        button("1   Ouvrir ou installer MelonLoader Installer", this::loader);
        label("Confirmez dans Android puis suivez les étapes dans MelonLoader Installer. Connectez mod.io dans BONELAB puis fermez le jeu.", 15);
        button("2   8 packs inclus • Installer ou exporter", this::packs);
        button("3   Installer Cash FA et ajouter BoneLib si absent", () -> begin(false));
        button("Restaurer les fichiers MelonLoader précédents", () -> begin(true));
        TextView textViewLabel = label("Autorisez le stockage pour accéder à vos dossiers de mods.", 17);
        this.status = textViewLabel;
        textViewLabel.setTextColor(-11893);
        button("4   Lancer BONELAB", () -> open(getPackageManager().getLaunchIntentForPackage(game)));
        label("Gardez le casque sur la tête. Laissez Fusion se connecter seul pendant 3 min. Au premier lancement, ouvrez le téléphone avec les deux grips au-dessus de l’épaule droite et choisissez votre nom RP définitif.", 16);
        label("Contenus mod.io", 22);
        label("Prévoyez 2 Go libres. Si le téléchargement en jeu échoue, ouvrez le contenu et choisissez Subscribe avec le même compte.", 16);
        String[] strArr = {"cash-fa-rp-hood", "fusion-content", "schmittys-surplus-lt", "deathloop-machete", "half-life-crowbar", "suits-and-hats", "peasant-security-force", "joe-biden-avatar2"};
        String[] strArr2 = {"Cash FA RP – Hood • obligatoire", "Fusion Content", "Schmitty’s Surplus LT", "Deathloop Machete", "Half-Life Crowbar", "Suits, Civs and Cops", "Peasant Security Force", "Joe Biden avatar"};
        for (int i = 0; i < 8; i++) {
            link(strArr2[i], "https://mod.io/g/bonelab/m/" + strArr[i]);
        }
        label("Assistance • Dans Mods, joignez seulement CashFA-Rapport.txt et CashFA-Journal-1.txt à votre ticket.", 15);
    }

    void loader() {
        Intent launchIntentForPackage = getPackageManager().getLaunchIntentForPackage("com.lavagang.melonloader.installer");
        if (launchIntentForPackage != null) {
            open(launchIntentForPackage);
            return;
        }
        try {
            File file = new File(getCacheDir(), "Installer.apk");
            InputStream inputStreamOpen = getAssets().open("Installer.apk", 2);
            try {
                Files.copy(inputStreamOpen, file.toPath(), StandardCopyOption.REPLACE_EXISTING);
                if (inputStreamOpen != null) {
                    inputStreamOpen.close();
                }
                check(file.length() == 29856906, "Installateur incomplet");
                open(new Intent("android.intent.action.VIEW").setDataAndType(Installer.URI, "application/vnd.android.package-archive").addFlags(1));
            } catch (Throwable th) {
                if (inputStreamOpen != null) {
                    try {
                        inputStreamOpen.close();
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                    }
                }
                throw th;
            }
        } catch (Exception e) {
            this.status.setText("Installation impossible • " + e.getMessage());
        }
    }

    void packs() {
        if (checkSelfPermission(this.perm) != 0) {
            requestPermissions(new String[]{this.perm}, 2);
            return;
        }
        final File file = new File(Environment.getExternalStorageDirectory(), "Android/data/" + this.game + "/files/Mods");
        final boolean z = file.isDirectory() && file.canWrite() && file.list() != null;
        final File file2 = z ? file : new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "CashFA-Packs");
        new AlertDialog.Builder(this).setTitle(z ? "Installer les 8 packs" : "Exporter les 8 packs").setMessage((z ? "Fermez BONELAB. Les dossiers existants seront ignorés." : "Accès au jeu indisponible. Copiez ensuite les huit dossiers extraits vers " + file + " avec un gestionnaire autorisé.") + "\n\nDestination • " + file2 + "\nGardez cette fenêtre ouverte.").setNegativeButton("Annuler", (DialogInterface.OnClickListener) null).setPositiveButton("Continuer", (dialog, which) -> startPacks(file2, z, file)).show();
    }

    void startPacks(File file, boolean z, File file2) {
        this.busy = true;
        getWindow().addFlags(128);
        new Thread(() -> extractPacks(file, z, file2)).start();
    }

    void extractPacks(File file, boolean z, File file2) {
        try {
            boolean z2 = true;
            check(file.isDirectory() || file.mkdirs(), "Dossier inaccessible");
            check(file.getUsableSpace() > 1600000000, "Libérez 1,6 Go après installation de l’APK.");
            File file3 = new File(file, ".cash-" + System.currentTimeMillis());
            check(file3.mkdir(), "Écriture impossible • " + file);
            int i = 0;
            while (i < 8) {
                int i2 = i + 1;
                final String str = "Extraction • " + i2 + " / 8";
            runOnUiThread(() -> status.setText(str));
                Packs.extract(getAssets().open("pack" + i + ".zip", 2), file3);
                i = i2;
            }
            File[] list = list(file3);
            if (list.length != 8) {
                z2 = false;
            }
            check(z2, "Nombre de packs incorrect");
            int i3 = 0;
            for (File file4 : list) {
                File file5 = new File(file, file4.getName());
                if (file5.exists()) {
                    clearTemp(file4);
                } else {
                    check(file4.renameTo(file5), "Déplacement impossible • " + file4);
                    i3++;
                }
            }
            file3.delete();
            report(i3 + " packs " + (z ? "installés" : "exportés") + " • " + (8 - i3) + " déjà présents. " + file + (z ? "" : " • Copiez les dossiers dans " + file2));
        } catch (Exception e) {
            report("Extraction interrompue • " + e.getMessage());
        } finally {
            runOnUiThread(() -> getWindow().clearFlags(128));
        }
    }

    void clearTemp(File file) throws IOException {
        if (Files.isSymbolicLink(file.toPath())) {
            throw new IOException("Lien inattendu");
        }
        if (file.isDirectory()) {
            for (File file2 : list(file)) {
                clearTemp(file2);
            }
        }
        check(file.delete(), "Nettoyage impossible");
    }

    void begin(boolean z) {
        this.restore = z;
        if (checkSelfPermission(this.perm) != 0) {
            requestPermissions(new String[]{this.perm}, 1);
            return;
        }
        try {
            plan(z);
        } catch (Exception e) {
            this.status.setText("Arrêt • " + e.getMessage());
        }
    }

    @Override // android.app.Activity
    public void onRequestPermissionsResult(int i, String[] strArr, int[] iArr) {
        if (iArr.length <= 0 || iArr[0] != 0) {
            this.status.setText("Accès refusé. Aucune modification.");
        } else if (i == 2) {
            packs();
        } else {
            begin(this.restore);
        }
    }

    void check(boolean z, String str) throws IOException {
        if (!z) {
            throw new IOException(str);
        }
    }

    File[] list(File file) throws IOException {
        File[] fileArrListFiles = file.listFiles();
        check(fileArrListFiles != null, "Dossier absent ou inaccessible • " + file);
        return fileArrListFiles;
    }

    void plan(final boolean z) throws Exception {
        File[] list = list(this.mods);
        final ArrayList<File> arrayList = new ArrayList<>();
        boolean z2 = false;
        for (File file : list) {
            String strReplaceAll = file.getName().toLowerCase(Locale.ROOT).replaceAll("[ _-]", "");
            if (file.isFile() && file.getName().equalsIgnoreCase("BoneLib.dll")) {
                z2 = true;
            }
            if (file.isFile()) {
                if (z) {
                    if (Arrays.asList(this.names).contains(file.getName())) {
                        arrayList.add(file);
                    }
                } else if ((strReplaceAll.endsWith(".dll") && !Arrays.asList("bonelib.dll", "questoptimizer.dll", "ragdollplayer.dll").contains(strReplaceAll)) || strReplaceAll.matches("questepic(\\([0-9]+\\))?\\.json")) {
                    arrayList.add(file);
                }
            }
        }
        final ArrayList<File> arrayList2 = new ArrayList<>();
        final ArrayList<String> arrayList3 = new ArrayList<>();
        if (z) {
            check(this.active.isFile(), "Aucune sauvegarde active.");
            String str = new String(Files.readAllBytes(this.active.toPath()), "UTF-8");
            check(str.matches("[0-9]+"), "Référence invalide.");
            for (File file2 : list(new File(this.backup, str))) {
                check(file2.isFile() && (file2.getName().toLowerCase(Locale.ROOT).endsWith(".dll") || file2.getName().toLowerCase(Locale.ROOT).endsWith(".json")), "Sauvegarde inattendue.");
                arrayList2.add(file2);
                arrayList3.add(file2.getName());
            }
        } else {
            check(!this.active.exists(), "Restaurez d’abord la session précédente.");
            if (!z2) {
                File file3 = new File(getCacheDir(), "BoneLib.dll");
                InputStream inputStreamOpen = getAssets().open("BoneLib.dll");
                try {
                    Files.copy(inputStreamOpen, file3.toPath(), StandardCopyOption.REPLACE_EXISTING);
                    if (inputStreamOpen != null) {
                        inputStreamOpen.close();
                    }
                    check(file3.length() == 5522432, "BoneLib incomplet");
                    arrayList2.add(file3);
                    arrayList3.add(file3.getName());
                } catch (Throwable th) {
                    if (inputStreamOpen != null) {
                        try {
                            inputStreamOpen.close();
                        } catch (Throwable th2) {
                            th.addSuppressed(th2);
                        }
                    }
                    throw th;
                }
            }
            int i = 0;
            while (i < 3) {
                File file4 = new File(getCacheDir(), this.names[i]);
                InputStream inputStreamOpen2 = getAssets().open(this.names[i], 2);
                try {
                    Files.copy(inputStreamOpen2, file4.toPath(), StandardCopyOption.REPLACE_EXISTING);
                    if (inputStreamOpen2 != null) {
                        inputStreamOpen2.close();
                    }
                    long length = file4.length();
                    if (i >= 2) {
                        check(length == 363, "Taille JSON inattendue");
                        new JSONObject(new String(Files.readAllBytes(file4.toPath()), "UTF-8"));
                    } else {
                        check(i != 0 ? length == 29278208 : length == 15774208, "Taille inattendue • " + file4.getName());
                        FileInputStream fileInputStream = new FileInputStream(file4);
                        try {
                            check(fileInputStream.read() == 77 && fileInputStream.read() == 90, "DLL invalide");
                            fileInputStream.close();
                        } catch (Throwable th3) {
                            try {
                                fileInputStream.close();
                            } catch (Throwable th4) {
                                th3.addSuppressed(th4);
                            }
                            throw th3;
                        }
                    }
                    arrayList2.add(file4);
                    arrayList3.add(this.names[i]);
                    i++;
                } catch (Throwable th5) {
                    if (inputStreamOpen2 != null) {
                        try {
                            inputStreamOpen2.close();
                        } catch (Throwable th6) {
                            th5.addSuppressed(th6);
                        }
                    }
                    throw th5;
                }
            }
        }
        StringBuilder sb = new StringBuilder("BONELAB doit être fermé. Fichiers à sauvegarder et retirer de Mods :\n");
        Iterator it = arrayList.iterator();
        while (it.hasNext()) {
            sb.append(((File) it.next()).getName() + "\n");
        }
        if (!z && z2) {
            sb.append("\nBoneLib conservé • vérifiez la version 3.2.2.\n");
        }
        sb.append("\nÀ copier dans Mods :\n");
        for (int i2 = 0; i2 < arrayList2.size(); i2++) {
            sb.append(((String) arrayList3.get(i2)) + " • " + ((File) arrayList2.get(i2)).length() + " octets\n");
        }
        new AlertDialog.Builder(this).setTitle(z ? "Restaurer" : "Installer Cash FA").setMessage(sb.toString()).setNegativeButton("Annuler", (DialogInterface.OnClickListener) null).setPositiveButton("Jeu fermé, continuer", (dialog, which) -> {
            busy = true;
            status.setText("Copie en cours…");
            new Thread(() -> apply(z, arrayList, arrayList2, arrayList3)).start();
        }).show();
    }

    void report(String str) {
        runOnUiThread(() -> {
            busy = false;
            status.setText(str);
        });
    }

    void apply(boolean z, List<File> list, List<File> list2, List<String> list3) {
        File file;
        File file2;
        String str = "" + System.currentTimeMillis();
        File file3 = new File(this.backup, str);
        File file4 = new File(this.backup, "stage" + str);
        LinkedHashMap<File, File> linkedHashMap = new LinkedHashMap<>();
        boolean z2 = true;
        try {
            check(file3.mkdirs() && file4.mkdirs(), "Création de sauvegarde impossible.");
            for (int i = 0; i < list2.size(); i++) {
                File file5 = new File(file4, list3.get(i));
                Files.copy(list2.get(i).toPath(), file5.toPath(), new CopyOption[0]);
                check(file5.length() == list2.get(i).length(), "Copie incomplète");
            }
            if (!z) {
                Files.write(new File(file4, "active.txt").toPath(), str.getBytes("UTF-8"), new OpenOption[0]);
            }
            for (File file6 : list) {
                move(file6, new File(file3, file6.getName()), linkedHashMap);
            }
            for (String str2 : list3) {
                move(new File(file4, str2), new File(this.mods, str2), linkedHashMap);
            }
            if (z) {
                file = this.active;
                file2 = new File(file4, "previous.txt");
            } else {
                file = new File(file4, "active.txt");
                file2 = this.active;
            }
            move(file, file2, linkedHashMap);
            report((z ? "Restauration terminée." : "Installation terminée.") + " Sauvegarde • " + file3);
        } catch (Exception e) {
            ArrayList<File> arrayList = new ArrayList<>(linkedHashMap.keySet());
            Collections.reverse(arrayList);
            for (File file7 : arrayList) {
                try {
                    Files.move(file7.toPath(), ((File) linkedHashMap.get(file7)).toPath(), new CopyOption[0]);
                } catch (Exception e2) {
                    z2 = false;
                }
            }
            report("Erreur • " + e.getMessage() + (z2 ? " • Modifications annulées." : " • Récupération manuelle requise dans " + file3));
        }
    }

    void move(File file, File file2, Map<File, File> map) throws Exception {
        Files.move(file.toPath(), file2.toPath(), new CopyOption[0]);
        map.put(file2, file);
    }
}
