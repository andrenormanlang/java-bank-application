# 🏦 Java Bank Application (Assignment 4)

A desktop **bank management application** built in Java with a Swing GUI, supporting multiple persistence strategies — from simple file serialization to a fully integrated **HSQLDB** relational database. Built as Assignment 4 for the course *"Filhantering, felhantering och databaser"* at **LTU**.

> 👤 **Author:** Andre Lang (`anolan-1`)
> 🎓 **Course:** Java – File Handling, Error Handling & Databases
> 📦 **Version:** Bank V4.0

---

## ✨ Features

- 🖥️ **Graphical User Interface** (Swing) with Swedish menus
- 💾 **Multiple persistence strategies:**
  - 📁 Java Serialization (`.ser`)
  - 🧾 JSON export/import (Gson)
  - 📊 CSV export of accounts
  - 🗄️ HSQLDB file-based database (JDBC)
- 🧾 **Account statements** (text files) per account
- 🧪 **75/75 unit tests passing** in `TestBank2`
- 🌐 Localized UI (Swedish) for clarity during grading

---

## 🚀 Getting Started

### ▶️ Run the GUI

The main entry point is the class `anolan1.BankGUI`.

```bash
java -cp "build21;c:/hsqldb/hsqldb.jar;c:/gson/gson-2.13.2.jar" anolan1.BankGUI
```

### 🧪 Run the Tests

```bash
java -cp "build21;c:/hsqldb/hsqldb.jar;c:/gson/gson-2.13.2.jar" TestBank2
```

> ✅ All **75/75 tests** pass locally.

---

## 🛠️ Build / Compile

Open **PowerShell** in the project root and run:

```powershell
$sources = Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName }
javac -cp "c:/hsqldb/hsqldb.jar;c:/gson/gson-2.13.2.jar" -d build21 $sources
```

This compiles every `.java` file under `src\` into the `build21\` directory.

---

## 📂 Project Structure

```
.
├── src/
│   ├── TestBank2.java
│   └── anolan1/
│       ├── BankGUI.java       # 🎯 Main entry point
│       ├── BankLogic.java
│       ├── BankData.java
│       ├── Customer.java
│       ├── Account.java
│       ├── SavingsAccount.java
│       ├── Transaction.java
│       ├── MoneyUtil.java
│       ├── DatabaseManager.java
│       └── images/           # 🖼️ GUI icons
├── data/
│   └── anolan1/              # 💽 Runtime data lives here
├── diagram/                  # 📐 UML class diagram
├── build21/                  # ⚙️ Compiled .class output
└── README.md
```

---

## 📁 Runtime Data Directory

All runtime files are saved under `data\anolan1\`:

| File | Description |
|------|-------------|
| 📦 `bank.ser` | Java-serialized bank data |
| 🧾 `bank.json` | JSON representation (Gson) |
| 📊 `bank_accounts.csv` | CSV export of accounts |
| 🗄️ `bank.*` | HSQLDB file-based database files |
| 📝 `konto-*.txt` | Account statements |

---

## 🗂️ File Menu (Arkiv)

| Option | Description |
|--------|-------------|
| 💾 Spara banken (`.ser`) | Save bank via Java serialization |
| 📂 Ladda bank från fil (`.ser`) | Load bank from `.ser` file |
| 🧾 Spara banken som JSON | Save bank to JSON (Gson) |
| 📂 Ladda bank från JSON | Load bank from JSON (Gson) |
| 📊 Exportera konton som CSV | Export accounts to CSV |
| 🗄️ Spara banken till databas (HSQLDB) | Save bank to HSQLDB |
| 📂 Ladda bank från databas (HSQLDB) | Load bank from HSQLDB |
| 📝 Spara kontoutdrag | Save account statement to file |
| 📂 Öppna kontoutdrag | Open account statement from file |

---

## 🧩 UML Class Diagram

A PlantUML diagram is available here:

- 📐 `diagram/lab4-uml-class-diagram.puml`
- 🖼️ `diagram/lab4-uml-class-diagram.png`

---

## 📚 Tech Stack

- ☕ **Java** (Swing GUI)
- 🗄️ **HSQLDB** (file-based relational DB)
- 🧾 **Gson** (JSON serialization)
- 🧪 Custom JUnit-style test harness (`TestBank2`)

---

## 📝 Notes

- 🏁 The bank starts **empty** at program launch, as required by the assignment.
- 🧹 Source code is heavily commented to make grading easier.
- 🧷 All business logic is in the `anolan1` package — the GUI is just a thin presentation layer.
- 🖼️ Image assets live in `src\anolan1\images\`.
- ⚠️ On account closure, the user is shown the final balance with interest/debt info.
- ⚠️ On customer removal, a summary of all associated accounts is shown.

---

## 📜 License

This project is part of coursework at **Luleå Tekniska Universitet (LTU)**. Feel free to use as reference, but please don't submit as your own. 😉

---

<p align="center">Made with ☕ and 🧠 by <a href="https://github.com/anolan-1">@anolan-1</a></p>
