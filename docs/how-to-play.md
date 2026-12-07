# How to Play Stressdew Valley

Stressdew Valley is a short campus life game set on a simplified St. George Street. You choose a major,
earn preparation points in class challenges, fight a Final Monster in each course exam, and rest at your
residence to start a new day with real Toronto weather.

There is no time limit and no game over. You finish when every course has a class challenge result and
an exam grade.

## Start the game

Run the game from the project folder (Java 11+ and Maven):

```bash
mvn exec:java
```

The title screen has two buttons:

- **New Game** starts a fresh game on Day 1 (2 September 2025) with 100/100 energy. Your saved checkpoint
  is not touched until you rest.
- **Continue** loads your last checkpoint and puts you in Innis Residence. If you have never rested, there
  is no checkpoint yet and the title screen tells you to start a new game.

Class challenges and exams load their questions from the internet, so you need a connection to play them.

## Controls

| Key | Action |
|---|---|
| W A S D or arrow keys | Walk |
| E | Enter the building whose door you are standing at |
| **Title Screen** button (top left of the map) | Go back to the title screen |
| **Back to Street** button (inside a building) | Leave the building and stand outside its door |

When you stand at a door, the map shows **"Press E to enter …"**.

## The map

The map is one long north–south street with campus buildings on both sides. Only four buildings can be
entered. Everything else is scenery.

| Building | Where it is | What you do there |
|---|---|---|
| **Innis Residence** | North end, east side of the street. You start here. | Rest and save |
| **Registrar's Office** (Sidney Smith) | Middle, west side | Choose your major |
| **Lecture Hall** (Bahen Centre) | South, west side | Class challenges |
| **Exam Centre** | Far south, east side | Course exams (Final Monster) |

## Suggested order

1. **Registrar's Office:** choose a major.
2. **Lecture Hall:** do the class challenge for each of your two courses.
3. **Innis Residence:** rest to get your energy back.
4. **Exam Centre:** take the exam for each course.
5. Rest whenever you run low on energy.

You can do things in any order once you have a major. Doing the class challenge for a course before its
exam is recommended, because the preparation points unlock exam skills.

## 1. Registrar's Office: choose a major

1. Select a major from the list to see its two courses.
2. Click **Confirm Major**. Click **Cancel Preview** to pick another one first.

The list shows several U of T majors, but only three can be played:

| Major | Courses |
|---|---|
| Computer Science | Programming Foundation, Software Design |
| Biology | Cell Biology, Ecology |
| History | World History, Historical Perspective |

Your choice is final. You cannot change your major later.

## 2. Lecture Hall: class challenge

You can complete a **3-question** challenge for each course once per game day.
Each attempt costs **20 energy**.

1. Click **Select course** next to one of your courses, then **Load questions and start**.
2. Pick an answer and click **Submit answer**. You see right away whether it was correct, and the correct answer.
3. Click **Next question**, and **Finish** after the third question.

Each correct answer earns **1 preparation point**. Your best challenge score for each course
counts toward its exam, up to **3 preparation points**.

- Energy is only spent once the questions have loaded. If loading fails, nothing is spent and you can retry.
- **Leave challenge** asks for confirmation. Leaving early keeps the energy spent and records no points.
- Selecting a completed course again on the same day shows today's result for free.
  Rest to start a new day, then return to the course for a different set of questions.

## 3. Exam Centre: fight the Final Monster

Each course has one exam. It costs **40 energy**.

1. Select a course and click **Start Boss Battle**.
2. Answer up to **5 questions**, using **Submit Answer** and **Next Question**. After each answer the battle shows the damage dealt.
   - Correct answer: the Monster loses 20 HP.
   - Wrong answer: you lose 20 HP.
   - You and the Monster both start with 60 HP.
3. You **win** if the Monster reaches 0 HP. You lose if your HP reaches 0 or you run out of questions.

Skills, unlocked by that course's preparation points. Each can be used once per battle and costs nothing:

| Skill | Needs | Effect |
|---|---|---|
| **Hint** | 1+ point | Removes one wrong option from the current question |
| **Shield** | 2+ points | Blocks the damage from your next wrong answer (it still counts as wrong) |

**Grade:** score = correct answers ÷ questions answered × 100. A ≥ 80, B ≥ 70, C ≥ 60, D ≥ 50, otherwise F.

- An exam cannot be retaken. Use **View Exam** / **View Result** to see a finished exam again.
- **Leave exam** asks for confirmation. Leaving early keeps the energy spent and records no grade.

## 4. Innis Residence: rest and save

Click **Rest** and confirm. Resting:

1. moves the game to the next day,
2. shows that day's real Toronto weather (from the Open-Meteo historical weather API),
3. restores energy depending on the weather, and
4. saves your progress.

| Weather | Energy restored to |
|---|---|
| Clear | 100% of maximum |
| Cloudy | 95% |
| Rain | 85% |
| Snow | 80% |

If your energy is already higher than that level, it stays the same.

If saving fails, the new day still counts for this session. Click **Retry save** to try again.

## Energy

| Activity | Cost |
|---|---|
| Class challenge | 20 |
| Exam | 40 |
| Walking, entering buildings, choosing a major, resting | 0 |

Maximum energy is 100. When you do not have enough, the challenge or exam will not start and asks you to
rest first. Nothing else happens; you can always walk back to Innis Residence and rest, even at 0 energy.

Finishing everything takes 6 × 20 + 6 × 40 = 360 energy, so expect to rest three or four times.

## Saving and continuing

- The game saves only when you **rest**. Closing the window without resting loses everything since your last rest.
- The checkpoint stores the day, the weather, your energy, your major and courses, challenge results,
  preparation points and exam grades.
- An unfinished challenge or exam is never saved.
- You cannot rest or continue while a challenge or exam is in progress. Finish or leave it first.
- The checkpoint is stored at `~/.stressdew-valley/checkpoint.json`.
