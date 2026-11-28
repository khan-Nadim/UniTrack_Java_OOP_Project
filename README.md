# UniTrack — University Course Registration & Result Management System

A beginner-friendly Java OOP console project based on the supplied UniTrack guide.

## Requirements
- JDK 21 (JDK 17+ should also work)
- IntelliJ IDEA Community Edition or VS Code with Java extensions

## Run in IntelliJ
1. Open the `UniTrack` folder.
2. Mark `src` as Sources Root if IntelliJ does not do it automatically.
3. Open `src/com/unitrack/Main.java`.
4. Run `Main`.

## Sample login IDs
- Admin: `A001`
- Faculty: `F001` through `F005`
- Students: `S001` through `S012`

On first login, each account sets its own password. Passwords must be at least 8 characters and contain a letter and a number; only salted hashes are saved. Type `RESET` at the login prompt to reset a password using the account ID and registered email. In IDE terminals without a system console, typed passwords may be visible. This is a classroom demonstration, not a production authentication system.

## Main features
- Admin: add/edit students and faculty, change student IDs, update course credit/capacity, assign instructors, search records, view dashboard and rankings, and set the drop deadline.
- Faculty: view assigned courses and rosters, record dated attendance, enter/edit marks with history, view student marks/attendance reports, and update student IDs.
- Student: view/update profile, enroll/drop courses within the rules, and view GPA, attendance reports and transcript. Students cannot change their own ID.
- Rules: duplicate enrollment, course capacity, prerequisites, 15-credit limit, mark validation, assigned-faculty validation and clear input checks.
- CSV persistence in the `data` folder, including enrollment marks, attendance and mark revision history; the drop deadline is saved separately.

## Notes
- The grading scale and course mark distributions follow the supplied project guide. Confirm the grading scale with your university handbook before real use.
- Data files are created automatically on first run.
