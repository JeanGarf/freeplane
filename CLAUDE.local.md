# CLAUDE.local.md

Personal rules of this fork, complementing CLAUDE.md. Not committed to Git.

## Popup Message Text
User-facing popup messages (confirmations, notices, warnings) are written in 2 or 3 blocks separated by an empty line:
1. **The situation**: one or two short sentences, with no question.
2. **A question phrased affirmatively**: "Voulez-vous" + infinitive in French, "Do you want to" + verb in English. Never phrase it negatively.
3. **Optionally, a remark**, introduced by "REMARQUE :" in French and "NOTE:" in English.

- Use the present tense, not the future.
- A popup with nothing to ask (information only) contains the situation and an optional remark, without the question block.
- The rule does not apply to dialogs with input fields.
- In `.properties` files, separate the blocks with `\n\n`.

Example (French):
```
Cette carte contient des images embarquées.

Voulez-vous l’enregistrer dans un fichier unique .fpmx qui les stocke de façon compacte ?

REMARQUE : Le fichier .mm d’origine est déplacé dans le dossier OLD_MM_TO_DELETE et peut être supprimé.
```

## Git Workflow

### Branches
- **`1.13.x`**: Main branch of the fork (tracks `upstream/1.13.x`). Never push to it unless asked.
- **`feature/xxx`**: Feature branches, started from `1.13.x`. `origin/1.13.x` can be merged into a feature branch to avoid diverging.
- Feature branches must always be prefixed with `feature/` and named **by subject** rather than by precise change (e.g. `feature/treeviewer`, not `feature/treetable-borders-and-rename`), so that follow-ups naturally attach to it.
- **Never delete a Git branch** without being explicitly asked.

### Choosing the feature branch
An improvement or fix that continues an existing subject must be done **on the existing feature branch of that subject**, not on a new one, so that the history shows it is the continuation.

Before creating a branch, look for an existing one on the same subject:
- not yet merged into `origin/1.13.x`: `git branch -r --no-merged origin/1.13.x`;
- already merged into `origin/1.13.x`: `git branch -r --merged origin/1.13.x`.

Then:
- **A branch deals with the same subject**: resume it, announcing it in one sentence ("resuming `feature/xxx`"). Only merge `origin/1.13.x` into it when necessary (dependency on newer code, or conflict), since each merge adds a useless node to the graph.
- **The subject matches a feature already merged into `1.13.x`, OR there is doubt between several branches**: ask, proposing the candidate branch.
- **No branch matches**: create a new one.

### Commits, push and merge
- **Commits**: Messages in English, single line, no Conventional Commits, no Co-Authored-By. Stage files automatically when committing (except files not managed by Git). Never merge automatically while committing.
- **Push**: On a **feature branch**, commit and push automatically without asking. On any other branch, never push unless asked.
- **Merge**: Never fast-forward: always merge with `git merge --no-ff`. The only exception is pulling (`git pull`), where fast-forward is allowed. Never merge unless asked.

### Git ignore rules
Never manage in Git, unless explicitly asked:
- Maven `target/` folders
- Binary files (`.class`, `.jar`, `.war`, etc.)
- Folders starting with `.` (`.vscode`, `.settings`, etc.)

For other files starting with `.`, ask first.

