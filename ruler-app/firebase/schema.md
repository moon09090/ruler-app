# Firestore schema

```
families/{familyId}
  name: string
  memberUids: [parentUid, ...]
  pairingCode: string          // 6-digit, rotates after use
  createdAt: timestamp

families/{familyId}/children/{childId}      // childId == child's Firebase Auth uid
  displayName: string
  deviceModel: string
  lastSeen: timestamp
  batteryLevel: number
  monitoringActive: boolean    // mirrors the persistent notification state on-device

families/{familyId}/children/{childId}/locations/{locId}
  lat: number
  lng: number
  accuracy: number
  timestamp: timestamp

families/{familyId}/children/{childId}/geofences/{geoId}
  name: string
  lat: number
  lng: number
  radiusMeters: number
  alertOnEnter: boolean
  alertOnExit: boolean

families/{familyId}/children/{childId}/commands/{cmdId}
  type: "LOCK" | "UNLOCK" | "BLOCK_APP" | "UNBLOCK_APP" | "SET_TIME_LIMIT" | "SET_WEB_FILTER"
  payload: map                 // e.g. { packageName: "com.example", minutesPerDay: 30 }
  issuedAt: timestamp
  acknowledgedAt: timestamp | null

families/{familyId}/children/{childId}/sos/{sosId}
  lat: number
  lng: number
  timestamp: timestamp
  note: string | null
```

## Live sync model

- Child app writes `locations`, `lastSeen`, `batteryLevel`, `sos` documents.
- Parent app writes `geofences`, `commands`.
- Both sides listen with Firestore's `addSnapshotListener` for real-time updates — no Blaze
  plan or Cloud Functions required for this; Firestore's free Spark tier real-time listeners
  cover this app's traffic.
- Push notifications (FCM) are used only to wake the child app in Doze mode so command/geofence
  changes apply promptly even if the app isn't in foreground.
