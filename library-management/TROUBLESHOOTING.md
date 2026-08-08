# Troubleshooting Guide - Library Management System

## Issue: "mvn: The term 'mvn' is not recognized"

### ❌ What's Wrong
You tried to run:
```bash
mvn clean install
```

But you got this error:
```
mvn : The term 'mvn' is not recognized as the name of a cmdlet, function, script file, or operable program.
```

### ✅ The Solution
Use the **Maven Wrapper** instead of the `mvn` command. The Maven Wrapper is included in the project and doesn't require Maven to be installed globally.

**On Windows (PowerShell or Command Prompt):**
```bash
.\mvnw.cmd clean install
```

**On macOS/Linux:**
```bash
./mvnw clean install
```

### Why Maven Wrapper?
- ✅ No need to install Maven separately
- ✅ Ensures everyone uses the same Maven version
- ✅ Automatically downloads Maven if needed
- ✅ Included in the project repository
- ✅ Best practice for Spring Boot projects

---

## Common Commands with Maven Wrapper

### Build the Project
```bash
# Windows
.\mvnw.cmd clean install

# macOS/Linux
./mvnw clean install
```

### Run Tests Only
```bash
# Windows
.\mvnw.cmd test

# macOS/Linux
./mvnw test
```

### Run Specific Test
```bash
# Windows
.\mvnw.cmd test -Dtest=LibraryServiceTest

# macOS/Linux
./mvnw test -Dtest=LibraryServiceTest
```

### Start the Application
```bash
# Windows
.\mvnw.cmd spring-boot:run

# macOS/Linux
./mvnw spring-boot:run
```

### Clean Build
```bash
# Windows
.\mvnw.cmd clean

# macOS/Linux
./mvnw clean
```

### Skip Tests During Build
```bash
# Windows
.\mvnw.cmd clean install -DskipTests

# macOS/Linux
./mvnw clean install -DskipTests
```

---

## Maven Wrapper Files

The project includes these Maven Wrapper files:
- `mvnw` - Shell script for Linux/macOS
- `mvnw.cmd` - Batch script for Windows
- `.mvn/wrapper/maven-wrapper.jar` - Wrapper logic
- `.mvn/wrapper/maven-wrapper.properties` - Configuration

These files are automatically created by Spring Boot and should be committed to version control.

---

## Installing Maven Globally (Optional)

If you want to use the global `mvn` command instead of the wrapper, you can install Maven:

### Windows (Using Chocolatey)
```bash
choco install maven
```

### Windows (Manual)
1. Download Maven from: https://maven.apache.org/download.cgi
2. Extract to a directory (e.g., `C:\Program Files\maven`)
3. Add `C:\Program Files\maven\bin` to your system PATH
4. Verify: `mvn -version`

### macOS (Using Homebrew)
```bash
brew install maven
```

### Linux (Ubuntu/Debian)
```bash
sudo apt-get install maven
```

### Verify Installation
```bash
mvn --version
```

**However, using Maven Wrapper is recommended** - it's simpler and ensures consistency across all team members.

---

## PowerShell Execution Policy Issue

If you get this error on Windows PowerShell:
```
.\mvnw.cmd : File C:\...\mvnw.cmd cannot be loaded because running scripts is disabled on this system.
```

**Solution:**
```powershell
# Temporarily allow script execution
Set-ExecutionPolicy -ExecutionPolicy RemoteSigned -Scope CurrentUser

# Or use Command Prompt (cmd.exe) instead of PowerShell
cmd.exe
.\mvnw.cmd clean install
```

---

## Verify Build Success

After running the build, you should see:
```
[INFO] Tests run: 10, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

This confirms:
- ✅ 10 tests passed
- ✅ 0 failures
- ✅ 0 errors
- ✅ Build successful

---

## Common Build Issues

### Issue: "Java version not supported"
**Error:** `ERROR] The current version of Java (xx) is not supported.`

**Solution:** Ensure Java 21+ is installed
```bash
java -version
```

### Issue: "Connection refused to Maven Central"
**Error:** `Connection refused` when downloading dependencies

**Solution:** 
1. Check internet connection
2. Try again - temporary network issue
3. Update Maven settings: `.m2/settings.xml`

### Issue: "Insufficient memory"
**Error:** `java.lang.OutOfMemoryError`

**Solution:** Increase heap size
```bash
set MAVEN_OPTS=-Xmx1024m
.\mvnw.cmd clean install
```

### Issue: "Tests fail randomly"
**Solution:** Run tests in isolation
```bash
.\mvnw.cmd test -DfailIfNoTests=false
```

---

## Helpful Resources

- Maven Official Docs: https://maven.apache.org/
- Maven Wrapper: https://maven.apache.org/wrapper/
- Spring Boot with Maven: https://spring.io/guides/gs/maven/
- Java 21 Download: https://www.oracle.com/java/technologies/downloads/

---

## Quick Start Recap

```bash
# 1. Navigate to project
cd library-management

# 2. Build and run tests (Windows)
.\mvnw.cmd clean install

# 3. Start application (Windows)
.\mvnw.cmd spring-boot:run

# 4. Application is now running at:
# http://localhost:8080

# 5. Test API with cURL:
curl -X POST http://localhost:8080/api/checkout ^
  -H "Content-Type: application/json" ^
  -d "{\"userId\": 1, \"bookId\": 1}"
```

---

**Still having issues?** Check the README.md or DESIGN_DOCUMENT.md for more information.

Version: 1.0 | Last Updated: August 2026
