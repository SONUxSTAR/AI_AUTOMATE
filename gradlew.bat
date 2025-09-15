@rem
@rem Copyright 2015 the original author or authors.
@rem
@rem Licensed under the Apache License, Version 2.0 (the "License");
@rem you may not use this file except in compliance with the License.
@rem You may obtain a copy of the License at
@rem
@rem      https://www.apache.org/licenses/LICENSE-2.0
@rem
@rem Unless required by applicable law or agreed to in writing, software
@rem distributed under the License is distributed on an "AS IS" BASIS,
@rem WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
@rem See the License for the specific language governing permissions and
@rem limitations under the License.
@rem

@if "%DEBUG%" == "" @echo off
@rem ##########################################################################
@rem
@rem  Gradle startup script for Windows
@rem
@rem ##########################################################################

@rem Set local scope for the variables with windows NT shell
if "%OS%"=="Windows_NT" setlocal

@rem Add default JVM options here. You can also use JAVA_OPTS and GRADLE_OPTS to pass any JVM options to Gradle.
set DEFAULT_JVM_OPTS="-Xmx64m" "-Xms64m"

set DIRNAME=%~dp0
if "%DIRNAME%" == "" set DIRNAME=.
set APP_BASE_NAME=%~n0
set APP_HOME=%DIRNAME%

@rem Resolve links: %0 may be a link
set "PRG=%0"
:checkLink
if exist "%PRG%".lnk (
  set "PRG_PATH="
  for /f "delims=" %%i in ('dir /b /a:l "%PRG%".lnk') do (
    for /f "tokens=2 delims=:" %%j in ('fsutil reparsepoint query "%%i" ^| find "Symbolic Link"') do (
      set "PRG_PATH=%%j"
    )
  )
  if defined PRG_PATH (
    set "PRG=%PRG_PATH:~1%"
    goto checkLink
  )
)

@rem For Cygwin, switch paths to Windows format before running java
if "%OS%" == "Windows_NT" (
  set "APP_HOME=%~dp0"
  if "%APP_HOME:~-1%" == "\" (
    set "APP_HOME=%APP_HOME:~0,-1%"
  )
)

@rem Read relative path to wrapper
set WRAPPER_JAR_REL_PATH=gradle\wrapper\gradle-wrapper.jar
if exist "%APP_HOME%\%WRAPPER_JAR_REL_PATH%" (
  set "WRAPPER_JAR=%APP_HOME%\%WRAPPER_JAR_REL_PATH%"
) else (
  echo.
  echo ERROR: Cannot find '%APP_HOME%\%WRAPPER_JAR_REL_PATH%'.
  echo.
  goto end
)

@rem Determine the Java command to use to start the JVM.
if defined JAVA_HOME (
  set "JAVACMD=%JAVA_HOME%\bin\java.exe"
  if exist "%JAVACMD%" goto checkJava
)
set "JAVACMD=java.exe"
:checkJava
%JAVACMD% -version >NUL 2>&1
if %ERRORLEVEL% neq 0 (
  echo ERROR: JAVA_HOME is set to an invalid directory: %JAVA_HOME%
  echo.
  echo Please set the JAVA_HOME variable in your environment to match the
  echo location of your Java installation.
  goto end
)

@rem Add GRADLE_OPTS to JAVA_OPTS and DEFAULT_JVM_OPTS
set JAVA_OPTS=%JAVA_OPTS% %GRADLE_OPTS%
set JAVA_OPTS=%DEFAULT_JVM_OPTS% %JAVA_OPTS%

@rem Add the wrapper jar to the CLASSPATH
set CLASSPATH=%WRAPPER_JAR%

@rem Add the tools jar from the JDK to the CLASSPATH
@rem Some tools need this jar, e.g. antlr
if defined JDK_HOME (
  if not exist "%JDK_HOME%" (
    echo ERROR: JDK_HOME is set to an invalid directory: %JDK_HOME%
    goto end
  )
  set "TOOLS_JAR=%JDK_HOME%\lib\tools.jar"
  if not exist "%TOOLS_JAR%" (
    echo WARNING: Cannot find '%TOOLS_JAR%' which is required by some tools.
  )
  set CLASSPATH=%CLASSPATH%;%TOOLS_JAR%
)

@rem Execute Gradle
"%JAVACMD%" %JAVA_OPTS% -classpath "%CLASSPATH%" org.gradle.wrapper.GradleWrapperMain %*

:end
@rem End local scope for the variables with windows NT shell
if "%ERRORLEVEL%"=="0" goto mainEnd
:fail
exit /b 1

:mainEnd
if "%OS%"=="Windows_NT" endlocal

:omega
