README - Inlamningsuppgift 4
Andre Lang
Anvandarnamn: anolan-1

1. Startklass / main-metod
Programmet startas fran klassen `anolan1.BankGUI`.
Main-metoden finns i:
`src\anolan1\BankGUI.java`

For att starta GUI:t efter kompilering:
`java -cp "build21;c:/hsqldb/hsqldb.jar;c:/gson/gson-2.13.2.jar" anolan1.BankGUI`

Testprogrammet kan koras separat via:
`java -cp "build21;c:/hsqldb/hsqldb.jar;c:/gson/gson-2.13.2.jar" TestBank2`

2. Kompilering
I PowerShell:
`$sources = Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName }`
`javac -cp "c:/hsqldb/hsqldb.jar;c:/gson/gson-2.13.2.jar" -d build21 $sources`

3. Meny - Arkiv
   - Spara banken (.ser)          - Java-serialisering
   - Ladda bank från fil (.ser)   - Java-serialisering
   --------------------------------
   - Spara banken som JSON        - JSON (Gson)
   - Ladda bank från JSON         - JSON (Gson)
   - Exportera konton som CSV     - CSV-export
   --------------------------------
   - Spara banken till databas (HSQLDB)
   - Ladda bank från databas (HSQLDB)
   --------------------------------
   - Spara kontoutdrag för valt konto
   - Öppna kontoutdrag från fil

4. Lagring
Alla filer sparas i `data\anolan1\`:
- `bank.ser`          - Java-serialiserad bankdata
- `bank.json`         - JSON-format (Gson)
- `bank_accounts.csv` - CSV-export av konton
- `bank.*`            - HSQLDB filbaserad databas
- `konto-*.txt`       - Kontoutdrag

5. Testdata vid programstart
Banken startar tom vid programstart enligt uppgiftens krav.

6. Bilder och ikoner
Bildfilerna ligger i `src\anolan1\images\`.

7. Information om borttagning och avslut
Vid avslut av konto visas kontoavslutsinformation, inklusive ranta/skuldavgift.
Vid borttagning av kund visas kundinformation samt information om samtliga konton.

8. Kommentarer i kallkod
Kallkodsfilerna ar kommenterade for att underlatta for handledaren.

9. Ovrig information
- Logiklagret ligger i paketet `anolan1`.
- GUI:t ar pa svenska for att funktionaliteten ska vara enkel att bedoma.
- Den bakomliggande logiken verifieras med `TestBank2`.
- Vid lokal verifiering passerade samtliga 75/75 tester i `TestBank2`.