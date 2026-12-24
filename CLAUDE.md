# Grade Calculator

A Java console program that tracks assignment grades per course and calculates weighted course grades. Plain Java (records and arrow switches, so Java 16+): no build tool, dependencies, packages or tests.

## Build and run

```
javac -d out *.java
java -cp out grade_calculator
```

Run from the project root, because `courses/` is looked up relative to the working directory. To test changes, run in a copy of `courses/`: the menu saves every edit straight away.

## Files

- `grade_calculator.java`: `main`, the menu and all user input
- `course.java`: a course's weights and assignments, the grade calculations, and `display()`
- `assignment.java`: record of one graded item (name, category, earned, total)
- `read_file.java`: loads and saves course files, and parses numbers
- `cs_course.java`: unused; the user is keeping it in case CS courses need their own rules
- `course_grades.txt`: the original sample, unused
- `courses/*.txt`: one file per course, holding real grades (git-ignored)
- `GradeMD/`: the Notion export the course files were made from (git-ignored). The program doesn't read it.

## Course file format

```
Class: CSE303
Name: Operating Systems

Weights
Quizzes, 15
Final, -

Grades
Quiz 1, Quizzes, 25.5, 30
```

- Grade lines are `name, category, earned, total`. Lines are split from the right, so names may contain commas but categories may not.
- `-` means unknown, and is `null` in code. An assignment missing either number is listed but not counted.
- Every grade's category must appear under `Weights`. A file with an error is skipped with a message.
- Saving rewrites the whole file, so comments or extra text wouldn't survive.

## Grade rules (chosen by the user)

- A category's grade is total points earned / total points possible. The average of the assignment percentages is shown beside it for information only.
- **Grade so far** is the main figure: it covers only categories that have grades.
- **Overall grade** is secondary: ungraded categories count as 0.
- Both need every category's weight to be set. Weights that don't add up to 100 produce a warning.
- Category grades are always calculated from the assignments, never stored.

## Conventions

Class names are lowercase snake_case and match their filenames. Methods are camelCase.
