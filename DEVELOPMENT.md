# Development and handoff

## What changed

- Added reviewer and owner sign-up, login, and logout using clean-architecture use cases.
- Added a guest-accessible “Reviews” card with rounded review cards, category averages, category sorting, and photo previews.
- Logout returns to the map and details screen, where anyone can browse saved reviews.
- Reviewers can post and edit their own review, rate all four categories, and attach up to five JPEG or PNG photos.
- Review text, category scores, and image bytes are stored in SQLite. Existing reviews in the previous `reviews.properties` file are imported into the database on startup.
- Account registrations remain under `%USERPROFILE%\.food-truck-finder`; account passwords are stored as salted PBKDF2 hashes.
- The Swing app continues to use JXMapViewer for its live OpenStreetMap map. No additional graphics library is used.

The SQLite review store implements the review use-case data-access interface. This keeps review use cases independent of storage while the team's broader database integration is in progress.

## Run the application

Use JDK 21. In IntelliJ, run `app.Main` from [Main.java](src/main/java/app/Main.java). The main window opens on the Reviews card as a guest. Select a truck to see category averages and past reviews. Use “Log in / Sign up” to sign in; reviewers can post a new review or edit their own from the review card.

The local files are:

- `%USERPROFILE%\.food-truck-finder\accounts.properties`
- `%USERPROFILE%\.food-truck-finder\reviews.sqlite`

## Verify the code

Run these commands from the repository root with JDK 21 and Maven:

```powershell
mvn -B clean test
mvn -B checkstyle:check
```

The workflow test covers registration, login after reopening the account store, SQLite review persistence and editing after reopening the database, and guest navigation after logout. A separate SQLite test checks photo persistence. Run the workflow test alone with:

```powershell
mvn -Dtest=AuthenticationReviewWorkflowTest test
```

## Branch and bundle handoff

The changes are on `codex/auth-review-features`, created from the refreshed `origin/main` commit `82b31f2`. To bring this branch into another existing clone using the supplied bundle:

```powershell
git bundle verify .\codex-auth-review-features.bundle
git fetch .\codex-auth-review-features.bundle codex/auth-review-features:codex/auth-review-features
git switch codex/auth-review-features
```

The bundle contains the branch and its commits, so fetching it inserts the code into that clone. To publish the branch to GitHub:

```powershell
git push --set-upstream origin codex/auth-review-features
```

If starting without the bundle, first update `main` and create the branch:

```powershell
git fetch origin
git switch main
git pull --ff-only origin main
git switch -c codex/auth-review-features
```
