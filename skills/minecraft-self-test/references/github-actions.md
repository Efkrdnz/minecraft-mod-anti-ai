# When the game cannot run where you are

A cloud machine, a chat without the user's PC, or a machine that blocks Minecraft's download servers. GitHub's own machines can play the mod: software graphics, no sound card, mostly 4 to 8 minutes a round (seen: 5 in the first one, 18 once when a package server hung).

**Ask first.** It needs a commit and a push to the user's repository, and in a private one it uses the account's free Actions minutes. Public repositories cost nothing. Say both, and wait for the yes. Never turn on paid usage.

1. `python scripts/selftest.py ci MOD` writes `.github/workflows/selftest.yml` and a copy of this skill's `scripts` and `driver` into `.github/selftest`. The mod's own files stay as they are.
2. Make a branch `selftest`, commit, push. `ci MOD --branch NAME` takes another name; the results then lie on `NAME-results`. Every push to this branch plays one round, unless the commit's message has `[skip ci]`. The release branch does not need any of these files.
3. Wait for the run to end: `gh api "repos/OWNER/REPO/actions/runs?branch=selftest&per_page=1" --jq '.workflow_runs[0] | .status, .conclusion'` says `completed` then, or look at the Actions page. Once a minute is enough.
4. `python scripts/selftest.py pull MOD` fetches the round from the branch `selftest-results` into `build/selftest/round-NN`, writes the report again and compares it with the round before. The film and the built jar (`jar/`) come along.
5. Look, fix, commit, push: the next round. Collect fixes: a round for each single line is a waste of minutes. A newer push replaces a round that still runs.

`selftest-args.txt` in the root of the branch chooses what is played, for example `--only "scene:dash|item:mymod:staff" --no-server`. As long as it is there every round is a partial one: delete it for the last, complete round. For a small mod leave it out altogether, since most of a round's time is the set-up and not the playing.

The films' single pictures are not fetched. `frames MOD UNIT TICK...` cuts them out of the fetched `film.mp4` where ffmpeg is installed; without it put `picture NAME` into the scene.

If the run fails before the game: open its log on GitHub. If the push is refused because of the workflow file, the access that was given does not include workflows: the user has to add the file on github.com once.
Delete the branches `selftest` and `selftest-results` only when the user wants it.
