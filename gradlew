#!/usr/bin/env sh

#
# Copyright 2015 the original author or authors.
#
# Licensed under the Apache License, Version 2.0 (the "License");
# you may not use this file except in compliance with the License.
# You may obtain a copy of the License at
#
#      https://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software
# distributed under the License is distributed on an "AS IS" BASIS,
# WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
# See the License for the specific language governing permissions and
# limitations under the License.
#

# Add default JVM options here. You can also use JAVA_OPTS and GRADLE_OPTS to pass any JVM options to Gradle.
DEFAULT_JVM_OPTS='"-Xmx64m" "-Xms64m"'

APP_NAME="Gradle"
APP_BASE_NAME=`basename "$0"`

# Use the maximum available, or set MAX_FD != -1 to use that value.
MAX_FD="maximum"

warn () {
    echo "$*"
}

die () {
    echo
    echo "$*"
    echo
    exit 1
}

# OS specific support (must be 'true' or 'false').
cygwin=false
msys=false
darwin=false
nonstop=false
case "`uname`" in
  CYGWIN* )
    cygwin=true
    ;;
  Darwin* )
    darwin=true
    ;;
  MINGW* )
    msys=true
    ;;
  NONSTOP* )
    nonstop=true
    ;;
esac

CLASSPATH_SEPARATOR=":"
if $cygwin || $msys; then
    CLASSPATH_SEPARATOR=";"
fi

# Attempt to set APP_HOME
# Resolve links: $0 may be a link
PRG="$0"
# Need this for relative symlinks.
while [ -h "$PRG" ] ; do
    ls=`ls -ld "$PRG"`
    link=`expr "$ls" : '.*-> \(.*\)$'`
    if expr "$link" : '/.*' > /dev/null; then
        PRG="$link"
    else
        PRG=`dirname "$PRG"`"/$link"
    fi
done

APP_HOME=`dirname "$PRG"`

# For Cygwin, switch paths to Windows format before running java
if $cygwin ; then
    APP_HOME=`cygpath --path --windows "$APP_HOME"`
fi

# Escape application home
if [ "$darwin" = "true" ]; then
    # Workaround for spaces in path on macOS
    APP_HOME_ESCAPED=`echo $APP_HOME | sed 's/ /\\ /g'`
else
    APP_HOME_ESCAPED=$APP_HOME
fi

# Read relative path to wrapper
WRAPPER_JAR_REL_PATH="gradle/wrapper/gradle-wrapper.jar"
if [ -f "$APP_HOME/$WRAPPER_JAR_REL_PATH" ]; then
    WRAPPER_JAR="$APP_HOME_ESCAPED/$WRAPPER_JAR_REL_PATH"
else
    die "ERROR: Cannot find '$APP_HOME/$WRAPPER_JAR_REL_PATH'."
fi

# Determine the Java command to use to start the JVM.
if [ -n "$JAVA_HOME" ] ; then
    if [ -x "$JAVA_HOME/jre/sh/java" ] ; then
        # IBM's JDK on AIX uses strange locations for the executables
        JAVACMD="$JAVA_HOME/jre/sh/java"
    else
        JAVACMD="$JAVA_HOME/bin/java"
    fi
    if [ ! -x "$JAVACMD" ] ; then
        die "ERROR: JAVA_HOME is set to an invalid directory: $JAVA_HOME

Please set the JAVA_HOME variable in your environment to match the
location of your Java installation."
    fi
else
    JAVACMD="java"
    which java >/dev/null 2>&1 || die "ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH.

Please set the JAVA_HOME variable in your environment to match the
location of your Java installation."
fi

# Increase the maximum file descriptors if we can.
if ! $cygwin && ! $msys && ! $nonstop; then
    MAX_FD_LIMIT=`ulimit -H -n`
    if [ $? -eq 0 ] ; then
        if [ "$MAX_FD" = "maximum" -o "$MAX_FD" = "max" ] ; then
            # Use the system limit
            MAX_FD="$MAX_FD_LIMIT"
        fi
        ulimit -n $MAX_FD
        if [ $? -ne 0 ] ; then
            warn "Could not set maximum file descriptor limit: $MAX_FD"
        fi
    else
        warn "Could not query maximum file descriptor limit: $MAX_FD_LIMIT"
    fi
fi

# Add GRADLE_OPTS to JAVA_OPTS and DEFAULT_JVM_OPTS
JAVA_OPTS="$JAVA_OPTS $GRADLE_OPTS"
JAVA_OPTS="$DEFAULT_JVM_OPTS $JAVA_OPTS"

# Add the wrapper jar to the CLASSPATH
CLASSPATH="$WRAPPER_JAR"

# Add the tools jar from the JDK to the CLASSPATH
# Some tools need this jar, e.g. antlr
if [ -n "$JDK_HOME" ]; then
    if [ ! -d "$JDK_HOME" ]; then
        die "ERROR: JDK_HOME is set to an invalid directory: $JDK_HOME"
    fi
    TOOLS_JAR="$JDK_HOME/lib/tools.jar"
    if [ ! -f "$TOOLS_JAR" ]; then
        warn "WARNING: Cannot find '$TOOLS_JAR' which is required by some tools."
    fi
    CLASSPATH="$CLASSPATH$CLASSPATH_SEPARATOR$TOOLS_JAR"
fi

# Execute Gradle
exec "$JAVACMD" $JAVA_OPTS -classpath "$CLASSPATH" org.gradle.wrapper.GradleWrapperMain "$@"
