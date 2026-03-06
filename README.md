# ConstatValidator

Application Android 100% on-device pour valider un **constat à l'amiable automobile** à l'aide de Gemini Nano et ML Kit Document Scanner.

---

## Architecture

```
app/src/main/java/com/constatvalidator/
├── data/
│   ├── model/          # ConstatData, VehiculeData, ValidationResult, ValidationSummary
│   ├── repository/     # ConstatRepository (interface), ConstatRepositoryImpl (Gemini Nano),
│   │                   # MockConstatRepository (démo/tests)
│   └── MockOcrText.kt  # Faux texte OCR pour la démo
├── domain/
│   └── usecase/        # ExtractConstatUseCase, ValidateConstatUseCase, GenerateAdviceUseCase
└── ui/
    ├── home/           # Écran d'accueil + ML Kit Scanner
    ├── result/         # Écran de résultats avec score et conseils
    ├── demo/           # Écran de démo sans scanner
    ├── navigation/     # NavGraph (Home → Result, Home → Demo → Result)
    └── theme/          # Material3 theme, couleurs, typographie
```

**Stack technique :**
- Kotlin + Jetpack Compose + Material3
- MVVM + Clean Architecture légère (data / domain / ui)
- Gradle KTS · minSdk 26 · targetSdk 35
- ML Kit Document Scanner (scan physique)
- Google AI Edge AICore — Gemini Nano on-device (extraction + conseils)

---

## Prérequis matériels — Gemini Nano

Gemini Nano nécessite un appareil compatible **Android AICore** :

| Appareil | Android | Gemini Nano |
|---|---|---|
| Pixel 8 / 8 Pro | Android 14+ | ✅ Supporté |
| Pixel 8a | Android 14+ | ✅ Supporté |
| Pixel 9 / 9 Pro / 9 Pro XL / 9 Pro Fold | Android 14+ | ✅ Supporté |
| Samsung Galaxy S24 series | Android 14+ | ✅ (via AICore) |
| Autres appareils | — | ❌ Indisponible |

> **Note :** Sur les appareils non compatibles, l'application affiche un message explicatif et propose le **mode démo** qui utilise un mock repository sans Gemini Nano.

### Vérifier la disponibilité AICore

Sur votre Pixel 8+ :
1. Paramètres → Applications → Voir toutes les applications
2. Rechercher **Android AI Core**
3. Vérifier qu'il est à jour via le Play Store

---

## Prérequis de développement

- **Android Studio** Ladybug (2024.2.1) ou supérieur
- **JDK 17**
- **SDK Android 35** installé (Android Studio SDK Manager)
- Connexion Internet lors du premier build (téléchargement des dépendances Gradle)

---

## Lancer le projet

### 1. Cloner le dépôt

```bash
git clone <url-du-repo>
cd ConstatValidator
```

### 2. Ouvrir dans Android Studio

```
File → Open → sélectionner le dossier ConstatValidator
```

Attendre la synchronisation Gradle (~1–2 min).

### 3. Configurer un device ou émulateur

**Device physique (recommandé pour Gemini Nano) :**
- Pixel 8+ avec Android 14+
- Activer le débogage USB

**Émulateur (mode démo uniquement) :**
- API 34+ (Android 14)
- Gemini Nano non disponible sur émulateur → utiliser le mode démo

### 4. Builder et lancer

```bash
./gradlew assembleDebug
# ou via Android Studio : Shift+F10
```

---

## Fonctionnalités

### Écran d'accueil
- Indicateur de disponibilité Gemini Nano (vert ✓ / rouge ✗)
- Bouton **"Scanner mon constat"** → ouvre ML Kit Document Scanner
- Bouton **"Mode démo (sans scanner)"** → teste sans document physique

### Extraction Gemini Nano
Après le scan, le texte OCR est envoyé à Gemini Nano avec un prompt structuré. Le modèle retourne un JSON contenant :
- `date`, `heure`, `lieu`, `nb_blesses`
- `vehicule_a` / `vehicule_b` : immatriculation, assureur, conducteur, dégâts…
- `circonstances_a` / `circonstances_b` (listes)
- `croquis_present`, `signature_a`, `signature_b` (booléens)

### Validation métier (Kotlin pur)
Six sections validées indépendamment de tout LLM :

| Section | Règle | Status possible |
|---|---|---|
| Informations générales | date + heure + lieu présents | OK / ERROR |
| Véhicule A | immat + assureur + conducteur + dégâts | OK / ERROR |
| Véhicule B | idem | OK / ERROR |
| Circonstances | ≥1 case cochée par véhicule | OK / WARNING |
| Croquis | croquis_present == true | OK / WARNING |
| Signatures | signature_a && signature_b | OK / ERROR |

### Écran de résultats
- **Score** `X/6 sections OK` avec barre de progression animée
- **Carte par section** : icône ✅/⚠️/❌ + message
- **Conseil Gemini Nano** (ampoule 💡) pour chaque ERROR ou WARNING
- Bouton **"Rescanner"**

---

## Mode démo

Pour tester sans scanner de vrai document :

1. Appuyer sur **"Mode démo (sans scanner)"** depuis l'accueil
2. Le texte OCR simulé est pré-rempli (modifiable)
3. Appuyer sur **"Analyser ce constat"**
4. Les résultats s'affichent avec le mock repository (pas de Gemini Nano requis)

Le mock simule un constat avec volontairement quelques problèmes :
- Numéro de police du véhicule B manquant
- Circonstances du véhicule B vides
- Croquis absent
- Signature B manquante

→ Résultat attendu : **3/6 sections OK**, 2 warnings, 1 error

---

## Tests

```bash
# Tests unitaires
./gradlew test

# Rapport de tests
open app/build/reports/tests/testDebugUnitTest/index.html
```

Couverture :
- `ValidateConstatUseCaseTest` — 20+ tests couvrant tous les cas de validation
- `MockConstatRepositoryTest` — Tests du repository mock
- `ValidationSummaryTest` — Tests des modèles de données

---

## Confidentialité & Données

- **Aucun appel réseau** — tout est traité localement sur l'appareil
- **Aucune donnée transmise** à Anthropic, Google Cloud ou tout serveur tiers
- Les images scannées restent en mémoire volatile et ne sont pas persistées

---

## Limitations connues

1. **ML Kit Document Scanner** retourne des URIs d'images. En production, il faudrait combiner avec **ML Kit Text Recognition** pour extraire le texte OCR des images.
2. **Gemini Nano** (modèle ~1.8B) peut avoir des variations dans l'extraction JSON — le parsing est robuste avec extraction du bloc `{...}`.
3. L'émulateur Android ne supporte pas Gemini Nano → utiliser le mode démo.

---

## Roadmap

- [ ] Intégration ML Kit Text Recognition pour OCR réel
- [ ] Export PDF du rapport de validation
- [ ] Historique des constats (Room DB)
- [ ] Partage du résultat par email/SMS
