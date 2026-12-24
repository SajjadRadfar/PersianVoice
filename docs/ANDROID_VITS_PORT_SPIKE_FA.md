# Android Persian VITS Port — Evaluation Spike

Status: isolated feature branch; not merged into main and not enabled in the production APK.

## Why this is a separate spike

The current production branch still contains the tiny-ava integration. The user reported an SHA-256 failure on-device even after a checksum correction. Do not ask the user to reinstall that build as a fix. The new VITS path is being evaluated separately to avoid destabilizing the existing branch.

## Verified upstream model contract

Source: https://huggingface.co/alifthi/persian-TTS

- Model: Persian VITS, Piper-compatible ONNX
- Model path: `onnx/model.onnx`
- Displayed size: 75.7 MB (exact byte count and SHA-256 must be calculated from the downloaded artifact)
- Sample rate: 22050 Hz
- Speaker count: 7
- Training step: 120000
- Input: espeak-ng Persian (`fa`) IPA phonemes
- ONNX input names: `input`, `input_lengths`, `scales`, `sid`
- `input` is int64 phoneme IDs; `input_lengths` is int64; `scales` is float32; `sid` is speaker ID.
- The model card's reference code explicitly calls the training repository's `get_frontend("phonemes")` before ONNX inference.

## Android runtime findings

The upstream sherpa-onnx Android TTS sample uses:

- sherpa-onnx JNI / Kotlin API for offline VITS inference
- `OfflineTts` and VITS configuration
- Piper phonemization initialization and text conversion
- explicit speaker ID and speed
- output sample rate queried from the runtime

Official references:
- https://github.com/k2-fsa/sherpa-onnx/tree/master/android/SherpaOnnxTtsEngine
- https://github.com/k2-fsa/sherpa-onnx/blob/master/android/SherpaOnnxTtsEngine/app/src/main/java/com/k2fsa/sherpa/onnx/tts/engine/TtsEngine.kt
- https://k2-fsa.github.io/sherpa/onnx/android/index.html

Sherpa-ONNX's Gradle/Maven documentation currently describes JitPack artifact `com.github.k2-fsa:sherpa-onnx:v2.0.4`. Its sample Android app also uses `com.github.csukuangfj.piper-phonemize:piper-phonemize:v1.6.1`.

## Critical packaging and licensing gate

The Persian model card states that espeak-ng `fa` IPA phonemization is required at inference and that espeak-ng is GPL-3.0. The official sherpa Android sample's piper-phonemize dependency is therefore not silently accepted for the commercial release.

Before shipping:
1. Review exact licenses and notices for sherpa-onnx, piper-phonemize, espeak-ng and bundled espeak-ng data.
2. Decide whether GPL obligations are compatible with the intended app distribution.
3. If not, build a separately licensed Persian frontend or obtain an appropriate commercial license; do not assume a replacement is compatible without parity tests.

The VITS weights are CC-BY-4.0 and may be used commercially with required attribution according to the model card. Attribution must be included in app credits and documentation.

## Required model package

A valid downloadable model pack must include at least:
- `model.onnx`
- `tokens.txt` derived from the exact Piper symbol inventory expected by the ONNX graph
- the model metadata/configuration
- the Persian phonemizer and its language resources, subject to licensing clearance
- speaker map

The upstream repository exposes `symbols.json`, not a pre-verified `tokens.txt`. Conversion must preserve exact symbol order and special-token IDs. Do not fabricate a token file from an assumed ordering.

## Smoke-test sequence before Android integration

1. Download exact upstream model files and record byte sizes + SHA-256 from the actual bytes.
2. Convert/validate the upstream symbol inventory against the model's ONNX input vocabulary.
3. Run the official Python reference path with the official frontend and generate a WAV for each speaker ID.
4. Listen to all speaker samples and verify the female/male labels. Do not infer gender only from names.
5. Test a Persian corpus: plain text, diacritics, half-space, punctuation, dates, numbers, abbreviations, Arabic loanwords, names, homographs, long paragraphs.
6. Run sherpa-onnx Android sample with the same model package and compare output against the Python reference.
7. Measure cold-start, real-time factor, peak memory, output clipping and battery use on Galaxy A36.
8. Only after all tests pass, replace the current engine behind a stable `SpeechEngine` interface.

## Speaker metadata

The current speaker keys are:
- 0: fleurs
- 1: gptinformal
- 2: mana
- 3: psd_M04
- 4: psd_M12
- 5: psd_M27
- 6: psd_M40

Gender labels remain provisional until official audio samples are listened to and documented.

## Release policy

No VITS artifact is downloadable by the app yet. Do not add a guessed hash, placeholder model file, or unverified `tokens.txt` to a public release. The main branch remains unchanged while this spike is evaluated.
