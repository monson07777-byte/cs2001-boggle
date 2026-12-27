BOGGLE (4x4) - CS2001 JAVA SWING PROJECT  (Project 26)

1. TEAM
   Efe Başbuğu - 250201084
   Yalın Ersöz - 240201078

2. JDK AND DEPENDENCIES
   JDK 17 or newer. Standard Java SE only; no external libraries, database or web service.
   Developed with Eclipse Temurin OpenJDK 17.0.20.1; automated tests run on OpenJDK 17.0.21 (Linux).

3. PROJECT STRUCTURE
   src/app      Main
   src/model    Board, Cube, Coordinate, Difficulty, GameMode, WordSubmission
   src/rules    ScoringMode (abstract), SoloScoringMode, CompetitiveScoringMode,
                WordValidator (interface), PathValidator, MinLengthValidator,
                DictionaryValidator, NotAlreadyFoundValidator
   src/engine   BoggleGameEngine, BoardSolver, RoundTimerController, GameStateSnapshot
   src/io       DictionaryLoader, GameSaveRepository
   src/ui       BoggleFrame, UserPrompter (interface), SwingPrompter
   test/tests   TestRunner
   tools        Screenshots (regenerates report screenshots and the sample save)
   resources    words.txt
   sample-data  sample-save.txt
   report       technical report

4. BUILD AND RUN (from the project root)
   Windows PowerShell:
     New-Item -ItemType Directory -Force -Path out | Out-Null
     javac -encoding UTF-8 -d out (Get-ChildItem -Path src -Recurse -Filter *.java).FullName
     java -cp "out;resources" app.Main
   Linux / macOS:
     mkdir -p out
     javac -encoding UTF-8 -d out $(find src -name "*.java")
     java -cp "out:resources" app.Main
   IntelliJ IDEA: mark src as Sources Root, resources as Resources Root and
   test as Test Sources Root, then run app.Main.

5. AUTOMATED TESTS
   Windows:       .\run-tests.ps1
   Linux / macOS: sh run-tests.sh
   30 tests (core and GUI). GUI tests need a display and open windows briefly.
   Results are printed and written to test-results.tsv. Tests use their own small
   word list and temporary files.

6. SAMPLE WORKFLOW
   Choose mode and difficulty, click New Game, click adjacent cubes and press Enter.
   P pauses, Backspace undoes, Esc clears. Next Player passes the turn.
   Mode and difficulty changes apply at the next New Game.
   Click Load and choose sample-data/sample-save.txt to see a finished round.
   Load a damaged file to see that the current game is not changed.

7. RULES
   Easy 300 s, 3+ letters. Medium 180 s, 3+ letters. Hard 90 s, 4+ letters.
   Points: 3-4 letters 1, 5 letters 2, 6 letters 3, 7 letters 5, 8+ letters 11.
   Competitive modes cancel words found by more than one player.

8. SAVE LOCATION AND FORMAT
   The user picks the location (default name boggle-save.txt). UTF-8, one key=value per line:
     version=1
     mode=SOLO | COMPETITIVE_2P | COMPETITIVE_4P
     difficulty=EASY | MEDIUM | HARD
     activePlayer=Player N
     remainingSeconds=integer
     roundActive=true | false
     board=16 comma-separated cubes (A-Z or Qu)
     submission=player;word;row,col|row,col|...     (one line per word)
   Names, words and cubes never contain the separators, so no escaping is needed.
   Scores are recalculated on load. Saving writes a temporary file and then replaces
   the target. Missing, malformed or unsupported files are reported and ignored.

9. KNOWN LIMITATIONS
   Local play only; no computer opponent. Fixed 4x4 board. One English word list.
   No autosave.
