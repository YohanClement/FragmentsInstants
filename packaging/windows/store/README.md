# Publier sur le Microsoft Store

Le Store signe l'application lui-même : Smart App Control et SmartScreen ne la bloquent plus. GitHub
fabrique et essaie le paquet (`build-msix.ps1`, `test-msix.ps1`) ; il est au bas de la page de la
fabrication, dans « Artifacts », sous le nom `Microsoft-Store`.

## 1. Créer le compte (une seule fois)

Passer par <https://storedeveloper.microsoft.com>, puis « Get started for free » et « Individual
developer ». C'est gratuit par cette adresse. Microsoft demande une pièce d'identité et un selfie.

## 2. Réserver le nom

Dans Partner Center, créer une application de type MSIX et réserver « Les Fragments d'Instants ». Si le
nom est déjà pris, en choisir un autre et le reporter dans `displayName` à l'étape 3.

## 3. Reporter l'identité

Dans Partner Center, ouvrir « Product management », puis « View app identity details », et recopier
exactement les valeurs dans `identite.json` (majuscules et espaces compris) :

| Partner Center | `identite.json` |
| --- | --- |
| Package/Identity/Name | `name` |
| Package/Identity/Publisher | `publisher` |
| Package/Properties/PublisherDisplayName | `publisherDisplayName` |

Ces valeurs ne sont pas secrètes, mais le nom d'éditeur sera **visible par tout le monde** sur le Store, et
dans ce dépôt public. Pousser ensuite `dev`. Tant qu'il reste `A-REMPLACER`, le Store refuse le paquet.

## 4. Remplir la fiche

| Champ | Proposition |
| --- | --- |
| Prix | gratuit |
| Catégorie | Productivité |
| Langue | français |
| Classification par âge | répondre au questionnaire : ni violence, ni achats, ni échanges entre personnes |
| Données personnelles | rien n'est envoyé : tout reste sur l'ordinateur. L'humeur et la fatigue sont notées, donc une page de confidentialité peut être demandée : `CONFIDENTIALITE.md`, à la racine du dépôt |
| Captures d'écran | les cinq images du dossier `captures/`, dans l'ordre ; les données y sont inventées |

Description :

> Les Fragments d'Instants t'aide à organiser tes journées en douceur : une liste de tâches, un minuteur
> Pomodoro, le suivi de ton humeur et de ta fatigue, et des statistiques pour y voir clair.
>
> Pas de compte à créer, pas de publicité : tes données restent sur ton ordinateur. L'application s'ouvre
> dans ton navigateur, et une petite fenêtre permet de la quitter.
>
> Attention : désinstaller l'application efface aussi tes données.

Microsoft demande pourquoi l'application utilise `runFullTrust` :

> This is a classic desktop application (Java). It starts a local web server that listens only on
> 127.0.0.1, stores its data in a local SQLite file, and opens the user's default browser to show its
> pages. It needs runFullTrust to run as a regular Win32 process. It does not require administrator
> rights and does not send any data over the network.

Remarque pour la certification :

> No account is needed. Launch the app: a small window appears and the default browser opens
> http://127.0.0.1:47615/. If the browser does not open, click "Ouvrir l'application". Click "Quitter" to
> stop the app. The interface is in French.

## 5. Envoyer

Déposer le fichier `.msix`, puis envoyer la fiche. Microsoft vérifie l'application avant de la publier.

## Les données, dans la version du Store

Windows les range dans un dossier réservé à l'application :
`%LOCALAPPDATA%\Packages\<nom du paquet>\LocalCache\Roaming\FragmentsInstants\`.

**Désinstaller l'application efface ces données** (vérifié par l'essai), contrairement à la version
`.zip`. Pour une sauvegarde, quitter l'application, puis copier `fragments-instants.db` ailleurs.

## Nouvelle version

Pour une nouvelle version, augmenter `VERSION` dans `build.mjs` : le Store refuse deux fois le même numéro.

