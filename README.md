# Bajaj Finserv Quiz Validator

## Problem
Poll the API 10 times, handle duplicate events using (roundId + participant),
aggregate participant scores, generate a leaderboard, and submit the result once.

## Approach
- Performed 10 API polls (poll=0 to poll=9) with a mandatory 5-second delay between each
- Used a HashSet to deduplicate events using key: roundId_participant
- Used a HashMap to aggregate total scores per participant
- Sorted leaderboard in descending order by totalScore
- Submitted the final leaderboard via HTTP POST request

## Result
Final Leaderboard:
| Rank | Participant | Total Score |
|------|-------------|-------------|
| 1    | George      | 795         |
| 2    | Hannah      | 750         |
| 3    | Ivan        | 745         |

**Total Score: 2290**

## How to Run

### Prerequisites
- Java JDK 8 or above
- json-20231013.jar (included in /lib)

### Windows
```bash
javac -cp lib/json-20231013.jar src/Main.java -d out
java -cp "out;lib/json-20231013.jar" Main
```

### Mac/Linux
```bash
javac -cp lib/json-20231013.jar src/Main.java -d out
java -cp "out:lib/json-20231013.jar" Main
```

## Dependencies
- [JSON-java](https://github.com/stleary/JSON-java) — org.json library