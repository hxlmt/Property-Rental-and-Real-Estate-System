# Upload with GitHub Codespaces

1. Open a Codespace for `hxlmt/Property-Rental-and-Real-Estate-System`.
2. Upload `Property-Rental-GitHub-Upload.zip` to the repository root using the Explorer panel.
3. Check for existing uncommitted changes before replacing files:

```sh
cd "$(git rev-parse --show-toplevel)"
git status
```

Save any changes you want to keep, then extract the archive over the existing source:

```sh
python3 -m zipfile -e Property-Rental-GitHub-Upload.zip .
rm -- Property-Rental-GitHub-Upload.zip
```

4. With JDK 21+ and Python 3 available, run:

```sh
python3 tests/run_tests.py
```

5. Review and commit the source and documentation:

```sh
git add -- '*.java' README.md .gitignore build.bat run.bat UPLOAD-STEPS.md docs tests
git diff --cached --stat
git commit -m "Fix rental approval, lease lifecycle and payment reporting"
git push
```

If you are working on a branch, merge it into your default branch when ready. Do not commit `build/`, generated logs, personal reports or the upload ZIP. This source package is for this Java repository only; do not upload it to Calendar Sync.
