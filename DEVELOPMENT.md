# Development and handoff

## What changed

- Added reviewer and owner sign-up, login, and logout using clean-architecture use cases.
- Added a “Post review” card to the details panel. The card selector switches between the available details cards.
- Reviews and account registrations are stored locally under `%USERPROFILE%\.food-truck-finder`. Account passwords are stored as salted PBKDF2 hashes. Reviews are reloaded from disk when the app starts again.
- The review form has no photo controls, in line with the team note and the closed image-upload issue.
- The Swing app continues to use JXMapViewer for its live OpenStreetMap map. FlatLaf and the temporary review demo UI from PR #64 are not included on this branch.

The file-backed account and review stores implement use-case data-access interfaces. That keeps the use cases independent of the storage choice while the team's shared database integration is in progress.

## Run the application

Use JDK 21. In IntelliJ, run `app.Main` from [Main.java](src/main/java/app/Main.java). The main window opens as a guest. Use “Log in / Sign up” in the details panel to create an account or sign in; after signing in as a reviewer, choose “Post review” and submit scores for all four categories.

The local files are:

- `%USERPROFILE%\.food-truck-finder\accounts.properties`
- `%USERPROFILE%\.food-truck-finder\reviews.properties`

## Verify the code

Run these commands from the repository root with JDK 21 and Maven:

```powershell
mvn -B clean test
mvn -B checkstyle:check
```

The integration workflow test covers registration, login after reopening the account store, review persistence after reopening the review store, and logout. Run it alone with:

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
