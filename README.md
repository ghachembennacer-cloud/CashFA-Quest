# CashFA Quest — Assistant Android 1.3

Projet Android reconstruit avec JADX à partir de `CashFA-Quest-1.3.apk`.
L’assistant propose l’installation ou l’export de packs BONELAB, la sauvegarde
et la restauration des mods MelonLoader, ainsi que l’ouverture du jeu.

## Compilation

Utiliser JDK 17, Android SDK Platform 34 et Build Tools 34.0.0.
Ouvrir cette arborescence dans Android Studio ou configurer `ANDROID_HOME`
et lancer `gradlew.bat :app:assembleDebug` sous Windows, ou
`./gradlew :app:assembleDebug` sous macOS ou Linux.

Le fichier de test est généré dans `app/build/outputs/apk/debug/`.
Le projet reprend le nom de paquet `fr.quest.cashassistant`, la version
1.3 (code 4), le SDK minimum 26 et le SDK cible 29.

## Périmètre et limites

La compilation du code Java et la construction de l’APK de débogage ont été
vérifiées. Le fonctionnement sur casque et l’équivalence avec la version
d’origine restent à tester. La signature de débogage diffère de la signature
d’origine. Les versions récentes d’Android peuvent limiter l’accès aux dossiers
du jeu.

Les fichiers suivants sont exclus du dépôt. Les fonctions qui les utilisent
nécessitent des copies locales autorisées dans `app/src/main/assets/` :

- `pack0.zip` à `pack7.zip` pour les packs ;
- `Installer.apk` pour installer MelonLoader lorsque l’application est absente ;
- `CashRP.dll`, `LabFusion.dll`, `BoneLib.dll` et `quest-epic.json` pour les mods.

Le code vérifie les tailles de plusieurs fichiers de la distribution 1.3.
Les ressources et leurs licences restent sous la responsabilité de leurs
éditeurs respectifs. Ne pas publier de configuration personnelle, de clé de
signature ou de binaire tiers dans ce dépôt.

Fermer BONELAB et conserver une sauvegarde indépendante des mods avant
toute installation ou restauration. L’assistant déplace des fichiers du
dossier `Mods` après confirmation.

## Droits

Aucune licence de réutilisation n’est accordée ici pour le code de l’assistant.
Le [Gradle Wrapper](https://github.com/gradle/gradle/tree/v8.7.0) conserve
ses [conditions de distribution](third-party/gradle/LICENSE).
