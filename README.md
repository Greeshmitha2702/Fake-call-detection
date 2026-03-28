# Fake Call Guard (MVP)

On-device Android MVP that detects suspicious fake calls impersonating trusted contacts.

## Problem Solved
Phone scams often spoof numbers of known contacts (family, colleagues, managers).
This MVP flags high-risk impersonation attempts in real time while keeping all processing private and local.

## Privacy Guardrail Compliance
- No backend service.
- No cloud inference.
- No call audio upload.
- No metadata leaves the device.
- Contacts and call-log analysis are done only through local Android providers.

## Core MVP Features
- Real-time incoming call screening via `CallScreeningService`.
- Local risk score (`0-100`) and risk band (`LOW`, `MEDIUM`, `HIGH`).
- Suspicious known-contact impersonation flag.
- Immediate block/reject for high-confidence suspicious calls.
- In-app demo simulator to showcase detection without waiting for real spoof calls.
- Local detection log for explainability in demo.

## Detection Workflow (On Device)
1. Incoming call is intercepted by Android call screening API.
2. App resolves local contact match and normalized number equivalence.
3. App computes local call-history anomaly signals (last interaction, repeated attempts).
4. App reads carrier verification and caller presentation trust signals when available.
5. Rule-based detector calculates risk score and reason list.
6. If high-risk impersonation threshold is reached, call is rejected.
7. Decision is written to on-device log for user transparency.

## Risk Signals in MVP
- Saved contact but no exact trusted number match.
- Same number appears in multiple contacts.
- Very old/no recent interaction pattern.
- Burst calling behavior in last hour.
- Odd-hour call timing.
- Untrusted caller-ID presentation.
- Carrier caller-number verification failed/not verified.

## Project Structure
- `app/src/main/java/com/atos/fakecallguard/service/FakeCallScreeningService.kt` real-time call interception and action.
- `app/src/main/java/com/atos/fakecallguard/detector/SpoofRiskDetector.kt` local scoring engine.
- `app/src/main/java/com/atos/fakecallguard/data/ContactRepository.kt` contacts lookup.
- `app/src/main/java/com/atos/fakecallguard/data/CallLogRepository.kt` local call history stats.
- `app/src/main/java/com/atos/fakecallguard/ui/MainScreen.kt` demo UI.
- `app/src/main/java/com/atos/fakecallguard/service/DetectionLogStore.kt` on-device logs.

## Setup (Android Studio)
1. Open this folder in Android Studio (`MVP_Atos`).
2. Let Android Studio sync Gradle.
3. Run app on a real Android device (recommended Android 11+).
4. Grant runtime permissions for contacts/call logs/phone state.
5. Set app as caller ID & spam app in device call settings:
   - `Settings -> Apps -> Default apps -> Caller ID & spam app` (path may vary by OEM)
6. Trigger demo simulation in-app and/or place test calls from a second phone.

## Live Demo Script (3-5 minutes)
1. Show privacy statement in app: all local processing.
2. Show permission status and local detection log.
3. Run simulation with spoof-like scenario:
   - Known contact checked
   - Exact number match unchecked
   - Verification failed checked
   - Untrusted presentation checked
4. Show high risk score and explainable reasons.
5. Show that high-confidence suspicious calls are set to be rejected in screening service.
6. Optional: place a real test call and show detection log entry appears locally.

## Submission Checklist Coverage
- Functional MVP implementation: yes.
- Working source code: yes.
- Live demo capability: yes (simulator + live call path).
- Workflow explanation: yes.
- Real problem-solving impact: reduces spoof-call fraud risk with explainable local decisions.

## Limitations (Honest MVP Scope)
- Telephony APIs vary by device manufacturer and country/carrier.
- Some caller verification signals may be unavailable on older Android versions.
- This MVP is rule-based; future versions can add on-device ML models for better precision.

## Future Enhancements
- On-device tiny ML model for adaptive scoring.
- User feedback loop to tune thresholds per contact.
- Emergency-contact hard rules and challenge prompts.
- Multilingual risk alerts and accessibility improvements.
