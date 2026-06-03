====================================================
  MotorPH Employee App — Java Swing GUI
  Group 5 | Payroll Management System
====================================================

REQUIREMENTS
------------
- Java 11 or higher (Java 17 recommended)
- VS Code with "Extension Pack for Java" (recommended)

PROJECT STRUCTURE
-----------------
MotorPH Employee App/
  src/         Java source files (no package)
  data/        CSV data files
    Employee Details.csv
    Attendance Record.csv
  bin/         Compiled class files (created on compile)
  compile.bat  Windows: compile script
  run.bat      Windows: run script
  compile.sh   Mac/Linux: compile script
  run.sh       Mac/Linux: run script

HOW TO RUN
----------

Option A: Using VS Code
  1. Open the "MotorPH Employee App" folder in VS Code
  2. Install "Extension Pack for Java" if not already installed
  3. Right-click Main.java -> Run Java
     OR open the Terminal and follow Option B

Option B: Using Terminal (Windows)
  1. Open Command Prompt in the project folder
  2. Run: compile.bat
  3. Run: run.bat

Option C: Using Terminal (Mac/Linux)
  1. Open Terminal in the project folder
  2. Run: chmod +x compile.sh run.sh
  3. Run: ./compile.sh
  4. Run: ./run.sh

Option D: Manual commands
  1. mkdir bin
  2. javac -d bin src/*.java
  3. java -cp bin Main

LOGIN CREDENTIALS
-----------------
  Employee login:       username: employee       password: 12345
  Payroll Staff login:  username: payroll_staff  password: 12345

FEATURES BY ROLE
----------------

EMPLOYEE:
  - Dashboard with system overview
  - My Profile: Search and view full employee information
  - My Attendance: View attendance records with computed work hours

PAYROLL STAFF:
  - Dashboard with system overview
  - Process Payroll: Calculate payroll for a specific employee
    (Shows monthly breakdown: Jun-Dec 2024 with all deductions)
  - All Employees: Process payroll for all employees at once
    (Background processing with progress indicator)

PAYROLL COMPUTATION DETAILS
----------------------------
  Cutoff 1: Days 1–15 of month (no deductions)
  Cutoff 2: Days 16–EOM (deductions applied here)

  Deductions:
    SSS:           Bracket-based (₱135 - ₱1,125)
    PhilHealth:    3% of gross / 2 (employee share)
    Pag-IBIG:      1% if gross ₱1,000-₱1,500, else 2%
    Withholding:   Progressive tax brackets

  Grace Period:    Up to 8:10 AM counts as 8:00 AM start
  Lunch Deduction: 1 hour unpaid break deducted
  Max Hours/Day:   8.0 hours

COLOR PALETTE
-------------
  Primary Red:   #8B0000
  Accent Orange: #FC6508
  Dark BG:       #050505
  Sidebar:       #43464B
  Light BG:      #F9F9F9

====================================================
