# Putting Bottled Sun on CurseForge

1. **Upload our own mods first.** CurseForge does not accept mods inside a pack unless they are on CurseForge or on its approved list. Make one mod project for each `halden...jar` in `overrides/mods`, upload the jar (Minecraft 1.21.1, NeoForge, Java 21), and wait for approval. The source for each is in `java/`.
2. **Check CC: Tweaked.** It is not on CurseForge. Look for it on the approved Non-CurseForge mods list. If it is not there, delete the jar and the pack still works: only five optional ComputerCraft quests in "Moving Things" go unused.
3. **Import the pack zip** into the CurseForge app. Remove our jars from the profile's mods folder and add the same mods from CurseForge instead.
4. **Export it from the app** (Export Profile). CurseForge wants packs that its own app made.
5. **Create the project.** Name: `Bottled Sun` (no Minecraft version in the name). Summary: `SUMMARY.txt`. Description: `DESCRIPTION.md`. Avatar: `logo-400.png`. Main category: Tech, then Exploration, Quests and Hardcore if you like.
6. **Add pictures.** Use the screenshots in `screenshots/` first. Their rules say AI-made pictures that could be mistaken for the real game need a clear label, so keep the line in the description that says the cover is drawn art.
7. **Upload the exported zip** with `CHANGELOG.md` and submit it for review.

Their rules change, so read the current page before you submit: https://support.curseforge.com/en/support/solutions/articles/9000197279

# After the first time: let GitHub send it

Publishing a release on GitHub can send the file to CurseForge for you. Steps 1 to 7 have to be done once by hand first, because the project has to exist.

**Set it up once**
1. On CurseForge, make a token under API Tokens (https://authors.curseforge.com/account/api-tokens). Treat it like a password.
2. In this repository open Settings, Secrets and variables, Actions. Add a **secret** called `CURSEFORGE_TOKEN` with the token in it.
3. On the same page, under Variables, add `CURSEFORGE_PROJECT_ID` with the project's number, which is on its CurseForge page.

**Each release**
1. Update the pack in the CurseForge app and export it with the new version number.
2. Make sure `CHANGELOG.md` has a part for that version, such as `# 2.2.0`.
3. Make a GitHub release with the same number as its tag, attach the exported zip (only that one zip), and publish it.

A release marked as a pre-release goes up as a beta. To check everything without sending, open Actions, CurseForge, Run workflow, and leave "Really upload it" off.

It won't send a zip that has our own mods packed inside, because CurseForge turns those down.
