# Indian Sign Language module

## Structure

```text
com.example.amberhome/
├── data/
│   ├── auth/
│   │   ├── AuthGateway.kt
│   │   ├── DemoAuthStore.kt
│   │   └── FirebaseAuthStore.kt
│   ├── profile/
│   │   └── ProfilePhotoStore.kt
│   └── sign/
│       ├── IslSignSeedData.kt
│       └── SignRepository.kt
├── domain/
│   ├── assistant/
│   │   └── HologramAssistantScript.kt
│   └── sign/
│       └── SignModels.kt
├── ui/
│   ├── assistant/
│   │   └── AssistantVoice.kt
│   └── signlibrary/
│       └── SignLanguageLibraryScreen.kt
└── MainActivity.kt
```

## Extension contract

`SignEntry` is the stable module contract. A sign pack supplies:

- a unique `signId`;
- searchable metadata and ISL language label;
- a preview image;
- a demonstration video;
- a 3D animation;
- examples, pronunciation, difficulty and related sign IDs.

Media paths use these conventions:

```text
isl/images/<sign-id>.webp
isl/videos/<sign-id>.mp4
isl/animations/<sign-id>.glb
```

`SignRepository` is the persistence boundary. The bundled implementation can
later be replaced with Room, a downloaded JSON catalog, or a remote data source
without changing the library or details UI.

## Verified ISL media

The current source tree contains the complete library UI, metadata catalog,
animated preview renderer and offline-pack persistence. Production
demonstration videos and 3D motion files must be sourced from an ISL-verified
dataset and mapped to the asset paths above; generic hand motion must never be
presented as an authoritative ISL sign.

The Government of India's ISLRTC dictionary is the recommended authoritative
source. It provides approximately 10,000 video terms and requires source
acknowledgement when reused:

- https://islrtc.nic.in/isl-dictionary/
- https://data.gov.in/catalog/indian-sign-language-dictionary

Before distributing a media pack, validate every sign with an ISL expert and
retain the source and license attribution in the pack manifest.
