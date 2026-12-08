# UniSphere — Dossier de production vidéo (`Rapport/Video_Architecture`)

Ce dossier contient tous les éléments nécessaires pour présenter et exporter la vidéo explicative de **3 minutes 30 secondes** (1920 × 1080, 16:9, en français) sur le thème :
**« Architecture logicielle et justification des choix technologiques »**.

Aucun fichier du code source de l'application (`unisphere-backend/`, `unisphere-frontend/`, `database/`) n'a été modifié.

---

## Contenu du dossier

| Fichier | Rôle |
| :--- | :--- |
| `presentation.html` | Lecteur/présentation animée **1920×1080 (16:9)** synchronisée sur 210 s avec schéma animé, transitions, sous-titres et mode plein écran. |
| `narration_fr.md` | Script complet de narration en français avec repères temporels et guide de prononciation des termes techniques. |
| `subtitles_fr.srt` | Fichier de sous-titres standard `.srt` synchronisé (`00:00:00,000` → `00:03:30,000`). |
| `scenes/storyboard.json` | Découpage structuré des 5 scènes, timecodes, mots-clés et ressources visuelles associées. |
| `assets/architecture_unisphere.svg` | Schéma vectoriel HD fidèle à la **Figure 1 (page 3 du rapport)**, réutilisable dans tout logiciel de montage. |
| `assets/flux_soap_rest.svg` | Diagramme vectoriel HD du flux de requête complet et de la comparaison **SOAP (`/ws`) vs REST (`/api`)**. |

---

## 1. Ajouter vos captures d'écran réelles (recommandé)

`presentation.html` fonctionne immédiatement avec un aperçu de secours propre, mais vous pouvez y afficher vos **vraies captures** en déposant une image PNG dans `assets/` :

- `assets/capture_ui_v3.png` : capture réelle de la nouvelle interface UniSphere V3 (`Tableau de bord` ou `UniCareer` / `UniSkills` sans `UniResources`).

*(Vous pouvez également réutiliser directement dans un logiciel de montage vos captures déjà présentes dans le rapport : Maven `40/40`, WSDL `HealthSoapService` / `UniStudentService`, SoapUI, `/api/health` et MySQL `SHOW TABLES`.)*

---

## 2. Prévisualiser la présentation animée

1. Ouvrez `Rapport/Video_Architecture/presentation.html` dans **Chrome**, **Edge** ou **Firefox**.
2. Raccourcis utiles :
   - `Espace` : Lecture / Pause (durée totale : `03:30`)
   - `1` à `5` : Sauter directement à une scène
   - `C` : Afficher / masquer les sous-titres
   - `F` : Mode plein écran sans barre de contrôle (idéal pour enregistrer la vidéo)
   - `R` : Revenir à `00:00`

---

## 3. Obtenir la vidéo finale `.mp4` (1920×1080)

> **Note de transparence :** l'export direct en `.mp4` n'a pas été exécuté automatiquement car l'environnement de génération ne disposait pas d'accès shell actif (`powershell` / `ffmpeg`).

### Méthode A — La plus rapide et la plus fidèle (OBS Studio + votre voix)

1. Ouvrez `presentation.html` en **1920×1080** et appuyez sur **`F`** (mode plein écran propre, sans boutons).
2. Dans **OBS Studio**, ajoutez une source *Capture de fenêtre* (ou *Capture d'écran*) + votre microphone, avec une musique instrumentale très douce en fond (`-24 dB`).
3. Appuyez sur `Démarrer l'enregistrement` dans OBS, puis sur **`Espace`** dans le navigateur et lisez `narration_fr.md` en suivant le rythme visuel et les sous-titres.
4. *(Optionnel)* Vous pouvez désactiver les sous-titres intégrés (`C`) avant enregistrement et joindre `subtitles_fr.srt` séparément ou les incruster avec `ffmpeg` :

```bat
ffmpeg -i presentation_brute.mp4 -vf "subtitles=subtitles_fr.srt:force_style='FontSize=20,PrimaryColour=&H00FFFFFF,OutlineColour=&H00000000,BackColour=&H80000000,BorderStyle=4'" -c:a copy UniSphere_Architecture_1080p.mp4
```

### Méthode B — Montage avec voix off enregistrée ou voix TTS (CapCut / DaVinci Resolve / Shotcut)

1. Enregistrez la piste audio à partir de `narration_fr.md` (ou générez une voix française claire via Clipchamp / Edge Read Aloud / `edge-tts --voice fr-FR-HenriNeural`).
2. Importez `assets/architecture_unisphere.svg`, `assets/flux_soap_rest.svg` (ou une capture vidéo de `presentation.html` sans sous-titres) et vos captures réelles du rapport.
3. Importez `subtitles_fr.srt` pour obtenir automatiquement les sous-titres synchronisés.
4. Exportez en **MP4 (H.264), 1920 × 1080, 30 ou 60 fps**.
