# Sign recognition engine

## Runtime flow

```text
Home camera button
    → Sign AI
    → CameraX front-camera preview
    → throttled ImageAnalysis frames
    → MediaPipe Gesture Recognizer
    → three-frame stability gate
    → hologram state machine and speech
```

Inference runs entirely on the device. Camera frames are not uploaded or saved.

## Current bundled brain

The APK bundles Google's MediaPipe Gesture Recognizer task:

```text
app/src/main/assets/gesture_recognizer.task
```

The starter model detects hand landmarks and these generic gestures:

- open palm;
- closed fist;
- thumbs up/down;
- pointing up;
- victory;
- “I love you”.

`StarterGestureVocabulary` maps those outputs to a small demonstration
vocabulary. These generic mappings are a functional integration baseline, not
an authoritative Indian Sign Language classifier.

## Installing a trained ISL model

Train/export an ISL-compatible MediaPipe Gesture Recognizer task, then replace:

```text
app/src/main/assets/gesture_recognizer.task
```

Keep the classifier label names equal to the corresponding sign names in
`HologramAssistantScript`/the ISL repository, or update
`StarterGestureVocabulary.toSignName`. Camera, UI, speech and stability logic
do not need to change.

Validate production models with representative Indian Sign Language users and
qualified ISL experts. Include diverse signers, lighting, skin tones, camera
angles, one/two-handed signs and temporal signs in evaluation.
