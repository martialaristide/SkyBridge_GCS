# SkyBridge GCS

> Application Android de Ground Control Station pour drones DJI et MAVLink

## Description

**SkyBridge GCS** est une application Android complète permettant le contrôle de drones via les protocoles DJI Mobile SDK V5 et MAVLink. Elle offre une interface moderne avec Compose pour la planification de missions, le contrôle virtuel et la visualisation en temps réel de la télémétrie.

## Fonctionnalités

### Protocoles Supportés
- **DJI Mobile SDK V5** : Mini 4 Pro, Mavic 3, Matrice 30/350, Air 3, etc.
- **MAVLink** : ArduPilot, PX4, Parrot et autres drones compatibles

### Contrôle
- Virtual Stick pour contrôle logiciel
- Double joystick (pitch/roll + yaw/throttle)
- Commandes de vol : décollage, atterrissage, retour maison, arrêt d'urgence

### Mission
- Planification de missions avec waypoints
- Téléversement et exécution de missions
- Suivi de progression en temps réel

### Interface
- Carte interactive (OSMDroid)
- Flux vidéo temps réel
- HUD de télémétrie avec animations
- Indicateurs de connexion et batterie

## Architecture

```
app/src/main/java/com/skybridge/gcs/
├── di/                    # Hilt Dependency Injection
├── domain/
│   ├── controller/        # DjiDroneController, MavlinkDroneController
│   ├── model/             # Modèles de données
│   └── repository/        # DroneRepository
└── ui/
    ├── components/        # Composants Compose réutilisables
    ├── screen/            # Écrans principaux
    ├── theme/             # Thème et couleurs
    └── viewmodel/         # ViewModels
```

## Build

### Variantes de Build

| Build Type | Flavor | Description |
|------------|--------|-------------|
| Debug | dev | Développement avec logs |
| Debug | staging | Tests staging |
| Debug | prod | Production debug |
| Release | dev | Release dev |
| Release | staging | Release staging |
| Release | prod | Production |

### Commandes

```bash
# Build debug
./gradlew assembleDevDebug

# Build release
./gradlew assembleProdRelease

# Tests unitaires
./gradlew test

# Tests instrumentés
./gradlew connectedAndroidTest
```

## Dépendances

- **Jetpack Compose** : UI moderne
- **Hilt** : Injection de dépendances
- **DJI Mobile SDK V5** : Contrôle drones DJI
- **OSMDroid** : Cartographie
- **Kotlin Coroutines** : Programmation asynchrone

## Permissions

- `ACCESS_FINE_LOCATION` : Position du drone
- `CAMERA` : Capture photo/vidéo
- `WRITE_EXTERNAL_STORAGE` : Enregistrement médias
- `INTERNET` : Connexion drone

## License

Copyright © 2024 SkyBridge. Tous droits réservés.