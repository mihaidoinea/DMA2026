# DMA08 — Firebase Realtime Database + Retrofit + Room + ViewModel

```
MainActivity ─► TodoViewModel ─► TodoRepository ─┬─► TodoFirebaseSource ─► Firebase Realtime Database
 (RecyclerView)    (UiState)                      ├─► TodoApi (Retrofit) ─► jsonplaceholder.typicode.com
                                                  └─► TodoDao (Room)     ─► todos.db on the device
```

Only `TodoRepository` knows the three sources. The ViewModel and the Activity see a list and a `Source` (where it came from).

## The rules (all in `TodoRepository.loadTodos()`)

| # | Situation | What happens | Shown as |
|---|---|---|---|
| 1 | Firebase has todos | use them, copy them to Room | *Source: Firebase* |
| 2 | Firebase is empty | download from the REST API, save in **Firebase and Room** | *Source: REST API* |
| 3 | The REST API fails (no Internet, timeout, HTTP error, bad JSON) | show whatever Room has, with a Retry snackbar | *Source: local database* |
| 4 | The REST API fails and Room is empty | error message + Retry button | error |

If Firebase itself fails (not set up, no connection, no answer in 8 seconds) it is skipped and the REST API is asked directly. In that case the data is saved in Room only, because Firebase is not answering.

```
 Firebase ──has data──────────────────────────────► screen   (+ Room)
    │
    ├─ empty ──► REST API ──ok──────────────────► screen   (+ Firebase + Room)
    │               │
    └─ failed ─►    └─ failed ──► Room ───────────► screen
```

## The checkbox

Ticking a checkbox sends the new value **directly to Firebase** (only `todos/{id}/completed`, nothing else in the tree):

```
checkbox ─► TodoAdapter listener ─► TodoViewModel.setCompleted() ─► TodoRepository.setCompleted()
                                       │ (screen changes at once)      ├─► Room: UPDATE todos SET completed...
                                       │                               └─► Firebase: todos/{id}/completed
                                       └─ on failure: checkbox goes back + Toast
```

- Firebase is the master copy: if it refuses the write (for example the rules block it), Room and the screen go back to the old value.
- Without Firebase set up the change is refused with a message (nothing is saved).
- Offline, Firebase keeps the write in memory and sends it when the connection returns, so the checkbox stays ticked. If the app is closed before that, the change is lost, and the next load takes the old value from Firebase.

## Classes

| Class | Job |
|---|---|
| `ui/MainActivity` | draws a `UiState`: progress bar, list, or error + Retry; shows the source label |
| `ui/TodoViewModel` | keeps the `LiveData<UiState>` across rotations; `loadTodos()` also used by Retry |
| `ui/UiState` | loading / success (list + source) / error (message) |
| `data/TodoRepository` | the rules above |
| `data/firebase/TodoFirebaseSource` | read and write the node `todos`, update one `completed` value |
| `data/local/AppDatabase`, `TodoDao` | Room |
| `network/ApiClient`, `TodoApi` | Retrofit |
| `model/Todo` | one class for Gson (JSON), Room (row) and Firebase (tree node) |

## Threads

- Firebase, Retrofit: the work is done by the libraries; the callbacks arrive on the **main** thread.
- Room: always on one background thread (`dbExecutor`); results go back to the main thread with a `Handler`.
- The ViewModel ignores the answer of an old load if a newer one was started (`lastRequest`).

## Firebase setup (once)

1. Firebase console → create a project → add an Android app with package `ro.ase.ie.dma08`.
2. Build → **Realtime Database** → Create database. This is *not* Firestore (a different product) and *not* Storage (files).
3. **Then** download `google-services.json` and put it in `DMA08/` (after step 2 the file contains the database URL).
4. Realtime Database → Rules. For the lecture only, open the node `todos` (the default rules are `false`, which blocks everything):

```json
{
  "rules": {
    "todos": { ".read": true, ".write": true }
  }
}
```

Without `google-services.json` the app still builds and works: Firebase is skipped and only Retrofit + Room are used.

## Logcat

Filter with `tag:DMA08` or `message:DMA08`:

| Tag | Content |
|---|---|
| `DMA08/REPO` | each step: asking Firebase / REST API / Room, and why the next one was used |
| `DMA08/FIREBASE` | read and write results, failures with stack trace |

## Try it

1. First run with Internet, empty Firebase: `Firebase is empty -> REST API...`, the label says *REST API*, the node `todos` appears in the console.
2. Close and reopen: label says *Firebase*.
3. Airplane mode: the label says *local database* and a snackbar offers Retry.
4. Airplane mode + clear the app data: the error message with Retry.
5. Tick a checkbox: in the console the value of `todos/{id}/completed` changes. Close and reopen: it stays ticked.
6. Change the rules to `".write": false` and tick a checkbox: the box goes back and a message appears.
7. Delete the node `todos` in the console and reopen: step 2 runs again.
