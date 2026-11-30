# Translation Status

This file records the language resources currently present in the Android project. It is an inventory, **not** a claim that every screen has complete translations or that a native speaker has reviewed the content.

## Current language configuration

| Language | App code | Android resources | Current implementation status |
|---|---|---|---|
| English | `en` | `app/src/main/res/values/` | Default strings and English voice fallback. |
| Hindi | `hi` | `app/src/main/res/values-hi/` | Hindi string resources and Hindi TTS locale are configured. Coverage and review are not certified here. |
| Manipuri / Meitei | `mni` | `app/src/main/res/values-mni/` | Meitei string resources and a bundled welcome-audio resource are configured. Coverage, pronunciation, and native-speaker review are not certified here. |
| Maring | `mrg` | `app/src/main/res/values-b+mrg/` | Marked future support in `AppLanguage`; currently uses English locale and welcome-audio fallback. No translated Maring strings are included in the resource file. |

Language selection and voice configuration are defined in `data/localization/AppLanguage.kt` and `LocaleManager.kt`. Android may fall back to the default resource for strings that are missing from a locale-specific file.

## Audio resources

The app bundles welcome audio files under `app/src/main/res/raw/`, along with other audio cues. The language configuration selects the English, Hindi, and Meitei welcome files; Maring currently selects the English welcome file. The repository does not document a verifiable recording/reviewer provenance for each clip, so the clips should not be described as native-speaker verified without separate evidence.

## Before claiming translation readiness

1. Compare every locale resource key against the English base resources and resolve missing or unused strings.
2. Review wording, script, pronunciation, medical terminology, and cultural suitability with qualified speakers of the target language.
3. Record reviewer/date/status for each reviewed set and audio asset; do not mark a language complete based only on resource files existing.
4. Test on Android devices with the intended locale, font fallback, screen sizes, and text-to-speech availability.
5. Keep Maring marked as future support until its strings and audio have been translated, reviewed, and enabled in `AppLanguage`.
