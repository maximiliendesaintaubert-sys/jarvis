# Jarvis en français

Version modifiée de [judejulius/jarvis](https://github.com/judejulius/jarvis) (commit 7c06c99), sous licence GPL-3.0.

## Fabriquer l'APK sur GitHub

1. Onglet **Actions** du dépôt : active les workflows si GitHub le demande.
2. Choisis **APK francais**, puis **Run workflow**.
3. À la fin, ouvre l'exécution et télécharge **jarvis-francais-apk** (un zip qui contient l'APK, pour téléphones ARM 64 bits).

Avec Android Studio : ouvre le dossier, puis Build > Build APK(s).

## Configurer le téléphone

1. Installe l'APK. Si l'accessibilité est grisée : infos de l'appli > menu ⋮ > Autoriser les paramètres restreints.
2. Ajoute ta clé API Claude dans **Modèles**, avec un plafond de dépense fixé côté Anthropic.
3. Télécharge seulement le **mot d'activation**. La reconnaissance vocale et la voix Kokoro ne servent qu'en anglais.
4. Dans **Réglages > Assistant**, vérifie que la langue est **Français**.

## Confirmations

| Action | Ce que Jarvis demande |
|---|---|
| Volume, lampe, ouvrir une appli, minuteur | rien |
| Appeler, envoyer, publier, partager | un « oui » (réglage activé par défaut) |
| Payer, acheter, supprimer, désinstaller, réinitialiser, installer, autoriser | « oui, je confirme », toujours |
| Banque, paiement, mots de passe | il n'y touche pas |

La deuxième et la troisième ligne reposent sur le texte des boutons : un bouton au libellé inhabituel ou dessiné dans une image
peut passer sans question. La liste des applis protégées est dans `agent/ProtectedApps.kt` : vérifie que ta banque y est.
Couper le Wi-Fi ou les données est seulement une consigne donnée à l'IA, pas un blocage.

## Vie privée

Tes ordres en français passent par la reconnaissance vocale de Google. Le texte de l'écran, et des captures si tu les autorises,
partent vers le modèle que tu as choisi pendant une tâche. Les mots de passe et les applis protégées ne sont pas envoyés.
