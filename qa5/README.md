# Smart Updater 5.0

Build all three launchers with Java 17+, Python 3 and Eclipse ECJ 3.38.0 at `work/ecj.jar`. From the repository root, run `python v2/build5.py`. The output is under `out`. Both legacy pack builder entry points now delegate to this builder. Compile Update, Pair, Sky and Launcher together for Java tests. The historical 0.3.21 game release workflow is tied to its original commit and is not a new release template.

The published v0.3.21 game archives are unchanged. Only the three standalone launchers and SHA256.txt were selected for the updater rollout. Release validation permits the exact historic manifest hashes for that exception. Future full and Smart media must carry matching Client and Server BATs, with a minimum version of 5.0.

Run /check for a release check without installation, /preview for an offline preview, /reset to reselect installations before updating, or /plain to run with console prompts. Normal launch uses the graphical window. During first upgrade the previous updater waits for the new window to close. A brief console flash is possible.

The Windows migration test builds the original 4.3 launcher from its pinned source and checks the release hash. Rehearsal substitutes local release transport. Live testing uses the actual old and new launchers, compares mod timestamps and hashes, verifies backups, checks save markers and inspects HTTP requests for game archives. Capture.java is used only by QA. The one-time asset publishing job is deliberately excluded from main.
