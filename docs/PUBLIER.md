# Publier une version

## Une seule fois

### 1. Créer votre clé de signature

Sur votre ordinateur ou votre serveur Ubuntu (jamais sur GitHub). Il faut Java :
`sudo apt install openjdk-17-jre-headless`

```bash
keytool -genkeypair -v -keystore tuneflow.jks -alias tuneflow \
  -keyalg RSA -keysize 4096 -validity 10000
```

La commande demande un mot de passe (6 caractères au moins, choisissez-le long), puis votre nom.
Les autres questions peuvent rester vides ; répondez `yes` (ou `oui`) à la confirmation.

**Conservez `tuneflow.jks` et le mot de passe en lieu sûr, en deux exemplaires.**
Sans eux, plus aucune mise à jour ne pourra s'installer par-dessus l'application.

### 2. Convertir la clé en texte

```bash
base64 -w0 tuneflow.jks > tuneflow.jks.txt
```

### 3. Déposer les quatre secrets sur GitHub

Ouvrez <https://github.com/oliduc/TuneFlow/settings/secrets/actions>, puis **New repository secret** :

| Nom | Valeur |
|---|---|
| `SIGNING_STORE_BASE64` | tout le contenu de `tuneflow.jks.txt` |
| `SIGNING_STORE_PASSWORD` | votre mot de passe |
| `SIGNING_KEY_ALIAS` | `tuneflow` |
| `SIGNING_KEY_PASSWORD` | le même mot de passe |

Supprimez ensuite `tuneflow.jks.txt` (`rm tuneflow.jks.txt`). N'envoyez la clé et le mot de passe à personne.

### 4. Choisir la branche par défaut

Ouvrez <https://github.com/oliduc/TuneFlow/settings>, rubrique **Default branch**, bouton ⇄,
choisissez `beta` et confirmez.

## À chaque publication

1. Essayez « TuneFlow Beta » (Actions → Beta APK → dernier résultat réussi).
2. Ouvrez <https://github.com/oliduc/TuneFlow/actions/workflows/publish.yml>.
3. **Run workflow**, branche `beta`, puis **Run workflow**.
4. Après quelques minutes, la version apparaît dans
   [Releases](https://github.com/oliduc/TuneFlow/releases).

## Première installation sur la Freebox

1. Désinstallez l'ancienne application « TuneFlow » (« TuneFlow Beta » peut rester).
2. Installez
   [tuneflow-tv.apk](https://github.com/oliduc/TuneFlow/releases/latest/download/tuneflow-tv.apk).
3. Reconnectez-vous à votre serveur.

Ensuite, l'application propose elle-même les mises à jour. Pour vérifier à la main :
icône de profil en haut à gauche → **Rechercher une mise à jour**.
