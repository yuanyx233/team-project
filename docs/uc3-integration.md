# UC3: Final Monster exam

Zhenbin An owns the exam. The UI uses Swing; the use case and entities have no Swing, HTTP or JSON imports.

```text
ExamView -> ExamController -> ExamInputBoundary -> ExamInteractor
                                                  | ExamBattle / ExamResult
                                                  | QuestionGateway -> Hugging Face
                                                  | ExamStateGateway -> shared game state
                                                  v
ExamOutputBoundary <- ExamPresenter -> ExamViewModel -> ExamView
```

`Main` connects the objects. `ExamView` runs actions in a SwingWorker and renders on the EDT.
Question requests reuse UC2's `HuggingFaceQuestionGateway`, with purpose EXAM and count 5.
The interactor sends an immutable snapshot of the course list, battle status and result to the presenter.
The presenter translates it into view-model state. The view receives answer options without the correct
answer index.
`ExamBattle` defines the starting HP, damage and question limit. The interactor passes these values and
the entry cost through output data, so screen instructions, health bars and the question counter use
the same rules without importing entities into the view.

## Rules

- Entry costs 40 Energy after loading succeeds. Battle HP is separate from Energy.
- Both sides start at 60 HP. Correct answers damage the Boss by 20; wrong answers damage the player by 20.
- At most five questions. Boss HP 0 means victory; player HP 0 or running out of questions means defeat.
- This course's preparation points unlock Hint at 1 and Shield at 2. Each skill is usable once per battle.
- The result screen shows whether Hint and Shield were used. Activating Shield counts as use even if
  the battle ends before it blocks an attack.
- Hint removes a wrong option. Shield blocks the next wrong answer's damage without awarding a correct answer.
- Score uses actual submitted answers. A >= 80, B >= 70, C >= 60, D >= 50, otherwise F.
  Under the current battle rules, completed games produce A, B, C or F; the D threshold is not reached.
- Wins and losses are recorded in shared game state immediately; completed exams cannot be retaken.
  Rest writes those completed results to the checkpoint file.
- Leaving an unfinished exam keeps the Energy cost and records no grade.
- Questions require a live connection. API errors leave Energy and progress unchanged.

## Shared progress

The Registrar uses UC1's `UoftMajorCatalog`. Opening it refreshes official program titles in the
background, with labelled local entries if a page cannot be loaded. Playable course assignments stay
local: CS101/CS201, BIO101/BIO201 and HIST101/HIST201, with the six agreed abstract course names.

`FileGameStateDataAccessObject` supplies the current academic record to UC1, UC2 and UC3. Its activity
slot prevents concurrent class challenges, exams and rest. Continue replaces the record, so consumers
request the current record rather than retaining an old reference.

Version-2 checkpoints include the confirmed major, class results and exam results, including skill
usage for completed exams. Older results without these fields show "Not recorded" for skills.
Version-1 checkpoints remain readable. Battle HP, unfinished answers and active skill state are not
saved. Invalid checkpoints are validated before replacing current state.

## Checks

`mvn test` includes battle rules, exam actions, shared progress/checkpoint tests, Swing navigation,
and a complete Boss fight through Swing buttons. Automated tests inject fixture questions.
`app.QuestionApiCheck` is the optional live Hugging Face check for all six topics.
